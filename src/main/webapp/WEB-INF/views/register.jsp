<%@ page contentType="text/html;charset=UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html><head><title>Register</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css"></head><body><jsp:include page="header.jsp"/>
<main class="card"><h2>Create account</h2><c:if test="${not empty error}"><p class="error">${error}</p></c:if>
<form method="post" action="${pageContext.request.contextPath}/register"><label>Full name<input name="fullName" required maxlength="100"></label><label>Email<input type="email" name="email" required></label><label>Password (8+ characters)<input type="password" name="password" required minlength="8"></label><button>Register</button></form></main></body></html>
