<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
    <title>Historique des ventes</title>
    <jsp:include page="/WEB-INF/views/header.jsp"/>
</head>
<body class="${themeClass}">
<h1>Historique des ventes</h1>
<c:if test="${empty ventes}"><p>Aucune vente.</p></c:if>
<table border="1" cellpadding="5">
    <tr><th>Date</th><th>Produit</th><th>Quantité</th><th>Prix unitaire</th><th>Total</th></tr>
    <c:forEach items="${ventes}" var="v">
        <tr>
            <td><fmt:formatDate value="${v.date}" pattern="dd/MM/yyyy HH:mm"/></td>
            <td><c:out value="${v.produitNom}"/></td>
            <td>${v.quantite}</td>
            <td><fmt:formatNumber value="${v.prixUnitaire}" minFractionDigits="2" maxFractionDigits="2"/></td>
            <td><fmt:formatNumber value="${v.total}" minFractionDigits="2" maxFractionDigits="2"/></td>
        </tr>
    </c:forEach>
</table>
<a href="${ctx}/produits">Retour aux produits</a>
</body>
</html>