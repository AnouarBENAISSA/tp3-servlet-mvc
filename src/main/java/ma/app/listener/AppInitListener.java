package ma.app.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.app.dao.ProduitDaoJdbc;
import ma.app.dao.VenteDaoJdbc;
import ma.app.model.ProduitDAO;
import ma.app.dao.ProduitDaoMemoire;

@WebListener
public class AppInitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ctx.setAttribute("produitDao", new ProduitDaoJdbc());
        ctx.setAttribute("venteDao", new VenteDaoJdbc());
    }
}