<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="tab" value="${empty requestScope.tab ? param.tab : requestScope.tab}" />
<c:if test="${tab == 'addresses' and not requestScope.addressLoaded}">
  <c:redirect url="/address" />
</c:if>
<c:if test="${tab == 'orders' and requestScope.orders == null}">
  <c:redirect url="/orders" />
</c:if>
<c:if test="${tab != 'addresses' and tab != 'password' and tab != 'orders' and not requestScope.profileLoaded}">
  <c:redirect url="/user">
    <c:param name="action" value="profile" />
    <c:param name="edit" value="${param.edit == 'true'}" />
  </c:redirect>
</c:if>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Tài khoản của tôi</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/user.css">
</head>
<body class="account-body">
  <c:import url="/header.jsp" charEncoding="UTF-8" />
  <main class="user-page">
    <nav class="user-breadcrumb" aria-label="Đường dẫn">
      <a href="${pageContext.request.contextPath}/home.jsp">Trang chủ</a>
      <span>/</span>
      <span>Tài khoản</span>
    </nav>
    <header class="user-heading">
      <h1>Tài khoản của tôi</h1>
      <p>Quản lý thông tin và địa chỉ giao hàng của bạn.</p>
    </header>

    <div class="user-layout">
      <aside class="user-sidebar">
        <h2>Menu tài khoản</h2>
        <nav>
          <ul>
            <li><a href="${pageContext.request.contextPath}/user?action=profile" class="${tab != 'addresses' and tab != 'password' and tab != 'orders' ? 'active' : ''}">Thông tin cá nhân</a></li>
            <li><a href="${pageContext.request.contextPath}/address" class="${tab == 'addresses' ? 'active' : ''}">Địa chỉ của tôi</a></li>
            <li><a href="${pageContext.request.contextPath}/user.jsp?tab=password" class="${tab == 'password' ? 'active' : ''}">Đổi mật khẩu</a></li>
            <li><a href="${pageContext.request.contextPath}/orders" class="${tab == 'orders' ? 'active' : ''}">Đơn hàng của tôi</a></li>
          </ul>
        </nav>
      </aside>

      <div class="user-content">
        <c:choose>
          <c:when test="${tab == 'addresses'}">
            <c:import url="/address.jsp" charEncoding="UTF-8" />
          </c:when>
          <c:when test="${tab == 'password'}">
            <c:import url="/change-password.jsp" charEncoding="UTF-8" />
          </c:when>
          <c:when test="${tab == 'orders'}">
            <c:import url="/order-history.jsp" charEncoding="UTF-8" />
          </c:when>
          <c:otherwise>
            <c:import url="/profile.jsp" charEncoding="UTF-8" />
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </main>
  <c:import url="/footer.jsp" charEncoding="UTF-8" />
</body>
</html>
