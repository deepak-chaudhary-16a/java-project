package exam;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/** Question bank, CSV import, exam setup, class results and exam analytics. */
public class TeacherServlet extends BaseServlet {
    private static final int MAX_IMPORT_ROWS = 500;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("subjects", Db.list("SELECT id, name FROM subjects ORDER BY name"));
        switch (path(req)) {
            case "/" -> {
                req.setAttribute("exams", Db.list("""
                        SELECT e.*, s.name AS subject,
                          (SELECT COUNT(*) FROM exam_questions x WHERE x.exam_id=e.id) AS questions,
                          (SELECT COUNT(*) FROM attempts a WHERE a.exam_id=e.id) AS taken
                        FROM exams e JOIN subjects s ON s.id=e.subject_id ORDER BY e.id DESC"""));
                view(req, res, "teacher");
            }
            case "/questions" -> questionList(req, res);
            case "/questions/edit" -> {
                Db.Row q = Db.one("SELECT * FROM questions WHERE id=? AND active", number(req, "id"));
                if (q == null) { res.sendError(404); return; }
                req.setAttribute("q", q);
                // Once a student has answered a question, its options and answer are locked so old results stay true.
                req.setAttribute("locked", Db.one("SELECT 1 AS x FROM answers WHERE question_id=?", q.num("id")) != null);
                view(req, res, "question-edit");
            }
            case "/import" -> view(req, res, "import");
            case "/sample.csv" -> {
                res.setContentType("text/csv; charset=UTF-8");
                res.setHeader("Content-Disposition", "attachment; filename=question-import-sample.csv");
                res.getWriter().print(SAMPLE_CSV);
            }
            case "/new" -> {
                int subjectId = number(req, "subjectId");
                req.setAttribute("questions", Db.list(
                        "SELECT id, body, marks, topic, difficulty FROM questions WHERE subject_id=? AND active ORDER BY id", subjectId));
                view(req, res, "exam-new");
            }
            case "/results", "/results.csv" -> results(req, res);
            case "/analytics" -> analytics(req, res);
            default -> res.sendError(404);
        }
    }

    private static final String SAMPLE_CSV = """
            question,option A,option B,option C,option D,correct,marks,topic,difficulty,explanation
            Which keyword creates an object in Java?,make,new,create,alloc,B,1,Basics,EASY,The new keyword allocates an object.
            "Which of these is a loop, with a comma in the text?",if,switch,while,case,C,2,Control flow,MEDIUM,"while repeats a block, so it is a loop."
            """;

    private void questionList(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int subjectId = number(req, "subjectId");
        String topic = text(req, "topic"), search = text(req, "search");
        StringBuilder sql = new StringBuilder(
                "SELECT q.*, s.name AS subject FROM questions q JOIN subjects s ON s.id=q.subject_id WHERE q.active");
        List<Object> args = new ArrayList<>();
        if (subjectId > 0) { sql.append(" AND q.subject_id=?"); args.add(subjectId); }
        if (!topic.isEmpty()) { sql.append(" AND q.topic=?"); args.add(topic); }
        if (!search.isEmpty()) {
            sql.append(" AND LOWER(q.body) LIKE ?");
            args.add("%" + search.toLowerCase().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%");
        }
        sql.append(" ORDER BY s.name, q.id DESC");
        req.setAttribute("questions", Db.list(sql.toString(), args.toArray()));
        req.setAttribute("topics", Db.list("SELECT DISTINCT topic FROM questions WHERE active AND topic<>'' ORDER BY topic"));
        view(req, res, "questions");
    }

    private void results(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Attempts.closeExpired();
        Db.Row exam = Db.one("SELECT * FROM exams WHERE id=?", number(req, "id"));
        if (exam == null) { res.sendError(404); return; }
        List<Db.Row> rows = Db.list("""
                SELECT a.*, u.name, u.email FROM attempts a JOIN users u ON u.id=a.user_id
                WHERE a.exam_id=? ORDER BY a.score DESC, a.submitted_at""", exam.num("id"));
        if (path(req).endsWith(".csv")) {
            res.setContentType("text/csv; charset=UTF-8");
            res.setHeader("Content-Disposition", "attachment; filename=results-" + exam.num("id") + ".csv");
            PrintWriter out = res.getWriter();
            out.println("Rank,Name,Email,Score,Total,Percent,Result,Minutes taken,Tab switches");
            int rank = 0;
            for (Db.Row r : rows) {
                if (r.get("submitted_at") == null) continue;
                rank++;
                int pct = Attempts.percent(r);
                out.println(rank + "," + cell(r.str("name")) + "," + cell(r.str("email")) + "," + r.dec("score") + ","
                        + r.num("total") + "," + pct + "," + (pct >= exam.num("pass_percent") ? "Pass" : "Fail") + ","
                        + (r.time("submitted_at") - r.time("started_at")) / 60000 + "," + r.num("tab_switches"));
            }
            return;
        }
        req.setAttribute("exam", exam);
        req.setAttribute("rows", rows);
        view(req, res, "results");
    }

    /** Score spread, hardest questions and students to look at, for one exam. */
    private void analytics(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Attempts.closeExpired();
        Db.Row exam = Db.one("SELECT e.*, s.name AS subject FROM exams e JOIN subjects s ON s.id=e.subject_id WHERE e.id=?",
                number(req, "id"));
        if (exam == null) { res.sendError(404); return; }
        int id = exam.num("id");
        List<Db.Row> done = Db.list("""
                SELECT a.*, u.name, u.email FROM attempts a JOIN users u ON u.id=a.user_id
                WHERE a.exam_id=? AND a.submitted_at IS NOT NULL ORDER BY a.score""", id);

        int[] buckets = new int[10];
        List<Integer> percents = new ArrayList<>();
        int passed = 0;
        long totalTime = 0;
        for (Db.Row r : done) {
            int p = Attempts.percent(r);
            percents.add(p);
            buckets[Math.min(9, p / 10)]++;
            if (p >= exam.num("pass_percent")) passed++;
            totalTime += r.time("submitted_at") - r.time("started_at");
        }
        Collections.sort(percents);
        int n = percents.size();
        req.setAttribute("count", n);
        req.setAttribute("passed", passed);
        req.setAttribute("buckets", buckets);
        req.setAttribute("avg", n == 0 ? 0 : percents.stream().mapToInt(Integer::intValue).sum() / n);
        req.setAttribute("median", n == 0 ? 0 : (n % 2 == 1 ? percents.get(n / 2) : (percents.get(n / 2 - 1) + percents.get(n / 2)) / 2));
        req.setAttribute("high", n == 0 ? 0 : percents.get(n - 1));
        req.setAttribute("low", n == 0 ? 0 : percents.get(0));
        req.setAttribute("avgTime", n == 0 ? 0L : totalTime / n);
        List<Db.Row> flagged = new ArrayList<>();
        for (Db.Row r : done) if (r.num("tab_switches") >= 3) flagged.add(r);
        req.setAttribute("flagged", flagged);

        List<Db.Row> perQuestion = Db.list("""
                SELECT q.id, q.body, q.topic, q.correct, COUNT(*) AS n,
                       SUM(CASE WHEN a.selected = q.correct THEN 1 ELSE 0 END) AS ok,
                       SUM(CASE WHEN a.selected IS NULL THEN 1 ELSE 0 END) AS skipped
                FROM answers a JOIN attempts t ON t.id=a.attempt_id JOIN questions q ON q.id=a.question_id
                WHERE t.exam_id=? AND t.submitted_at IS NOT NULL GROUP BY q.id, q.body, q.topic, q.correct""", id);
        // The wrong option students pick most often, per question.
        Map<Integer, String> trap = new HashMap<>();
        Map<Integer, Integer> trapCount = new HashMap<>();
        for (Db.Row w : Db.list("""
                SELECT a.question_id, a.selected, COUNT(*) AS c FROM answers a
                JOIN attempts t ON t.id=a.attempt_id JOIN questions q ON q.id=a.question_id
                WHERE t.exam_id=? AND t.submitted_at IS NOT NULL AND a.selected IS NOT NULL AND a.selected <> q.correct
                GROUP BY a.question_id, a.selected""", id)) {
            if (w.num("c") > trapCount.getOrDefault(w.num("question_id"), 0)) {
                trapCount.put(w.num("question_id"), w.num("c"));
                trap.put(w.num("question_id"), w.str("selected"));
            }
        }
        for (Db.Row q : perQuestion) {
            q.put("percent", q.num("n") == 0 ? 0 : q.num("ok") * 100 / q.num("n"));
            q.put("trap", trap.getOrDefault(q.num("id"), ""));
        }
        perQuestion.sort(Comparator.comparingInt(q -> q.num("percent"))); // hardest first
        req.setAttribute("questions", perQuestion);
        req.setAttribute("exam", exam);
        view(req, res, "analytics");
    }

    /** Quotes a CSV value and stops Excel from running it as a formula. */
    private static String cell(String v) {
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) v = "'" + v;
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int me = user(req).num("id");
        switch (path(req)) {
            case "/questions" -> {
                addQuestion(req);
                res.sendRedirect("/teacher/questions");
            }
            case "/questions/edit" -> {
                int id = editQuestion(req);
                res.sendRedirect(id == 0 ? "/teacher/questions" : "/teacher/questions/edit?id=" + id);
            }
            case "/import" -> importQuestions(req, res);
            case "/questions/remove" -> {
                // Questions are hidden, not deleted, so old results stay correct.
                int id = number(req, "id");
                if (Db.one("SELECT 1 AS x FROM exam_questions WHERE question_id=?", id) != null) {
                    flash(req, "This question is part of an exam. Delete that exam first.");
                } else {
                    Db.run("UPDATE questions SET active=FALSE WHERE id=?", id);
                    flash(req, "Question removed.");
                }
                res.sendRedirect("/teacher/questions");
            }
            case "/new" -> createExam(req, res);
            case "/publish" -> {
                Db.run("UPDATE exams SET published = NOT published WHERE id=?", number(req, "id"));
                Log.add(me, "EXAM_PUBLISH_TOGGLED", "exam id " + number(req, "id"));
                res.sendRedirect("/teacher");
            }
            case "/delete" -> {
                Db.run("DELETE FROM exams WHERE id=?", number(req, "id"));
                Log.add(me, "EXAM_DELETED", "exam id " + number(req, "id"));
                flash(req, "Exam deleted.");
                res.sendRedirect("/teacher");
            }
            case "/reset" -> {
                Db.run("DELETE FROM attempts WHERE id=?", number(req, "attemptId"));
                Log.add(me, "RETAKE_ALLOWED", "attempt id " + number(req, "attemptId"));
                flash(req, "Attempt cleared. The student can take the exam again.");
                res.sendRedirect("/teacher/results?id=" + number(req, "examId"));
            }
            default -> res.sendError(404);
        }
    }

    /** Checks one question. Returns the reason it cannot be saved, or null when it is fine. */
    private static String questionProblem(String[] v, String correct, int marks, String topic, String difficulty,
                                          String explanation) {
        for (String s : v) if (s.isEmpty() || s.length() > 500) return "Fill the question and all four options (up to 500 characters each).";
        if (!correct.matches("[ABCD]") || marks < 1 || marks > 20) return "Choose the correct option and marks from 1 to 20.";
        if (topic.length() > 60) return "Topic can be up to 60 characters.";
        if (!difficulty.matches("EASY|MEDIUM|HARD")) return "Difficulty must be easy, medium or hard.";
        if (explanation.length() > 500) return "Explanation can be up to 500 characters.";
        return null;
    }

    private void addQuestion(HttpServletRequest req) {
        String[] v = {text(req, "body"), text(req, "a"), text(req, "b"), text(req, "c"), text(req, "d")};
        String correct = text(req, "correct"), topic = text(req, "topic"), difficulty = text(req, "difficulty");
        String explanation = text(req, "explanation");
        int marks = number(req, "marks"), subject = number(req, "subjectId");
        String error = questionProblem(v, correct, marks, topic, difficulty, explanation);
        if (error == null && Db.one("SELECT id FROM subjects WHERE id=?", subject) == null) error = "Choose a subject.";
        if (error != null) { flash(req, error); return; }
        Db.insert("INSERT INTO questions(subject_id,body,opt_a,opt_b,opt_c,opt_d,correct,marks,topic,difficulty,explanation) "
                + "VALUES(?,?,?,?,?,?,?,?,?,?,?)", subject, v[0], v[1], v[2], v[3], v[4], correct, marks, topic, difficulty, explanation);
        Log.add(user(req).num("id"), "QUESTION_ADDED", v[0]);
        flash(req, "Question added.");
    }

    /** Returns the question id to show again, or 0 when it is gone. */
    private int editQuestion(HttpServletRequest req) {
        int id = number(req, "id");
        Db.Row old = Db.one("SELECT * FROM questions WHERE id=? AND active", id);
        if (old == null) { flash(req, "Question not found."); return 0; }
        boolean locked = Db.one("SELECT 1 AS x FROM answers WHERE question_id=?", id) != null;
        String topic = text(req, "topic"), difficulty = text(req, "difficulty"), explanation = text(req, "explanation");
        String[] v = locked
                ? new String[] {text(req, "body"), old.str("opt_a"), old.str("opt_b"), old.str("opt_c"), old.str("opt_d")}
                : new String[] {text(req, "body"), text(req, "a"), text(req, "b"), text(req, "c"), text(req, "d")};
        String correct = locked ? old.str("correct") : text(req, "correct");
        int marks = locked ? old.num("marks") : number(req, "marks");
        String error = questionProblem(v, correct, marks, topic, difficulty, explanation);
        if (error != null) { flash(req, error); return id; }
        Db.run("UPDATE questions SET body=?, opt_a=?, opt_b=?, opt_c=?, opt_d=?, correct=?, marks=?, topic=?, difficulty=?, "
                + "explanation=? WHERE id=?", v[0], v[1], v[2], v[3], v[4], correct, marks, topic, difficulty, explanation, id);
        Log.add(user(req).num("id"), "QUESTION_EDITED", "question id " + id);
        flash(req, "Question updated.");
        return id;
    }

    /** Columns: question, A, B, C, D, correct, [marks], [topic], [difficulty], [explanation]. */
    private void importQuestions(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int subject = number(req, "subjectId");
        String csv = req.getParameter("csv") == null ? "" : req.getParameter("csv");
        List<String> errors = new ArrayList<>();
        int imported = 0;
        if (Db.one("SELECT id FROM subjects WHERE id=?", subject) == null) {
            errors.add("Choose a subject.");
        } else if (csv.isBlank() || csv.length() > 300_000) {
            errors.add("Paste the CSV text, or choose a file (up to 300 KB).");
        } else {
            List<String[]> rows = Csv.parse(csv);
            if (!rows.isEmpty() && rows.get(0)[0].equalsIgnoreCase("question")) rows.remove(0); // header row
            if (rows.size() > MAX_IMPORT_ROWS) {
                errors.add("Too many rows. Import up to " + MAX_IMPORT_ROWS + " questions at a time.");
            } else {
                List<Object[]> good = new ArrayList<>();
                for (int i = 0; i < rows.size(); i++) {
                    String[] r = rows.get(i);
                    String where = "Question " + (i + 1) + ": ";
                    if (r.length < 6) { errors.add(where + "needs at least 6 columns (question, four options, correct)."); continue; }
                    String correct = r[5].toUpperCase();
                    int marks = 1;
                    if (r.length > 6 && !r[6].isEmpty()) {
                        try { marks = Integer.parseInt(r[6]); } catch (NumberFormatException e) { marks = 0; }
                    }
                    String topic = r.length > 7 ? r[7] : "";
                    String difficulty = r.length > 8 && !r[8].isEmpty() ? r[8].toUpperCase() : "MEDIUM";
                    String explanation = r.length > 9 ? r[9] : "";
                    String error = questionProblem(new String[] {r[0], r[1], r[2], r[3], r[4]}, correct, marks, topic,
                            difficulty, explanation);
                    if (error != null) errors.add(where + error);
                    else good.add(new Object[] {subject, r[0], r[1], r[2], r[3], r[4], correct, marks, topic, difficulty, explanation});
                }
                // Valid rows are saved together. Rows with mistakes are skipped and listed for the teacher.
                imported = Db.transaction(c -> {
                    for (Object[] g : good) {
                        Db.insert(c, "INSERT INTO questions(subject_id,body,opt_a,opt_b,opt_c,opt_d,correct,marks,topic,difficulty,"
                                + "explanation) VALUES(?,?,?,?,?,?,?,?,?,?,?)", g);
                    }
                    return good.size();
                });
                if (imported > 0) Log.add(user(req).num("id"), "QUESTIONS_IMPORTED", imported + " questions");
            }
        }
        req.setAttribute("subjects", Db.list("SELECT id, name FROM subjects ORDER BY name"));
        req.setAttribute("imported", imported);
        req.setAttribute("errors", errors);
        view(req, res, "import");
    }

    private static Long parseTime(String s) {
        if (s.isEmpty()) return null;
        return LocalDateTime.parse(s).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private void createExam(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int subject = number(req, "subjectId");
        String title = text(req, "title");
        int minutes = number(req, "minutes");
        int pass = number(req, "pass");
        double negative = switch (text(req, "negative")) { case "0.25" -> 0.25; case "0.5" -> 0.5; default -> 0; };
        Long opens = null, closes = null;
        boolean badTime = false;
        try {
            opens = parseTime(text(req, "opens"));
            closes = parseTime(text(req, "closes"));
        } catch (java.time.format.DateTimeParseException e) {
            badTime = true;
        }
        if (opens != null && closes != null && closes <= opens) badTime = true;
        String[] chosen = req.getParameterValues("question");
        List<Integer> ids = new ArrayList<>();
        if (chosen != null) {
            for (Db.Row q : Db.list("SELECT id FROM questions WHERE subject_id=? AND active", subject)) {
                if (Arrays.asList(chosen).contains(q.str("id"))) ids.add(q.num("id"));
            }
        }
        if (badTime) {
            flash(req, "The closing time must be after the opening time.");
            res.sendRedirect("/teacher/new?subjectId=" + subject);
            return;
        }
        if (title.isEmpty() || title.length() > 100 || minutes < 1 || minutes > 300 || pass < 1 || pass > 100 || ids.isEmpty()) {
            flash(req, "Give a title, a time of 1 to 300 minutes, a pass mark of 1 to 100 and pick at least one question.");
            res.sendRedirect("/teacher/new?subjectId=" + subject);
            return;
        }
        int examId = Db.insert(
                "INSERT INTO exams(subject_id,title,duration_min,negative_marks,pass_percent,created_by,opens_at,closes_at) "
                        + "VALUES(?,?,?,?,?,?,?,?)", subject, title, minutes, negative, pass, user(req).num("id"), opens, closes);
        for (int q : ids) Db.run("INSERT INTO exam_questions(exam_id,question_id) VALUES(?,?)", examId, q);
        Log.add(user(req).num("id"), "EXAM_CREATED", title + " (" + ids.size() + " questions)");
        flash(req, "Exam saved as a draft. Publish it when students should see it.");
        res.sendRedirect("/teacher");
    }
}
