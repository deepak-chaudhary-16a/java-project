package exam;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Helpers shared by all servlets. */
abstract class BaseServlet extends HttpServlet {
    static void view(HttpServletRequest req, HttpServletResponse res, String name)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + name + ".jsp").forward(req, res);
    }

    static Db.Row user(HttpServletRequest req) { return (Db.Row) req.getAttribute("user"); }

    static String text(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    static int number(HttpServletRequest req, String name) {
        try {
            return Integer.parseInt(text(req, name));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Message shown once on the next page. */
    static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    static String path(HttpServletRequest req) {
        return req.getPathInfo() == null ? "/" : req.getPathInfo();
    }
}
