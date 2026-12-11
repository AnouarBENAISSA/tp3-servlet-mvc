# TP4 : Persistance JDBC — Réponses
**Nom Prénom :** Aymane Aziz  **Filière :** GINF2

## Question 1
Modifiées : ProduitDAO (devenue ProduitDaoMemoire), AppInitListener (1 ligne),
ProduitServlet (interface, Optional, tri, flash d'erreur), list.jsp, pom.xml, web.xml.
Identiques : Produit, LoginServlet, LogoutServlet, DashboardServlet, AuthFilter, login.jsp,
dashboard.jsp, form.jsp. Le passage mémoire → MySQL ne touche que le modèle : grâce au MVC
et à l'interface ProduitDao, le contrôleur et les vues ignorent comment les données sont stockées.

## Question 2
Un ? ne remplace qu'une valeur, pas un identifiant (colonne) : ORDER BY ? trierait par une
constante. Le tri est donc concaténé, mais traduit par une liste blanche (switch) : seules
quatre clauses connues sont possibles, le reste retombe sur "nom". La recherche ' OR '1'='1
passe par setString : c'est une donnée, pas du SQL. Elle cherche ce texte littéral et ne
renvoie aucun produit.

## Question 3
(a) Avec transaction : l'UPDATE du stock est annulé par rollback(), le stock est inchangé.
(b) Sans setAutoCommit(false) : l'UPDATE est validé immédiatement, l'INSERT échoue, le stock est
diminué sans ligne dans vente : base incohérente. Conclusion : deux écritures liées doivent être
dans une même transaction sur une même connexion (atomicité).

## Question 4
Le prix d'un produit change avec le temps. La vente doit conserver le prix réellement appliqué ;
relire produit.prix fausserait les totaux historiques (dénormalisation volontaire).