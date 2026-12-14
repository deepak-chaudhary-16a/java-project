package exam;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

/** Student side: start, answer, submit, see the result, practice and track progress. */
public class ExamServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        switch (path(req)) {
            case "/practice" -> { practice(req, res); return; }
            case "/progress" -> { progress(req, res); return; }
            default -> { }
        }
        Db.Row attempt = own(req, res);
        if (attempt == null) return;
        int id = attempt.num("id");
        boolean done = attempt.get("submitted_at") != null;
        if (!done && Attempts.expired(attempt)) {
            Attempts.submit(id);
            res.sendRedirect("/student/result?id=" + id);
            return;
        }
        req.setAttribute("attempt", attempt);
        req.setAttribute("answers", Attempts.answers(id));
        if (path(req).equals("/exam") && !done) view(req, res, "exam");
        else if (path(req).equals("/result") && done) { standing(req, attempt); view(req, res, "result"); }
        else res.sendRedirect(done ? "/student/result?id=" + id : "/student/exam?id=" + id);
    }

    /** Rank and class average for the result page. */
    private void standing(HttpServletRequest req, Db.Row attempt) {
        int exam = attempt.num("exam_id");
        Db.Row s = Db.one("""
                SELECT COUNT(*) AS taken, SUM(CASE WHEN score > ? THEN 1 ELSE 0 END) AS above,
                       SUM(CASE WHEN score < ? THEN 1 ELSE 0 END) AS below, AVG(score * 100.0 / total) AS avg
                FROM attempts WHERE exam_id=? AND submitted_at IS NOT NULL AND total > 0""",
                attempt.dec("score"), attempt.dec("score"), exam);
        req.setAttribute("taken", s.num("taken"));
        req.setAttribute("rank", s.num("above") + 1);
        req.setAttribute("below", s.num("below"));
        req.setAttribute("classAvg", (int) Math.round(s.dec("avg")));
    }

    /** Lists subjects and topics, or builds a short quiz when a subject is chosen. */
    private void practice(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int subject = number(req, "subjectId");
        if (subject == 0) {
            req.setAttribute("subjects", Db.list("""
                    SELECT s.id, s.name, (SELECT COUNT(*) FROM questions q WHERE q.subject_id=s.id AND q.active) AS questions
                    FROM subjects s ORDER BY s.name"""));
            req.setAttribute("topics", Db.list("""
                    SELECT subject_id, topic, COUNT(*) AS n FROM questions WHERE active AND topic <> ''
                    GROUP BY subject_id, topic ORDER BY topic"""));
            view(req, res, "practice");
            return;
        }
        String topic = text(req, "topic");
        int count = Math.max(1, Math.min(20, number(req, "count") == 0 ? 10 : number(req, "count")));
        String sql = "SELECT * FROM questions WHERE subject_id=? AND active" + (topic.isEmpty() ? "" : " AND topic=?")
                + " ORDER BY RAND() LIMIT ?";
        List<Db.Row> questions = topic.isEmpty() ? Db.list(sql, subject, count) : Db.list(sql, subject, topic, count);
        if (questions.isEmpty()) {
            flash(req, "No questions found for that choice.");
            res.sendRedirect("/student/practice");
            return;
        }
        req.setAttribute("questions", questions);
        req.setAttribute("heading", Db.one("SELECT name FROM subjects WHERE id=?", subject).str("name")
                + (topic.isEmpty() ? "" : ": " + topic));
        view(req, res, "practice-quiz");
    }

    /** Grades a practice quiz on the server. Answers are never sent to the browser before this. */
    private void gradePractice(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        List<Db.Row> graded = new ArrayList<>();
        int right = 0;
        String[] ids = text(req, "ids").split(",");
        for (int i = 0; i < Math.min(ids.length, 20); i++) {
            int qid;
            try { qid = Integer.parseInt(ids[i].trim()); } catch (NumberFormatException e) { continue; }
            Db.Row q = Db.one("SELECT * FROM questions WHERE id=? AND active", qid);
            if (q == null) continue;
            String picked = text(req, "q" + qid);
            if (!picked.matches("[ABCD]")) picked = "";
            boolean ok = picked.equals(q.str("correct"));
            if (ok) right++;
            q.put("selected", picked.isEmpty() ? null : picked);
            graded.add(q);
            Db.run("INSERT INTO practice_log(user_id,question_id,correct,at) VALUES(?,?,?,?)",
                    user(req).num("id"), qid, ok, System.currentTimeMillis());
        }
        if (graded.isEmpty()) { res.sendRedirect("/student/practice"); return; }
        req.setAttribute("graded", graded);
        req.setAttribute("right", right);
        view(req, res, "practice-result");
    }

    private void progress(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Attempts.closeExpired();
        int me = user(req).num("id");
        req.setAttribute("history", Insights.history(me));
        req.setAttribute("topics", Insights.topics(me));
        req.setAttribute("practice", Db.one("""
                SELECT COUNT(*) AS n, SUM(CASE WHEN correct THEN 1 ELSE 0 END) AS ok FROM practice_log WHERE user_id=?""", me));
        view(req, res, "progress");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (path(req).equals("/practice")) { gradePractice(req, res); return; }
        if (path(req).equals("/start")) {
            int examId = number(req, "examId");
            Db.Row exam = Db.one("SELECT id, opens_at, closes_at FROM exams WHERE id=? AND published", examId);
            if (exam == null) {
                res.sendError(404);
                return;
            }
            boolean already = Db.one("SELECT id FROM attempts WHERE user_id=? AND exam_id=?", user(req).num("id"), examId) != null;
            long now = System.currentTimeMillis();
            if (!already && ((exam.get("opens_at") != null && now < exam.time("opens_at"))
                    || (exam.get("closes_at") != null && now > exam.time("closes_at")))) {
                flash(req, "This exam is not open right now. Check the opening and closing time.");
                res.sendRedirect("/home");
                return;
            }
            res.sendRedirect("/student/exam?id=" + Attempts.start(user(req).num("id"), examId));
            return;
        }
        Db.Row attempt = own(req, res);
        if (attempt == null) return;
        int id = attempt.num("id");
        switch (path(req)) {
            case "/save" -> res.setStatus(Attempts.save(attempt, number(req, "questionId"),
                    text(req, "selected"), text(req, "marked").equals("1")) ? 204 : 409);
            case "/tab" -> {
                Db.run("UPDATE attempts SET tab_switches=tab_switches+1 WHERE id=? AND submitted_at IS NULL", id);
                res.setStatus(204);
            }
            case "/submit" -> {
                // Save the final form too, in case an auto-save failed on the way.
                for (Db.Row a : Attempts.answers(id)) {
                    int q = a.num("question_id");
                    String selected = req.getParameter("q" + q);
                    if (selected != null) Attempts.save(attempt, q, selected, a.is("marked"));
                }
                Attempts.submit(id);
                Log.add(user(req).num("id"), "EXAM_SUBMITTED", "attempt id " + id);
                res.sendRedirect("/student/result?id=" + id);
            }
            default -> res.sendError(404);
        }
    }

    /** A student can only open their own attempt. */
    private Db.Row own(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Db.Row a = Attempts.find(number(req, "id"));
        if (a == null || a.num("user_id") != user(req).num("id")) {
            res.sendError(404);
            return null;
        }
        return a;
    }
}
