<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not requestScope.sizeLoaded}">
  <c:redirect url="/admin/sizes" />
</c:if>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý kích cỡ</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
  <header>
    <a href="${pageContext.request.contextPath}/admin.jsp">STRYDE <small>ADMIN</small></a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
  </header>

  <div>
    <admin:adminSidebar activePage="sizes" />

    <main>
      <section>
        <h1>Quản lý kích cỡ</h1>
        <p>Thêm, cập nhật, ngừng sử dụng và xóa kích cỡ giày.</p>

        <c:if test="${not empty requestScope.message}">
          <p role="status"><c:out value="${requestScope.message}" /></p>
        </c:if>

        <div>
          <h2>${empty requestScope.formSize.sizeId ? 'Thêm kích cỡ' : 'Sửa kích cỡ'}</h2>
          <form action="${pageContext.request.contextPath}/admin/sizes" method="post" accept-charset="UTF-8">
            <input type="hidden" name="action" value="${empty requestScope.formSize.sizeId ? 'insert' : 'update'}">
            <input type="hidden" name="sizeId" value="<c:out value='${requestScope.formSize.sizeId}' />">
            <input type="hidden" name="token" value="<c:out value='${sessionScope.sizeToken}' />">

            <label>
              Kích cỡ giày (EU, từ 15 đến 60)
              <input name="sizeValue" type="number" min="15" max="60" step="1" required
                     value="<c:out value='${requestScope.formSize.sizeValue > 0 ? requestScope.formSize.sizeValue : ""}' />">
            </label>

            <button type="submit">${empty requestScope.formSize.sizeId ? 'Thêm kích cỡ' : 'Lưu thay đổi'}</button>
            <a href="${pageContext.request.contextPath}/admin/sizes">Hủy</a>
          </form>
        </div>

        <h2>Danh sách kích cỡ</h2>
        <div role="region" aria-label="Danh sách kích cỡ" tabindex="0">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Kích cỡ</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="size" items="${requestScope.sizes}">
                <tr>
                  <td><c:out value="${size.sizeId}" /></td>
                  <td><c:out value="${size.sizeValue}" /></td>
                  <td>${size.active ? 'Đang sử dụng' : 'Ngừng sử dụng'}</td>
                  <td>
                    <a href="${pageContext.request.contextPath}/admin/sizes?action=edit&amp;sizeId=${size.sizeId}">Sửa</a>
                    <form class="size-actions" action="${pageContext.request.contextPath}/admin/sizes" method="post">
                      <input type="hidden" name="sizeId" value="${size.sizeId}">
                      <input type="hidden" name="token" value="<c:out value='${sessionScope.sizeToken}' />">
                      <c:choose>
                        <c:when test="${size.active}">
                          <button type="submit" name="action" value="deactivate">Ngừng sử dụng</button>
                        </c:when>
                        <c:otherwise>
                          <button type="submit" name="action" value="activate">Kích hoạt lại</button>
                        </c:otherwise>
                      </c:choose>
                      <button type="submit" name="action" value="delete"
                              onclick="return confirm('Bạn có chắc muốn xóa kích cỡ này không?');">Xóa</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty requestScope.sizes and not requestScope.sizeLoadFailed}">
                <tr><td colspan="4">Chưa có kích cỡ nào.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Quản lý kích cỡ</footer>
</body>
</html>
