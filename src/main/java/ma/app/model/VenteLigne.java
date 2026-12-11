package ma.app.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class VenteLigne {
    private final long id;
    private final Timestamp date;
    private final String produitNom;
    private final int quantite;
    private final BigDecimal prixUnitaire;
    private final BigDecimal total;

    public VenteLigne(long id, Timestamp date, String produitNom, int quantite,
                      BigDecimal prixUnitaire, BigDecimal total) {
        this.id = id; this.date = date; this.produitNom = produitNom;
        this.quantite = quantite; this.prixUnitaire = prixUnitaire; this.total = total;
    }
    public long getId() { return id; }
    public Timestamp getDate() { return date; }
    public String getProduitNom() { return produitNom; }
    public int getQuantite() { return quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public BigDecimal getTotal() { return total; }
}