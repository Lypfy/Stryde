<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/17/2026
  Time: 11:12 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty requestScope.message and not empty sessionScope.message}">
  <c:set var="message" value="${sessionScope.message}" scope="request" />
  <c:remove var="message" scope="session" />
</c:if>
<html>
<head>
  <meta charset="utf-8">
  <title>Login</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/login-layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/form-login.css?v=2">
</head>
<body>
<c:import url="/header.jsp" charEncoding="UTF-8"/>
<div class="form-container">
  <h1> Đăng nhập </h1>
  <p><i><c:out value="${message}" /></i></p>
  <form action="user" method="post">
    <input type="hidden" name="action" value="login">
    <label><b>Email</b></label>
    <input type="email" name="email" placeholder="Nhập Email của bạn"
           value="<c:out value='${cookie.rememberEmail.value}'/>" required>
    <label><b>Mật khẩu</b></label>
    <input type="password" name="password" placeholder="Nhập mật khẩu của bạn" required>
    <div class="form-options">
      <div class="checkbox-group">
        <input type="checkbox" id="rememberMe" name="rememberMe" value="true"
               <c:if test="${not empty cookie.rememberEmail.value}">checked</c:if>>
        <label for="rememberMe">Ghi nhớ đăng nhập</label>
      </div>
      <a href="forgot-password.jsp"><b>Quên mật khẩu?</b></a>
    </div>

    <input type="submit" name="login" value="Đăng nhập" class="btn-login">
  </form>
  <div class="register-prompt">
    <span>Bạn chưa có tài khoản?</span>
    <a href="register.jsp">Register now</a>
  </div>
</div>
<c:import url="/footer.jsp" charEncoding="UTF-8"/>
</body>
</html>
