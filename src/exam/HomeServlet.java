package exam;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Sends each role to its own dashboard. */
public class HomeServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        switch (user(req).str("role")) {
            case "ADMIN" -> res.sendRedirect("/admin");
            case "TEACHER" -> res.sendRedirect("/teacher");
            default -> {
                Attempts.closeExpired();
                req.setAttribute("exams", Db.list("""
                        SELECT e.id, e.title, e.duration_min, e.negative_marks, e.pass_percent, e.opens_at, e.closes_at, s.name AS subject,
                               a.id AS attempt_id, a.submitted_at, a.score, a.total,
                               (SELECT COUNT(*) FROM exam_questions x WHERE x.exam_id=e.id) AS questions
                        FROM exams e JOIN subjects s ON s.id=e.subject_id
                        LEFT JOIN attempts a ON a.exam_id=e.id AND a.user_id=?
                        WHERE e.published OR a.id IS NOT NULL ORDER BY e.id DESC""", user(req).num("id")));
                view(req, res, "student");
            }
        }
    }
}
