<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
    <title>Erreur</title>
    <jsp:include page="/WEB-INF/views/header.jsp"/>
</head>
<body class="${themeClass}">
<h1>Service momentanément indisponible</h1>
<p>Un problème est survenu avec la base de données. Réessayez dans quelques instants.</p>
<a href="${ctx}/dashboard">Retour au tableau de bord</a>
</body>
</html>