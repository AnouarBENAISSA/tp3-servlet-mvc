# TP3 : Du Servlet au MVC — Réponses
**Nom Prénom :** Aziz Aymane  **Filière :** GINF2

### Question 1 : Pourquoi utilise-t-on un forward quand le login échoue, mais un sendRedirect quand il réussit ?

Échec → forward : Le traitement reste en interne. Cela permet de conserver les attributs de la requête (message d'erreur, login saisi) pour les réafficher sur la page de connexion.

Succès → redirect : Le serveur force le navigateur à faire une nouvelle requête GET vers le tableau de bord. Cela évite la double soumission du formulaire en cas de rafraîchissement de la page.

### Question 2 : Que se passe-t-il si l'utilisateur appuie sur F5 juste après avoir ajouté un produit, (a) si doPost fait un forward vers la liste, (b) si doPost fait un redirect ? Comment s'appelle ce pattern ?
(a) Avec un forward : Le navigateur renvoie la requête POST initiale, ce qui soumet à nouveau le formulaire et crée un produit en doublon.

(b) Avec un redirect : Le navigateur recharge simplement la dernière requête GET (la liste des produits), évitant ainsi tout doublon.

Pattern : C'est le pattern PRG (Post / Redirect / Get).

### Question 3 : Saisissez comme nom de produit <script>alert('XSS')</script>. Que se passe-t-il avec ${produit.nom} dans la liste ? Et avec <c:out value="${produit.nom}"/> ? Concluez.

Avec ${produit.nom} : L'expression n'échappe pas le HTML. Le script s'exécute dans le navigateur à chaque affichage de la liste (faille XSS stockée).

Avec <c:out value="${produit.nom}"/> : Les caractères spéciaux sont échappés par défaut (ex: < devient &lt;). Le script s'affiche comme du simple texte inoffensif.

Conclusion : Il faut toujours échapper les données provenant de l'utilisateur au moment de l'affichage.

### Question 4 : Quel est l'avantage du filtre par rapport à la vérification dans chaque servlet ? Citez deux autres usages classiques des filtres.

Avantage : Centralisation du code (DRY). La vérification de session se fait à un seul endroit, ce qui évite de dupliquer le code dans chaque servlet et empêche d'oublier de protéger une nouvelle route.

Autres usages classiques :

Journalisation (logs et mesure du temps de réponse).

Forcer l'encodage des requêtes (ex: UTF-8).

Gérer les en-têtes de sécurité (CORS) ou la compression.

