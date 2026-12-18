<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/16/2026
  Time: 2:46 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Đăng ký</title>
  <link rel="stylesheet" href="styles/form-register.css">
</head>

<body>
<div class="form-container">
  <h1> Tạo tài khoản </h1>
  <c:if test="${not empty message}">
    <p><c:out value="${message}"/></p>
  </c:if>
  <form action="user" method="post">
    <input type="hidden" name="action" value="register">
    <div class="form-register">
      <label>Họ và tên</label>
      <input type="text" name="fullName" placeholder="Nhập họ và tên" required>
      <c:if test="${not empty errors.fullName}">
        <small>
          <c:out value="${errors.fullName}"/>
        </small>
      </c:if>
      <label>Email</label>
      <input type="email" name="email" placeholder="Nhập Email của bạn" required>
      <c:if test="${not empty errors.email}">
        <small>
          <c:out value="${errors.email}"/>
        </small>
      </c:if>

      <label>Mật khẩu</label>
      <input type="password" name="password" placeholder="Nhập mật khẩu của bạn" required>
      <c:if test="${not empty errors.password}">
        <small>
          <c:out value="${errors.password}"/>
        </small>
      </c:if>

      <label>Số điện thoại</label>
      <input type="tel" name="phone">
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
</div>
</body>
</html>
