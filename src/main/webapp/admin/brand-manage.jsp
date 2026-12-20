<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý thương hiệu</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
  <header>
    <a class="logo" href="${pageContext.request.contextPath}/admin.jsp">STRYDE <small>ADMIN</small></a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
  </header>

  <div class="layout">
    <aside>
      <nav aria-label="Menu quản trị">
        <a href="${pageContext.request.contextPath}/admin.jsp">Tổng quan</a>
        <a href="${pageContext.request.contextPath}/user?action=getListUsers">Người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/brands" aria-current="page">Thương hiệu</a>
      </nav>
    </aside>

    <main>
      <section aria-labelledby="brandsTitle">
        <div class="heading">
          <div>
            <h1 id="brandsTitle">Quản lý thương hiệu</h1>
            <p>Thêm, cập nhật và tìm kiếm thương hiệu trên hệ thống.</p>
          </div>
        </div>

        <c:if test="${not empty error}">
          <p class="error" role="alert"><c:out value="${error}" /></p>
        </c:if>

        <div class="editor">
          <h2>${editBrand != null ? 'Sửa thương hiệu' : 'Thêm thương hiệu'}</h2>
          <form method="post" action="${pageContext.request.contextPath}/admin/brands" accept-charset="UTF-8">
            <input type="hidden" name="action" value="${editBrand != null ? 'update' : 'insert'}">
            <c:if test="${editBrand != null}">
              <input type="hidden" name="id" value="${editBrand.brandId}">
            </c:if>
            <div class="fields">
              <label>Tên thương hiệu
                <input type="text" name="name" value="<c:out value='${editBrand.name}' />" required>
              </label>
              <label>URL logo
                <input type="text" name="logoUrl" value="<c:out value='${editBrand.logoUrl}' />">
              </label>
            </div>
            <div class="actions">
              <button class="primary" type="submit">${editBrand != null ? 'Cập nhật' : 'Thêm mới'}</button>
              <c:if test="${editBrand != null}">
                <a href="${pageContext.request.contextPath}/admin/brands">Hủy sửa</a>
              </c:if>
            </div>
          </form>
        </div>

        <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/brands">
          <input type="search" name="keyword" placeholder="Tìm theo tên thương hiệu..." aria-label="Tìm thương hiệu" value="<c:out value='${keyword}' />">
          <button type="submit">Tìm kiếm</button>
          <a href="${pageContext.request.contextPath}/admin/brands">Xem tất cả</a>
        </form>

        <div class="table-wrap" tabindex="0" role="region" aria-label="Danh sách thương hiệu">
          <table>
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Tên thương hiệu</th>
                <th scope="col">URL logo</th>
                <th scope="col">Trạng thái</th>
                <th scope="col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="b" items="${brands}">
                <c:url var="editUrl" value="/admin/brands">
                  <c:param name="action" value="edit" />
                  <c:param name="id" value="${b.brandId}" />
                </c:url>
                <tr class="${b.active ? '' : 'brand-inactive'}">
                  <td><c:out value="${b.brandId}" /></td>
                  <td><c:out value="${b.name}" /></td>
                  <td><img src="<c:out value='${b.logoUrl}' />"
                           alt="<c:out value='${b.name}' />"
                           width="80"
                           height="60"></td>
                  <td>
                      ${b.active ? 'Hoạt động' : 'Đã ẩn'}
                  </td>
                  <td>
                    <a href="<c:out value='${editUrl}' />">Sửa</a>
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/brands"
                          class="brand-status-form">
                      <input type="hidden" name="id" value="${b.brandId}">
                      <button type="submit"
                              name="action"
                              value="${b.active ? 'hide' : 'restore'}">
                          ${b.active ? 'Ẩn' : 'Mở lại'}
                      </button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty brands}">
                <tr><td colspan="5">Không có thương hiệu nào.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Quản lý thương hiệu</footer>
</body>
</html>
