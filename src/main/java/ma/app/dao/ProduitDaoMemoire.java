package ma.app.dao;

import ma.app.model.Produit;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDaoMemoire implements ProduitDao {
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    @Override
    public List<Produit> trouverTous() {
        List<Produit> liste = new ArrayList<>(produits.values());
        liste.sort(Comparator.comparing(Produit::getId));
        return liste;
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String aiguille = (motCle == null) ? "" : motCle.trim().toLowerCase(Locale.ROOT);
        List<Produit> liste = new ArrayList<>();
        for (Produit p : produits.values()) {
            if (p.getNom().toLowerCase(Locale.ROOT).contains(aiguille)) liste.add(p);
        }
        liste.sort(comparateur(tri));
        return liste;
    }

    // Liste blanche : toute valeur inconnue retombe sur "nom"
    private static Comparator<Produit> comparateur(String tri) {
        Comparator<Produit> parNom = Comparator.comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER);
        if (tri == null) return parNom;
        return switch (tri) {
            case "prix"      -> Comparator.comparing(Produit::getPrix).thenComparing(parNom);
            case "prix_desc" -> Comparator.comparing(Produit::getPrix).reversed().thenComparing(parNom);
            case "stock"     -> Comparator.comparingInt(Produit::getStock).thenComparing(parNom);
            default          -> parNom;
        };
    }

    @Override
    public Optional<Produit> trouverParId(long id) { return Optional.ofNullable(produits.get(id)); }

    @Override
    public Produit creer(Produit p) {
        p.setId(sequence.incrementAndGet());
        produits.put(p.getId(), p);
        return p;
    }

    @Override
    public void modifier(Produit p) { produits.replace(p.getId(), p); }

    @Override
    public void supprimer(long id) { produits.remove(id); }
}