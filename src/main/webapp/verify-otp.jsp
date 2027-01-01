<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/18/2026
  Time: 12:23 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Verify OTP</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/login-layout.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
  <link rel="stylesheet"
        href="${pageContext.request.contextPath}/styles/verify-otp.css?v=2">
</head>
<body class="verify-otp-page">
<c:import url="/header.jsp" charEncoding="UTF-8"/>
<main class="verify-otp-content">
  <h1>Confirm your account</h1>
  <form action="user" method="post" class="verify-otp-form">
    <input type="hidden" name="action" value="verifyOTP">
    <div class="form-field">
      <label for="otpValue">OTP</label>
      <input type="text" id="otpValue" name="otpValue" placeholder="Enter your OTP" required>
    </div>
    <input type="submit" name="verifyOtp" value="Verify" class="btn-primary">
  </form>
  <form action="user" method="post" class="resend-otp-form">
    <input type="hidden" name="action" value="resendOTP">
    <input type="submit" value="Resend OTP" class="btn-secondary">
  </form>
  <p class="verify-otp-message">${message}</p>
</main>
<c:import url="/footer.jsp" charEncoding="UTF-8"/>
</body>
</html>
