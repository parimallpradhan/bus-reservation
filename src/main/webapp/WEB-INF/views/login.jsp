<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html><head><title>Login</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css"></head><body><jsp:include page="header.jsp"/>
<main class="card"><h2>Login</h2><c:if test="${param.registered eq '1'}"><p class="success">Registered successfully. Please log in.</p></c:if><c:if test="${not empty error}"><p class="error">${error}</p></c:if>
<form method="post" action="${pageContext.request.contextPath}/login"><label>Email<input type="email" name="email" required></label><label>Password<input type="password" name="password" required></label><button>Login</button></form></main></body></html>
