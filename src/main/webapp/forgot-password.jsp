<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/18/2026
  Time: 12:26 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <meta charset="UTF-8">
  <title>Forgot password</title>
  <link rel="stylesheet"
        href="styles/forgot-password.css">
</head>
<body>
<h1> Forgot Password </h1>
<form action="user" method="post">
  <input type="hidden" name="action" value="forgotPassword">
  <input type="email" name="email" placeholder="Enter your email" required><br>
  <input type="password" name="password" placeholder="Enter your new password" required><br>
  <input type="submit" name="forgotPassword" value="Send OTP">
</form>
<p>${message}</p>
</body>
</html>
