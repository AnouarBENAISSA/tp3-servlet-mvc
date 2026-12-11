package ma.app.model;

import java.util.Locale;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDAO {
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDAO() {
        save(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        save(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    public List<Produit> findAll() {
        List<Produit> liste = new ArrayList<>(produits.values());
        liste.sort(Comparator.comparing(Produit::getId));
        return liste;
    }

    public Produit findById(Long id) {
        return produits.get(id);          // null si absent
    }

    public void save(Produit p) {
        if (p.getId() == null) p.setId(sequence.incrementAndGet());
        produits.put(p.getId(), p);
    }

    public void delete(Long id) {
        produits.remove(id);
    }

    public List<Produit> search(String q) {
        if (q == null || q.trim().isEmpty()) return findAll();
        String needle = q.trim().toLowerCase(Locale.ROOT);
        return findAll().stream()
                .filter(p -> p.getNom().toLowerCase(Locale.ROOT).contains(needle))
                .collect(java.util.stream.Collectors.toList());
    }


}