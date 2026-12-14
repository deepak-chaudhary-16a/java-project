package exam;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Runs before every request: login check, role check and CSRF check. */
public class SecurityFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        String path = req.getRequestURI().substring(req.getContextPath().length());
        res.setHeader("X-Frame-Options", "DENY");
        res.setHeader("X-Content-Type-Options", "nosniff");

        if (path.startsWith("/static/")) {
            chain.doFilter(req, res);
            return;
        }
        res.setHeader("Cache-Control", "no-store");

        HttpSession session = req.getSession(true);
        if (session.getAttribute("csrf") == null) session.setAttribute("csrf", Passwords.token());

        if ("POST".equals(req.getMethod())
                && !session.getAttribute("csrf").equals(req.getParameter("csrf"))) {
            res.sendError(403);
            return;
        }

        Db.Row user = null;
        Integer id = (Integer) session.getAttribute("userId");
        if (id != null) user = Db.one("SELECT id, name, email, role FROM users WHERE id=? AND active", id);
        req.setAttribute("user", user);

        boolean open = path.equals("/login") || path.equals("/register");
        if (user == null && !open) {
            res.sendRedirect("/login");
            return;
        }
        String role = user == null ? "" : user.str("role");
        if ((path.startsWith("/admin") && !role.equals("ADMIN"))
                || (path.startsWith("/teacher") && !role.equals("TEACHER") && !role.equals("ADMIN"))
                || (path.startsWith("/student") && !role.equals("STUDENT"))) {
            res.sendError(403);
            return;
        }
        if (path.equals("/")) {
            res.sendRedirect("/home");
            return;
        }
        chain.doFilter(req, res);
    }
}
