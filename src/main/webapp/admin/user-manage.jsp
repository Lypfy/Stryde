<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý người dùng</title>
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
        <a href="${pageContext.request.contextPath}/admin.jsp">Tổng quan</a>
        <a href="${pageContext.request.contextPath}/admin/user-manage.jsp" aria-current="page">Người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/brands">Thương hiệu</a>
      </nav>
    </aside>

    <main>
      <section id="users" aria-labelledby="usersTitle">
        <div>
          <h1 id="usersTitle">Quản lý người dùng</h1>
          <p>Danh sách tài khoản khách hàng và quản trị viên.</p>
        </div>

        <dl id="userSummary" aria-label="Thống kê người dùng">
          <div><dt>Tổng số người dùng</dt><dd id="totalUsers">—</dd></div>
          <div><dt>Đang hoạt động</dt><dd id="activeUsers">—</dd></div>
          <div><dt>Đã khóa</dt><dd id="lockedUsers">—</dd></div>
          <div><dt>Quản trị viên</dt><dd id="adminUsers">—</dd></div>
        </dl>

        <details>
          <summary>Thêm người dùng</summary>
          <form id="userForm">
            <div>
              <label>Họ và tên<input name="name" required maxlength="100"></label>
              <label>Email<input name="email" type="email" required maxlength="150"></label>
              <label>Vai trò<select name="role"><option>Khách hàng</option><option>Admin</option></select></label>
              <label>Trạng thái<select name="status"><option>Hoạt động</option><option>Đã khóa</option></select></label>
            </div>
            <div>
              <button type="submit" disabled title="Chưa kết nối xử lý lưu dữ liệu">Lưu người dùng</button>
              <button type="reset">Nhập lại</button>
            </div>
          </form>
        </details>

        <div>
          <input type="search" id="userSearch" disabled title="Chưa kết nối tìm kiếm và lọc" placeholder="Tìm tên hoặc email..." aria-label="Tìm người dùng">
          <select id="roleFilter" disabled title="Chưa kết nối tìm kiếm và lọc" aria-label="Lọc vai trò"><option value="">Tất cả vai trò</option><option>Khách hàng</option><option>Admin</option></select>
          <select id="userStatus" disabled title="Chưa kết nối tìm kiếm và lọc" aria-label="Lọc trạng thái người dùng"><option value="">Tất cả trạng thái</option><option>Hoạt động</option><option>Đã khóa</option></select>
        </div>
        <div tabindex="0" role="region" aria-label="Danh sách người dùng">
          <table>
            <thead><tr><th scope="col">ID</th><th scope="col">Họ và tên</th><th scope="col">Email</th><th scope="col">Vai trò</th><th scope="col">Trạng thái</th><th scope="col">Ngày tạo</th><th scope="col">Thao tác</th></tr></thead>
            <tbody id="userRows">
              <tr><td colspan="7">Chưa kết nối dữ liệu người dùng.</td></tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Giao diện HTML tĩnh. Các thao tác dữ liệu chưa kết nối backend.</footer>

</body>
</html>
