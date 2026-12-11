package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.app.dao.ContrainteException;
import ma.app.dao.ProduitDao;
import ma.app.model.Produit;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/produits/list.jsp";
    private static final String VUE_FORM  = "/WEB-INF/views/produits/form.jsp";

    private ProduitDao dao;

    @Override
    public void init() {
        dao = (ProduitDao) getServletContext().getAttribute("produitDao");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null || action.isEmpty()) {
            req.setAttribute("produits", dao.rechercher(req.getParameter("q"), req.getParameter("tri")));
            req.getRequestDispatcher(VUE_LISTE).forward(req, resp);

        } else if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else if ("edit".equals(action)) {
            Long id = parseId(req.getParameter("id"));
            Optional<Produit> p = (id == null) ? Optional.empty() : dao.trouverParId(id);
            if (p.isEmpty()) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            req.setAttribute("produit", p.get());
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);

        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        // ---------- Suppression ----------
        if ("delete".equals(action)) {
            Long id = parseId(req.getParameter("id"));
            Optional<Produit> p = (id == null) ? Optional.empty() : dao.trouverParId(id);
            if (p.isEmpty()) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            try {
                dao.supprimer(id);
                flash(req, "Produit « " + p.get().getNom() + " » supprimé.");
            } catch (ContrainteException e) {
                flashErreur(req, "Impossible de supprimer « " + p.get().getNom() + " » : il a déjà été vendu.");
            }
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        // Création / modification 
        String idStr       = trim(req.getParameter("id"));
        String nom         = trim(req.getParameter("nom"));
        String description = trim(req.getParameter("description"));
        String prixStr     = trim(req.getParameter("prix"));
        String stockStr    = trim(req.getParameter("stock"));

        Map<String, String> erreurs = new LinkedHashMap<>();

        if (nom.isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        }

        BigDecimal prix = null;
        if (prixStr.isEmpty()) {
            erreurs.put("prix", "Le prix est obligatoire.");
        } else {
            try {
                prix = new BigDecimal(prixStr.replace(',', '.'));
                if (prix.signum() <= 0) erreurs.put("prix", "Le prix doit être strictement positif.");
            } catch (NumberFormatException e) {
                erreurs.put("prix", "Le prix doit être un nombre décimal.");
            }
        }

        int stock = 0;
        if (!stockStr.isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) erreurs.put("stock", "Le stock doit être supérieur ou égal à 0.");
            } catch (NumberFormatException e) {
                erreurs.put("stock", "Le stock doit être un entier.");
            }
        }

        if (description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères.");
        }

        Long id = null;
        if (!idStr.isEmpty()) {
            id = parseId(idStr);
            if (id == null || dao.trouverParId(id).isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        Produit produit = new Produit(id, nom, description, prix, stock);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);
            req.setAttribute("prixSaisi", prixStr);
            req.setAttribute("stockSaisi", stockStr);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        if (produit.getId() == null) dao.creer(produit); else dao.modifier(produit);
        flash(req, "Produit « " + nom + " » enregistré.");
        resp.sendRedirect(req.getContextPath() + "/produits");     // PRG
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }

    private static Long parseId(String s) {
        try { return Long.valueOf(s); } catch (NumberFormatException e) { return null; }
    }

    private static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    private static void flashErreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashErreur", message);
    }
}