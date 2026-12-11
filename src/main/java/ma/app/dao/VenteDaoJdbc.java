package ma.app.dao;

import ma.app.model.VenteLigne;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VenteDaoJdbc implements VenteDao {

    private static final String SQL_VERROUILLER =
            "SELECT prix, stock FROM produit WHERE id = ? FOR UPDATE";
    private static final String SQL_DIMINUER =
            "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
    private static final String SQL_INSERER =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

    @Override
    public void vendre(long produitId, int quantite) throws StockInsuffisantException {
        try (Connection conn = FabriqueConnexion.getConnexion()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal prix;
                int stock;

                try (PreparedStatement ps = conn.prepareStatement(SQL_VERROUILLER)) {
                    ps.setLong(1, produitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new DonneesException("Produit introuvable : " + produitId);
                        prix = rs.getBigDecimal("prix");
                        stock = rs.getInt("stock");
                    }
                }
                if (stock < quantite) {
                    throw new StockInsuffisantException(
                            "Stock insuffisant : " + stock + " disponible(s), " + quantite + " demandé(s)", stock);
                }

                try (PreparedStatement ps = conn.prepareStatement(SQL_DIMINUER)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Stock non modifié pour le produit " + produitId);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERER)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | StockInsuffisantException | RuntimeException e) {
                annuler(conn, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new DonneesException("Vente du produit " + produitId, e);
        }
    }
    @Override
    public List<VenteLigne> historique() {
        String sql = "SELECT v.id, v.date_vente, p.nom, v.quantite, v.prix_unitaire,\n" +
                     "       v.quantite * v.prix_unitaire AS total\n" +
                     "FROM vente v\n" +
                     "JOIN produit p ON p.id = v.produit_id\n" +
                     "ORDER BY v.date_vente DESC, v.id DESC\n";
        List<VenteLigne> lignes = new ArrayList<>();
        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lignes.add(new VenteLigne(rs.getLong("id"), rs.getTimestamp("date_vente"),
                        rs.getString("nom"), rs.getInt("quantite"),
                        rs.getBigDecimal("prix_unitaire"), rs.getBigDecimal("total")));
            }
        } catch (SQLException e) {
            throw new DonneesException("Lecture de l'historique des ventes", e);
        }
        return lignes;
    }

    private static void annuler(Connection conn, Exception cause) {
        try {
            conn.rollback();
        } catch (SQLException ex) {
            cause.addSuppressed(ex);
        }
    }
}