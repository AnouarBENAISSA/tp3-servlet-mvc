<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="prixVal"  value="${empty prixSaisi  ? produit.prix  : prixSaisi}"/>
<c:set var="stockVal" value="${empty stockSaisi ? produit.stock : stockSaisi}"/>
<!DOCTYPE html>
<html>
<head>
  <title>Produit</title>
  <style>.err{color:red;display:block}</style>
  <jsp:include page="/WEB-INF/views/header.jsp"/>
</head>
<body class="${themeClass}">
  <h1>
    <c:choose>
      <c:when test="${empty produit.id}">Nouveau produit</c:when>
      <c:otherwise>Modifier le produit</c:otherwise>
    </c:choose>
  </h1>

  <%-- novalidate : pour que la validation SERVEUR soit testable (test n°5) --%>
  <form method="post" action="${ctx}/produits" novalidate>
    <c:if test="${not empty produit.id}">
      <input type="hidden" name="id" value="${produit.id}">
    </c:if>

    <p>Nom :
      <input type="text" name="nom" value="<c:out value='${produit.nom}'/>">
      <span class="err"><c:out value="${erreurs.nom}"/></span>
    </p>
    <p>Description :
      <textarea name="description"><c:out value="${produit.description}"/></textarea>
      <span class="err"><c:out value="${erreurs.description}"/></span>
    </p>
    <p>Prix :
      <input type="text" name="prix" value="<c:out value='${prixVal}'/>">
      <span class="err"><c:out value="${erreurs.prix}"/></span>
    </p>
    <p>Stock :
      <input type="text" name="stock" value="<c:out value='${stockVal}'/>">
      <span class="err"><c:out value="${erreurs.stock}"/></span>
    </p>

    <button type="submit">Enregistrer</button>
    <a href="${ctx}/produits">Annuler</a>
  </form>
</body>
</html>