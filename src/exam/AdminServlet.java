package exam;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Accounts and subjects. */
public class AdminServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (path(req).equals("/log")) {
            req.setAttribute("entries", Db.list("""
                    SELECT l.at, l.action, l.detail, u.name FROM activity_log l LEFT JOIN users u ON u.id=l.user_id
                    ORDER BY l.id DESC LIMIT 200"""));
            view(req, res, "log");
            return;
        }
        req.setAttribute("stats", Db.one("""
                SELECT (SELECT COUNT(*) FROM users WHERE role='STUDENT') AS students,
                       (SELECT COUNT(*) FROM users WHERE role='TEACHER') AS teachers,
                       (SELECT COUNT(*) FROM exams) AS exams,
                       (SELECT COUNT(*) FROM questions WHERE active) AS questions,
                       (SELECT COUNT(*) FROM attempts WHERE submitted_at IS NOT NULL) AS submitted,
                       (SELECT COUNT(*) FROM users WHERE locked_until > ?) AS locked""", System.currentTimeMillis()));
        req.setAttribute("users", Db.list("SELECT id, name, email, role, active, locked_until FROM users ORDER BY role, name"));
        req.setAttribute("subjects", Db.list("""
                SELECT s.name, (SELECT COUNT(*) FROM questions q WHERE q.subject_id=s.id AND q.active) AS questions
                FROM subjects s ORDER BY s.name"""));
        view(req, res, "admin");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        switch (path(req)) {
            case "/user" -> {
                String name = text(req, "name");
                String email = text(req, "email").toLowerCase();
                String password = text(req, "password");
                String role = text(req, "role");
                String error = Users.problem(name, email, password);
                if (error == null && role.matches("ADMIN|TEACHER|STUDENT")) {
                    Users.create(name, email, password, role);
                    Log.add(user(req).num("id"), "ACCOUNT_ADDED", email + " as " + role);
                    flash(req, "Account added.");
                } else {
                    flash(req, error == null ? "Choose a role." : error);
                }
            }
            case "/toggle" -> {
                int id = number(req, "id");
                if (id == user(req).num("id")) flash(req, "You cannot block your own account.");
                else {
                    Db.run("UPDATE users SET active = NOT active WHERE id=?", id);
                    Log.add(user(req).num("id"), "ACCOUNT_TOGGLED", "user id " + id);
                }
            }
            case "/reset" -> {
                int id = number(req, "id");
                String error = Users.passwordProblem(text(req, "password"), text(req, "password"));
                if (error != null || Db.one("SELECT id FROM users WHERE id=?", id) == null) {
                    flash(req, error == null ? "User not found." : error);
                } else {
                    Users.setPassword(id, text(req, "password"));
                    Log.add(user(req).num("id"), "PASSWORD_RESET", "user id " + id);
                    flash(req, "Password reset. The account is also unlocked.");
                }
            }
            case "/unlock" -> {
                Db.run("UPDATE users SET failed_logins=0, locked_until=0 WHERE id=?", number(req, "id"));
                Log.add(user(req).num("id"), "ACCOUNT_UNLOCKED", "user id " + number(req, "id"));
                flash(req, "Account unlocked.");
            }
            case "/subject" -> {
                String name = text(req, "name");
                if (name.isEmpty() || name.length() > 60
                        || Db.one("SELECT id FROM subjects WHERE LOWER(name)=LOWER(?)", name) != null) {
                    flash(req, "Enter a new subject name of up to 60 characters.");
                } else {
                    Db.insert("INSERT INTO subjects(name) VALUES(?)", name);
                    Log.add(user(req).num("id"), "SUBJECT_ADDED", name);
                    flash(req, "Subject added.");
                }
            }
            default -> { res.sendError(404); return; }
        }
        res.sendRedirect("/admin");
    }
}
