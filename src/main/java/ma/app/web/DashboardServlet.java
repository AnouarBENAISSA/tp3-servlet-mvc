package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 1. récupérer "user" sans créer de session (false)
        HttpSession session = req.getSession(false);
        Object user = (session != null) ? session.getAttribute("user") : null;
        // 2. le placer dans la requête
        req.setAttribute("user", user);
        // 3. forward vers la vue
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}