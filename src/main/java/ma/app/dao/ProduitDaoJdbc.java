package ma.app.dao;

import jakarta.annotation.Resource;
import ma.app.model.Produit;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDaoJdbc implements ProduitDao {
    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    private static final String SELECT =
            "SELECT id, nom, description, prix, stock FROM produit";   // pas de SELECT *

    @Override
    public List<Produit> trouverTous() {
        String sql = SELECT + " ORDER BY id";
        List<Produit> produits = new ArrayList<>();
        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) produits.add(versProduit(rs));
        } catch (SQLException e) {
            throw new DonneesException("Lecture des produits", e);
        }
        return produits;
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        boolean filtre = motCle != null && !motCle.isBlank();
        StringBuilder sql = new StringBuilder(SELECT);
        if (filtre) sql.append(" WHERE nom LIKE ?");
        sql.append(" ORDER BY ").append(clauseTri(tri));   // concaténation SÛRE : valeur issue de la liste blanche

        List<Produit> produits = new ArrayList<>();
        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (filtre) ps.setString(1, "%" + motCle.trim() + "%");   // la valeur passe par ?
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) produits.add(versProduit(rs));
            }
        } catch (SQLException e) {
            throw new DonneesException("Recherche des produits", e);
        }
        return produits;
    }

    /** Un ? ne peut pas remplacer un nom de colonne : on traduit le paramètre en fragment SQL connu. */
    private static String clauseTri(String tri) {
        if (tri == null) return "nom ASC";
        return switch (tri) {
            case "prix"      -> "prix ASC, nom ASC";
            case "prix_desc" -> "prix DESC, nom ASC";
            case "stock"     -> "stock ASC, nom ASC";
            default          -> "nom ASC";
        };
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = SELECT + " WHERE id = ?";
        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Lecture du produit " + id, e);
        }
    }

    @Override
    public Produit creer(Produit p) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) p.setId(cles.getLong(1));      // id généré par MySQL
            }
            return p;
        } catch (SQLException e) {
            throw new DonneesException("Création du produit " + p.getNom(), e);
        }
    }

    @Override
    public void modifier(Produit p) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getDescription());
            ps.setBigDecimal(3, p.getPrix());
            ps.setInt(4, p.getStock());
            ps.setLong(5, p.getId());
            if (ps.executeUpdate() != 1) {
                throw new DonneesException("Produit " + p.getId() + " introuvable");
            }
        } catch (SQLException e) {
            throw new DonneesException("Modification du produit " + p.getId(), e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            // 1451 = "Cannot delete a parent row: a foreign key constraint fails"
            if (e instanceof SQLIntegrityConstraintViolationException || e.getErrorCode() == 1451) {
                throw new ContrainteException("Le produit " + id + " est référencé par des ventes", e);
            }
            throw new DonneesException("Suppression du produit " + id, e);
        }
    }

    private static Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock"));
    }
}