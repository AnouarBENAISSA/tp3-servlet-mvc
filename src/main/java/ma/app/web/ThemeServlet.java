package ma.app.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/theme")
public class ThemeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String value = "dark".equals(req.getParameter("value")) ? "dark" : "light"; // liste blanche
        Cookie cookie = new Cookie("theme", value);
        cookie.setMaxAge(30 * 24 * 60 * 60);   // 30 jours
        cookie.setPath("/");                   // valable pour tout le site
        resp.addCookie(cookie);
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}