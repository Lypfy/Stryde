<%--
  Created by IntelliJ IDEA.
  User: baokh
  Date: 12/16/2026
  Time: 2:46 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <meta charset="UTF-8">
  <title>Đăng ký</title>
  <link rel="stylesheet" href="view/styles/form-register.css">
</head>

<body>
<div class="form-container">
  <h1> Tạo tài khoản </h1>
  <form action="user" method="post">
    <input type="hidden" name="action" value="register">
    <div class="form-register">
      <label>Họ và tên</label>
      <input type="text" name="fullName" placeholder="Nhập họ và tên" required>
      <label>Email</label>
      <input type="email" name="email" placeholder="Nhập Email của bạn" required>
      <label>Mật khẩu</label>
      <input type="password" name="password" placeholder="Nhập mật khẩu của bạn" required>
      <label>Số điện thoại</label>
      <input type="text" name="phone">
    </div>
    <div class="checkbox-group">
      <input type="checkbox" id="agreePolicy" name="agreePolicy" value="false">
      <label for="agreePolicy">Tôi đồng ý với Điều khoản và Chính sách bảo mật</label>
    </div>
    <input type="submit" name="register" value="Tạo tài khoản" class="btn-register">
  </form>
</div>
</body>
</html>
