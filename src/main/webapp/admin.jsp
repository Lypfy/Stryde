<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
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
    <aside>
      <nav aria-label="Menu quản trị">
        <a href="${pageContext.request.contextPath}/admin.jsp" aria-current="page">Tổng quan</a>
        <a href="${pageContext.request.contextPath}/user?action=getListUsers">Người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/brands">Thương hiệu</a>
        <a href="${pageContext.request.contextPath}/admin/orders">
          Đơn hàng
        </a>
      </nav>
    </aside>

    <main>
      <section aria-labelledby="adminTitle">
        <h1 id="adminTitle">Trang quản trị</h1>
        <p>Chọn mục cần quản lý bên dưới hoặc trong menu bên trái.</p>

        <div>
          <h2><a href="${pageContext.request.contextPath}/user?action=getListUsers">Quản lý người dùng</a></h2>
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
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Trang quản trị</footer>
</body>
</html>
