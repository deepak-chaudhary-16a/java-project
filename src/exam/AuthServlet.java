package exam;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

public class AuthServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getServletPath().equals("/logout")) { res.sendRedirect("/home"); return; }
        if (user(req) != null) { res.sendRedirect("/home"); return; }
        view(req, res, req.getServletPath().equals("/register") ? "register" : "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/logout" -> {
                if (user(req) != null) Log.add(user(req).num("id"), "LOGOUT", user(req).str("email"));
                req.getSession().invalidate();
                res.sendRedirect("/login");
            }
            case "/register" -> register(req, res);
            default -> login(req, res);
        }
    }

    private static final int MAX_FAILS = 5;
    private static final long LOCK_MS = 5 * 60_000L;

    private void login(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = text(req, "email").toLowerCase();
        Db.Row u = Db.one("SELECT id, password_hash, failed_logins, locked_until FROM users WHERE email=? AND active", email);
        long now = System.currentTimeMillis();
        // Brute force guard: after 5 wrong passwords the account waits 5 minutes.
        if (u != null && u.time("locked_until") > now) {
            long minutes = (u.time("locked_until") - now + 59_999) / 60_000;
            req.setAttribute("error", "Too many wrong attempts. Try again in " + minutes + " minute(s).");
            Log.add(u.num("id"), "LOGIN_LOCKED", email);
            view(req, res, "login");
            return;
        }
        if (u == null || !Passwords.matches(text(req, "password"), u.str("password_hash"))) {
            if (u != null) {
                int fails = u.num("failed_logins") + 1;
                if (fails >= MAX_FAILS) {
                    Db.run("UPDATE users SET failed_logins=0, locked_until=? WHERE id=?", now + LOCK_MS, u.num("id"));
                    Log.add(u.num("id"), "ACCOUNT_LOCKED", email + " after " + MAX_FAILS + " wrong passwords");
                } else {
                    Db.run("UPDATE users SET failed_logins=? WHERE id=?", fails, u.num("id"));
                    Log.add(u.num("id"), "LOGIN_FAILED", email);
                }
            } else {
                Log.add(null, "LOGIN_FAILED", email);
            }
            req.setAttribute("error", "Email or password is wrong. Check both and try again.");
            view(req, res, "login");
            return;
        }
        Db.run("UPDATE users SET failed_logins=0, locked_until=0 WHERE id=?", u.num("id"));
        Log.add(u.num("id"), "LOGIN", email);
        signIn(req, u.num("id"));
        res.sendRedirect("/home");
    }

    private void register(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String name = text(req, "name");
        String email = text(req, "email").toLowerCase();
        String password = text(req, "password");
        String error = Users.problem(name, email, password);
        if (error != null) {
            req.setAttribute("error", error);
            view(req, res, "register");
            return;
        }
        int id = Users.create(name, email, password, "STUDENT");
        Log.add(id, "REGISTER", email);
        signIn(req, id);
        res.sendRedirect("/home");
    }

    private void signIn(HttpServletRequest req, int userId) {
        req.changeSessionId(); // stops session fixation
        req.getSession().setAttribute("userId", userId);
    }
}
