package ma.app.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter(urlPatterns = {"/dashboard", "/produits", "/produits/*", "/ventes"})
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        boolean connecte = session != null && session.getAttribute("user") != null;

        if (connecte) {
            chain.doFilter(request, response);
            return;
        }

        if ("GET".equalsIgnoreCase(req.getMethod())) {
            String url = req.getRequestURI().substring(req.getContextPath().length());
            if (req.getQueryString() != null) {
                url += "?" + req.getQueryString();
            }
            req.getSession().setAttribute("retour", url);
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}