package exam;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Every logged-in user can change their own password here. */
public class AccountServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        view(req, res, "account");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int id = user(req).num("id");
        Db.Row row = Db.one("SELECT password_hash FROM users WHERE id=?", id);
        String error = null;
        if (!Passwords.matches(text(req, "current"), row.str("password_hash"))) error = "Your current password is not correct.";
        else error = Users.passwordProblem(text(req, "password"), text(req, "confirm"));
        if (error != null) {
            req.setAttribute("error", error);
            view(req, res, "account");
            return;
        }
        Users.setPassword(id, text(req, "password"));
        Log.add(id, "PASSWORD_CHANGED", user(req).str("email"));
        flash(req, "Password changed.");
        res.sendRedirect("/account");
    }
}
