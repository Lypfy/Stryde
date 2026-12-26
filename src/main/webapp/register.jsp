<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/16/2026
  Time: 2:46 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Đăng ký</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/login-layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/form-register.css?v=2">
</head>

<body class="register-page">
<c:import url="/header.jsp" charEncoding="UTF-8"/>
<main class="register-content">
<div class="form-container">
  <h1> Tạo tài khoản </h1>
  <p class="register-description">Đăng ký để bắt đầu hành trình cùng Stryde.</p>
  <c:if test="${not empty message}">
    <p class="register-message" role="status"><c:out value="${message}"/></p>
  </c:if>
  <form action="user" method="post">
    <input type="hidden" name="action" value="register">
    <div class="form-register">
      <label for="register-name">Họ và tên</label>
      <input id="register-name" type="text" name="fullName" autocomplete="name" placeholder="Nhập họ và tên" required>
      <c:if test="${not empty errors.fullName}">
        <small>
          <c:out value="${errors.fullName}"/>
        </small>
      </c:if>
      <label for="register-email">Email</label>
      <input id="register-email" type="email" name="email" autocomplete="email" placeholder="Nhập email của bạn" required>
      <c:if test="${not empty errors.email}">
        <small>
          <c:out value="${errors.email}"/>
        </small>
      </c:if>

      <label for="register-password">Mật khẩu</label>
      <input id="register-password" type="password" name="password" autocomplete="new-password" placeholder="Nhập mật khẩu của bạn" required>
      <c:if test="${not empty errors.password}">
        <small>
          <c:out value="${errors.password}"/>
        </small>
      </c:if>

      <label for="register-phone">Số điện thoại</label>
      <input id="register-phone" type="tel" name="phone" autocomplete="tel" placeholder="Nhập số điện thoại">
      <c:if test="${not empty errors.phone}">
        <small>
         <c:out value="${errors.phone}"/>
        </small>
      </c:if>
    </div>
    <div class="checkbox-group">
      <input type="checkbox" id="agreePolicy" name="agreePolicy" value="false" required>
      <label for="agreePolicy">Tôi đồng ý với Điều khoản và Chính sách bảo mật</label>
    </div>
    <input type="submit" name="register" value="Tạo tài khoản" class="btn-register">
  </form>
  <p class="register-login">Bạn đã có tài khoản? <a href="${pageContext.request.contextPath}/login.jsp">Đăng nhập</a></p>
</div>
</main>
<c:import url="/footer.jsp" charEncoding="UTF-8"/>
</body>
</html>
