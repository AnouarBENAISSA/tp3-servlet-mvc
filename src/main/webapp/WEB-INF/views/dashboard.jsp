<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head><title>Tableau de bord</title>
  <jsp:include page="/WEB-INF/views/header.jsp"/></head>
<body class="${themeClass}">
<p>Thème :
  <a href="${ctx}/theme?value=dark">Sombre</a> |
  <a href="${ctx}/theme?value=light">Clair</a>
</p>
  <h1>Bienvenue <c:out value="${user}"/></h1>
  <a href="${ctx}/produits">Gestion des produits</a> |
  <a href="${ctx}/ventes">Historique des ventes</a>
  <a href="${ctx}/logout">Déconnexion</a>

</body>
</html>