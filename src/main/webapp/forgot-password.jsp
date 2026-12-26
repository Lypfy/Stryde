<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/18/2026
  Time: 12:26 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Forgot password</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/login-layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/styles/forgot-password.css?v=2">
</head>
<body class="forgot-password-page">
<c:import url="/header.jsp" charEncoding="UTF-8"/>
<main class="forgot-password-content">
<h1> Forgot Password </h1>
<form action="user" method="post">
  <input type="hidden" name="action" value="forgotPassword">
  <input type="email" name="email" placeholder="Enter your email" required><br>
  <input type="password" name="password" placeholder="Enter your new password" required><br>
  <input type="submit" name="forgotPassword" value="Send OTP">
</form>
<p>${message}</p>
</main>
<c:import url="/footer.jsp" charEncoding="UTF-8"/>
</body>
</html>
