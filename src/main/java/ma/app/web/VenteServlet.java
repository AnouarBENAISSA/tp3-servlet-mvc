package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.app.dao.ProduitDao;
import ma.app.dao.StockInsuffisantException;
import ma.app.dao.VenteDao;
import ma.app.model.Produit;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;
    private ProduitDao produitDao;

    @Override
    public void init() {
        venteDao = (VenteDao) getServletContext().getAttribute("venteDao");
        produitDao = (ProduitDao) getServletContext().getAttribute("produitDao");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        Long produitId = parseLong(req.getParameter("produitId"));
        Optional<Produit> produit = (produitId == null) ? Optional.empty() : produitDao.trouverParId(produitId);
        if (produit.isEmpty()) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }

        int quantite = parseInt(req.getParameter("quantite"));
        if (quantite <= 0) {
            flashErreur(req, "La quantité doit être un entier strictement positif.");
        } else {
            try {
                venteDao.vendre(produitId, quantite);
                flash(req, quantite + " × « " + produit.get().getNom() + " » vendu(s).");
            } catch (StockInsuffisantException e) {
                flashErreur(req, "Stock insuffisant pour « " + produit.get().getNom() + " » : "
                        + e.getStockDisponible() + " disponible(s), " + quantite + " demandé(s).");
            }
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("ventes", venteDao.historique());
        req.getRequestDispatcher("/WEB-INF/views/ventes/historique.jsp").forward(req, resp);
    }
    private static Long parseLong(String s) {
        try { return Long.valueOf(s); } catch (NumberFormatException e) { return null; }
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (RuntimeException e) { return 0; }
    }

    private static void flash(HttpServletRequest req, String m)       { req.getSession().setAttribute("flash", m); }
    private static void flashErreur(HttpServletRequest req, String m) { req.getSession().setAttribute("flashErreur", m); }
}