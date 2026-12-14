package exam;

import java.sql.*;
import java.util.*;

/** Rules of an exam attempt. Time is always checked here on the server, never trusted from the browser. */
public final class Attempts {
    private static final long GRACE_MS = 5_000;

    /** Starts an attempt, or returns the one already running. */
    static synchronized int start(int userId, int examId) {
        Db.Row old = Db.one("SELECT id FROM attempts WHERE user_id=? AND exam_id=?", userId, examId);
        if (old != null) return old.num("id");

        List<Db.Row> questions = Db.list("SELECT question_id FROM exam_questions WHERE exam_id=?", examId);
        Collections.shuffle(questions); // every student gets a different order
        return Db.transaction(c -> {
            int id = Db.insert(c, "INSERT INTO attempts(user_id,exam_id,started_at) VALUES(?,?,?)",
                    userId, examId, System.currentTimeMillis());
            int position = 1;
            for (Db.Row q : questions) {
                try (PreparedStatement p = Db.prepare(c,
                        "INSERT INTO answers(attempt_id,question_id,position) VALUES(?,?,?)",
                        id, q.num("question_id"), position++)) {
                    p.executeUpdate();
                }
            }
            return id;
        });
    }

    static Db.Row find(int attemptId) {
        return Db.one("""
                SELECT a.*, e.title, e.duration_min, e.negative_marks, e.pass_percent, s.name AS subject,
                       u.name AS student
                FROM attempts a JOIN exams e ON e.id=a.exam_id JOIN subjects s ON s.id=e.subject_id
                JOIN users u ON u.id=a.user_id WHERE a.id=?""", attemptId);
    }

    static List<Db.Row> answers(int attemptId) {
        return Db.list("""
                SELECT a.question_id, a.position, a.selected, a.marked, q.body, q.opt_a, q.opt_b, q.opt_c,
                       q.opt_d, q.correct, q.marks, q.topic, q.explanation
                FROM answers a JOIN questions q ON q.id=a.question_id
                WHERE a.attempt_id=? ORDER BY a.position""", attemptId);
    }

    public static long deadline(Db.Row attempt) {
        return attempt.time("started_at") + attempt.num("duration_min") * 60_000L;
    }

    static boolean expired(Db.Row attempt) {
        return System.currentTimeMillis() > deadline(attempt) + GRACE_MS;
    }

    static boolean save(Db.Row attempt, int questionId, String selected, boolean marked) {
        if (attempt.get("submitted_at") != null || expired(attempt)) return false;
        String choice = selected.matches("[ABCD]") ? selected : null;
        return Db.run("UPDATE answers SET selected=?, marked=? WHERE attempt_id=? AND question_id=?",
                choice, marked, attempt.num("id"), questionId) == 1;
    }

    /** Checks the answers and stores the score. Safe to call twice. */
    static void submit(int attemptId) {
        Db.Row attempt = find(attemptId);
        if (attempt == null || attempt.get("submitted_at") != null) return;
        double score = 0;
        int total = 0;
        for (Db.Row a : answers(attemptId)) {
            total += a.num("marks");
            if (a.get("selected") == null) continue;
            if (a.str("selected").equals(a.str("correct"))) score += a.num("marks");
            else score -= attempt.dec("negative_marks");
        }
        Db.run("UPDATE attempts SET submitted_at=?, score=?, total=? WHERE id=? AND submitted_at IS NULL",
                Math.min(System.currentTimeMillis(), deadline(attempt)), Math.max(0, score), total, attemptId);
    }

    /** Submits attempts whose time ran out while the student was away. */
    static void closeExpired() {
        for (Db.Row r : Db.list("SELECT id FROM attempts WHERE submitted_at IS NULL")) {
            Db.Row a = find(r.num("id"));
            if (expired(a)) submit(a.num("id"));
        }
    }

    public static int percent(Db.Row attempt) {
        return attempt.num("total") == 0 ? 0 : (int) Math.floor(attempt.dec("score") * 100 / attempt.num("total"));
    }
}
