package ma.app.dao;

import ma.app.model.VenteLigne;

import java.util.List;

public interface VenteDao {
    void vendre(long produitId, int quantite) throws StockInsuffisantException;
    List<VenteLigne> historique();

}