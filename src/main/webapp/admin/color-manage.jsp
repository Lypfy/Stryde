<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not requestScope.colorLoaded}">
  <c:redirect url="/admin/colors" />
</c:if>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý màu sắc</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
  <header>
    <a href="${pageContext.request.contextPath}/admin.jsp">STRYDE <small>ADMIN</small></a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
  </header>

  <div>
    <admin:adminSidebar activePage="colors" />

    <main>
      <section>
        <h1>Quản lý màu sắc</h1>
        <p>Thêm, cập nhật, ngừng sử dụng và xóa màu sắc sản phẩm.</p>

        <c:if test="${not empty requestScope.message}">
          <p role="status"><c:out value="${requestScope.message}" /></p>
        </c:if>

        <div>
          <h2>${empty requestScope.formColor.colorId ? 'Thêm màu sắc' : 'Sửa màu sắc'}</h2>
          <form action="${pageContext.request.contextPath}/admin/colors" method="post" accept-charset="UTF-8">
            <input type="hidden" name="action" value="${empty requestScope.formColor.colorId ? 'insert' : 'update'}">
            <input type="hidden" name="colorId" value="<c:out value='${requestScope.formColor.colorId}' />">
            <input type="hidden" name="token" value="<c:out value='${sessionScope.colorToken}' />">

            <label>
              Tên màu
              <input name="name" type="text" maxlength="255" required
                     value="<c:out value='${requestScope.formColor.name}' />">
            </label>

            <label>
              Mã màu (#RRGGBB)
              <div class="color-hex-field">
                <input id="colorPicker" type="color" aria-label="Chọn màu trực quan"
                       value="<c:out value='${empty requestScope.formColor.hexCode ? "#000000" : requestScope.formColor.hexCode}' />">
                <input id="hexCodeInput" name="hexCode" type="text" maxlength="7"
                       pattern="^#[0-9A-Fa-f]{6}$" placeholder="#000000" required
                       value="<c:out value='${empty requestScope.formColor.hexCode ? "#000000" : requestScope.formColor.hexCode}' />">
              </div>
            </label>

            <button type="submit">${empty requestScope.formColor.colorId ? 'Thêm màu' : 'Lưu thay đổi'}</button>
            <a href="${pageContext.request.contextPath}/admin/colors">Hủy</a>
          </form>
        </div>

        <h2>Danh sách màu sắc</h2>
        <div role="region" aria-label="Danh sách màu sắc" tabindex="0">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Màu</th>
                <th>Tên màu</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="color" items="${requestScope.colors}">
                <tr>
                  <td><c:out value="${color.colorId}" /></td>
                  <td>
                    <span class="color-swatch" style="background-color: <c:out value='${color.hexCode}' />;"></span>
                    <code><c:out value="${color.hexCode}" /></code>
                  </td>
                  <td><c:out value="${color.name}" /></td>
                  <td>${color.active ? 'Đang sử dụng' : 'Ngừng sử dụng'}</td>
                  <td>
                    <a href="${pageContext.request.contextPath}/admin/colors?action=edit&amp;colorId=${color.colorId}">Sửa</a>
                    <form class="color-actions" action="${pageContext.request.contextPath}/admin/colors" method="post">
                      <input type="hidden" name="colorId" value="${color.colorId}">
                      <input type="hidden" name="token" value="<c:out value='${sessionScope.colorToken}' />">
                      <c:choose>
                        <c:when test="${color.active}">
                          <button type="submit" name="action" value="deactivate">Ngừng sử dụng</button>
                        </c:when>
                        <c:otherwise>
                          <button type="submit" name="action" value="activate">Kích hoạt lại</button>
                        </c:otherwise>
                      </c:choose>
                      <button type="submit" name="action" value="delete">Xóa</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty requestScope.colors and not requestScope.colorLoadFailed}">
                <tr><td colspan="5">Chưa có màu sắc nào.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Quản lý màu sắc</footer>

  <script>
    const colorPicker = document.getElementById('colorPicker');
    const hexCodeInput = document.getElementById('hexCodeInput');
    const hexPattern = /^#[0-9A-Fa-f]{6}$/;

    colorPicker.addEventListener('input', () => {
      hexCodeInput.value = colorPicker.value.toUpperCase();
    });
    hexCodeInput.addEventListener('input', () => {
      const value = hexCodeInput.value.trim();
      if (hexPattern.test(value)) {
        colorPicker.value = value;
      }
    });
  </script>
</body>
</html>