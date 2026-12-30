<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>

<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Trang quản trị</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
  <header>
    <a href="${pageContext.request.contextPath}/admin.jsp">STRYDE <small>ADMIN</small></a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
  </header>

  <div>
    <admin:adminSidebar activePage="overview" />

    <main>
      <section aria-labelledby="adminTitle">
        <h1 id="adminTitle">Trang quản trị</h1>
        <p>Chọn mục cần quản lý bên dưới hoặc trong menu bên trái.</p>

        <div>
          <h2><a href="${pageContext.request.contextPath}/admin/user?action=getListUsers">Quản lý người dùng</a></h2>
          <p>Tài khoản khách hàng, quản trị viên và trạng thái hoạt động.</p>
        </div>

        <div>
          <h2><a href="${pageContext.request.contextPath}/admin/brands">Quản lý thương hiệu</a></h2>
          <p>Xem danh sách, thêm, sửa và tìm kiếm thương hiệu.</p>
        </div>

        <div>
          <h2>
            <a href="${pageContext.request.contextPath}/admin/orders">
              Quản lý đơn hàng
            </a>
          </h2>
          <p>Xem danh sách, chi tiết và cập nhật trạng thái đơn hàng.</p>
        </div>

        <div>
          <h2><a href="${pageContext.request.contextPath}/admin/colors">Quản lý màu sắc</a></h2>
          <p>Xem, thêm, sửa, ngừng sử dụng và xóa màu sắc sản phẩm</p>
        </div>

        <div>
          <h2><a href="${pageContext.request.contextPath}/admin/sizes">Quản lý kích cỡ</a></h2>
          <p>Xem, thêm, sửa, ngừng sử dụng và xóa kích cỡ giày.</p>
        </div>

        <div>
          <h2><a href="${pageContext.request.contextPath}/admin/coupons">Quản lý mã giảm giá</a></h2>
          <p>Danh sách mã, loại giảm giá, giá trị và số lượng.</p>
        </div>

        <div>
          <h2><a href="${pageContext.request.contextPath}/admin/products?action=list">Quản lý sản phẩm</a></h2>
          <p>Tìm kiếm, lọc, thêm, sửa, ẩn/hiện và xóa sản phẩm.</p>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Trang quản trị</footer>
</body>
</html>
