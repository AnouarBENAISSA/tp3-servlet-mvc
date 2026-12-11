<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="themeClass" value="${cookie.theme.value == 'dark' ? 'dark' : ''}" scope="request"/>
<meta charset="UTF-8">
<style>
    body { font-family: Arial, sans-serif; margin: 2rem; }
    body.dark { background: #121212; color: #eee; }
    body.dark a { color: #8ab4f8; }
    body.dark table, body.dark th, body.dark td { border-color: #555; }
    body.dark input, body.dark textarea { background: #222; color: #eee; border: 1px solid #555; }
</style>