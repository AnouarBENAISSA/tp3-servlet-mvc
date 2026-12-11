package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/login.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if ("admin".equals(username) && "password".equals(password)) {
            HttpSession session = req.getSession();
            String retour = (String) session.getAttribute("retour");
            session.removeAttribute("retour");
            req.changeSessionId();
            session.setAttribute("user", username);
            session.setMaxInactiveInterval(30 * 60);
            if (retour == null || !retour.startsWith("/") || retour.startsWith("//")) {
                retour = "/dashboard";
            }
            resp.sendRedirect(req.getContextPath() + retour);
        } else {
            req.setAttribute("erreur", "Identifiants incorrects.");
            req.setAttribute("login", username);
            req.getRequestDispatcher(VIEW).forward(req, resp);
        }
    }
}