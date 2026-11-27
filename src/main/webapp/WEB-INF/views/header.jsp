<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="nav"><a class="brand" href="${pageContext.request.contextPath}/">BusGo</a><nav>
<a href="${pageContext.request.contextPath}/search">Search</a>
<c:if test="${not empty sessionScope.userId}"><a href="${pageContext.request.contextPath}/bookings">My Bookings</a><a href="${pageContext.request.contextPath}/logout">Logout</a></c:if>
<c:if test="${empty sessionScope.userId}"><a href="${pageContext.request.contextPath}/login">Login</a><a href="${pageContext.request.contextPath}/register">Register</a></c:if>
</nav></header>
