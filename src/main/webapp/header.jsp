<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/17/2026
  Time: 11:25 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!-- Header chính -->
<header class="site-header">
  <div class="container header-inner">
    <div class="header-left">
      <a href="${pageContext.request.contextPath}/home.jsp"
         class="brand-logo">Stryde</a>
      <nav class="main-nav">
        <a href="${pageContext.request.contextPath}/home.jsp"
           class="${param.activePage == 'home' ? 'active' : ''}">
          Trang chủ
        </a>
        <a href="${pageContext.request.contextPath}/product"
           class="${param.activePage == 'product' ? 'active' : ''}">
          Sản phẩm
        </a>
        <a href="#">Bộ sưu tập</a>
        <a href="#">Về Stryde</a>
      </nav>
    </div>

    <div class="header-actions">
      <button type="button" class="icon-btn" aria-label="Tìm kiếm">
        <span class="material-symbols-outlined">search</span>
      </button>
      <c:choose>
        <c:when test="${not empty sessionScope.userId}">
          <details class="user-menu">
            <summary class="icon-btn" aria-label="Menu tài khoản">
              <span class="material-symbols-outlined">person</span>
            </summary>

            <div class="user-dropdown">
              <a href="${pageContext.request.contextPath}/user?action=profile">Tài khoản của tôi</a>
              <form action="${pageContext.request.contextPath}/user" method="post">
                <input type="hidden" name="action" value="logout">
                <button type="submit" class="user-logout">Đăng xuất</button>
              </form>
            </div>
          </details>
        </c:when>
      
        <c:otherwise>
          <a href="login.jsp" class="icon-btn" aria-label="Tài khoản">
            <span class="material-symbols-outlined">person</span>
          </a>
        </c:otherwise>
      </c:choose>

      <a href="${pageContext.request.contextPath}/cart" class="icon-btn cart-btn" aria-label="Giỏ hàng">
        <span class="material-symbols-outlined">shopping_bag</span>
        <span class="cart-count">0</span>
      </a>
    </div>
  </div>
</header>
