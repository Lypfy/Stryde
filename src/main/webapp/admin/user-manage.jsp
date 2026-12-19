<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${requestScope.users == null and empty requestScope.error}">
  <c:redirect url="/user">
    <c:param name="action" value="getListUsers" />
  </c:redirect>
</c:if>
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
        <a href="${pageContext.request.contextPath}/user?action=getListUsers" aria-current="page">Người dùng</a>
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
          <div><dt>Tổng số người dùng</dt><dd id="totalUsers"><c:out value="${empty requestScope.error ? requestScope.totalUsers : '—'}" /></dd></div>
          <div><dt>Đang hoạt động</dt><dd id="activeUsers"><c:out value="${empty requestScope.error ? requestScope.activeUsers : '—'}" /></dd></div>
          <div><dt>Đã khóa</dt><dd id="lockedUsers"><c:out value="${empty requestScope.error ? requestScope.lockedUsers : '—'}" /></dd></div>
          <div><dt>Quản trị viên</dt><dd id="adminUsers"><c:out value="${empty requestScope.error ? requestScope.adminUsers : '—'}" /></dd></div>
        </dl>

        <c:if test="${not empty requestScope.error}">
          <p role="alert"><c:out value="${requestScope.error}" /></p>
        </c:if>

        <c:if test="${not empty requestScope.accountMessage}">
          <div class="account-notice" role="status" aria-live="polite">
            <strong>Kết quả thao tác</strong>
            <p><c:out value="${requestScope.accountMessage}" /></p>
          </div>
        </c:if>

        <details>
          <summary>Thêm người dùng</summary>
          <form id="userForm">
            <div>
              <label>Họ và tên<input name="fullName" required maxlength="100"></label>
              <label>Email<input name="email" type="email" required maxlength="150"></label>
              <label>Vai trò<select name="role"><option value="USER">Khách hàng</option><option value="ADMIN">Admin</option></select></label>
              <label>Trạng thái<select name="active"><option value="true">Hoạt động</option><option value="false">Đã khóa</option></select></label>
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
            <thead><tr><th scope="col">ID</th><th scope="col">Họ và tên</th><th scope="col">Email</th><th scope="col">Số điện thoại</th><th scope="col">Vai trò</th><th scope="col">Trạng thái</th><th scope="col">Thao tác</th></tr></thead>
            <tbody id="userRows">
              <c:choose>
                <c:when test="${not empty requestScope.error}">
                  <tr><td colspan="7">Không thể tải dữ liệu người dùng.</td></tr>
                </c:when>
                <c:otherwise>
                  <c:forEach var="account" items="${requestScope.users}">
                    <tr>
                      <td><c:out value="${account.userId}" /></td>
                      <td><c:out value="${account.fullName}" /></td>
                      <td><c:out value="${account.email}" /></td>
                      <td><c:out value="${account.phone}" /></td>
                      <td><c:out value="${account.role == 'ADMIN' ? 'Admin' : 'Khách hàng'}" /></td>
                      <td>
                        <span class="account-status ${account.active ? 'account-status--active' : 'account-status--locked'}">
                          <c:out value="${account.active ? 'Hoạt động' : 'Đã khóa'}" />
                        </span>
                      </td>
                      <td class="account-actions">
                        <button type="button" disabled title="Chưa kết nối chức năng sửa">Sửa</button>
                        <c:choose>
                          <c:when test="${account.userId == sessionScope.userId}">
                          </c:when>
                          <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/user" class="account-status-form">
                              <input type="hidden" name="action" value="${account.active ? 'lockAccount' : 'unlockAccount'}">
                              <input type="hidden" name="targetUserId" value="<c:out value='${account.userId}' />">
                              <button type="submit" class="account-action ${account.active ? 'account-action--lock' : 'account-action--unlock'}">
                                <c:out value="${account.active ? 'Khóa' : 'Mở khóa'}" />
                              </button>
                            </form>
                          </c:otherwise>
                        </c:choose>
                        <button type="button" disabled title="Chưa kết nối chức năng xóa">Xóa</button>
                      </td>
                    </tr>
                  </c:forEach>
                  <c:if test="${empty requestScope.users}">
                    <tr><td colspan="7">Chưa có tài khoản nào.</td></tr>
                  </c:if>
                </c:otherwise>
              </c:choose>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Quản lý người dùng</footer>

</body>
</html>
