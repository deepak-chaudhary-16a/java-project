package exam;

import java.util.*;

/** The "intelligent" part: finds a student's strong and weak topics from exams and practice. */
final class Insights {
    /**
     * Accuracy per subject and topic, combining submitted exams and practice answers.
     * Each row: subject_id, subject, topic, n (questions seen), ok (answered right), percent. Weakest topic first.
     */
    static List<Db.Row> topics(int userId) {
        Map<String, Db.Row> merged = new HashMap<>();
        add(merged, Db.list("""
                SELECT s.id AS subject_id, s.name AS subject, q.topic, COUNT(*) AS n,
                       SUM(CASE WHEN a.selected = q.correct THEN 1 ELSE 0 END) AS ok
                FROM answers a JOIN attempts t ON t.id=a.attempt_id JOIN questions q ON q.id=a.question_id
                JOIN subjects s ON s.id=q.subject_id
                WHERE t.user_id=? AND t.submitted_at IS NOT NULL AND q.topic <> ''
                GROUP BY s.id, s.name, q.topic""", userId));
        add(merged, Db.list("""
                SELECT s.id AS subject_id, s.name AS subject, q.topic, COUNT(*) AS n,
                       SUM(CASE WHEN p.correct THEN 1 ELSE 0 END) AS ok
                FROM practice_log p JOIN questions q ON q.id=p.question_id JOIN subjects s ON s.id=q.subject_id
                WHERE p.user_id=? AND q.topic <> ''
                GROUP BY s.id, s.name, q.topic""", userId));
        List<Db.Row> out = new ArrayList<>(merged.values());
        for (Db.Row r : out) r.put("percent", r.num("n") == 0 ? 0 : r.num("ok") * 100 / r.num("n"));
        out.sort(Comparator.<Db.Row>comparingInt(r -> r.num("percent")).thenComparing(r -> r.str("topic")));
        return out;
    }

    private static void add(Map<String, Db.Row> merged, List<Db.Row> rows) {
        for (Db.Row r : rows) {
            String key = r.num("subject_id") + "|" + r.str("topic");
            Db.Row old = merged.get(key);
            if (old == null) merged.put(key, r);
            else {
                old.put("n", old.num("n") + r.num("n"));
                old.put("ok", old.num("ok") + r.num("ok"));
            }
        }
    }

    /** Submitted exams of this student, oldest first, each with a percent. */
    static List<Db.Row> history(int userId) {
        List<Db.Row> rows = Db.list("""
                SELECT a.id, a.score, a.total, a.submitted_at, e.title, e.pass_percent
                FROM attempts a JOIN exams e ON e.id=a.exam_id
                WHERE a.user_id=? AND a.submitted_at IS NOT NULL ORDER BY a.submitted_at""", userId);
        for (Db.Row r : rows) r.put("percent", Attempts.percent(r));
        return rows;
    }
}
