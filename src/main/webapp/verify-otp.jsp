<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/18/2026
  Time: 12:23 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <meta charset="utf-8">
  <title>Verify OTP</title>
  <link rel="stylesheet" href="styles/verify-otp.css">
</head>
<body>
<h1>Confirm your account</h1>
<form action="user" method="post">
  <input type="hidden" name="action" value="verifyOTP">
  <input type="text" name="otpValue" placeholder="Enter your OTP" required>
  <input type="submit" name="verifyOtp" value="Verify">
</form>
<form action="user" method="post">
  <input type="hidden" name="action" value="resendOTP">
  <input type="submit" value="Resend OTP">
</form>
<p>${message}</p>
</body>
</html>
