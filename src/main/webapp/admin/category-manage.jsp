<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not requestScope.categoryLoaded}">
  <c:redirect url="/admin/categories" />
</c:if>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý danh mục</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
  <header>
    <a href="${pageContext.request.contextPath}/admin.jsp">STRYDE <small>ADMIN</small></a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
  </header>

  <div>
    <admin:adminSidebar activePage="categories" />

    <main>
      <section>
        <h1>Quản lý danh mục</h1>
        <p>Thêm, cập nhật và quản lý danh mục sản phẩm.</p>

        <c:if test="${not empty requestScope.message}">
          <p role="status"><c:out value="${requestScope.message}" /></p>
        </c:if>

        <div>
          <h2>${empty requestScope.formCategory.caterogryId ? 'Thêm danh mục' : 'Sửa danh mục'}</h2>
          <form action="${pageContext.request.contextPath}/admin/categories" method="post">
            <input type="hidden" name="action" value="${empty requestScope.formCategory.caterogryId ? 'insert' : 'update'}">
            <input type="hidden" name="categoryId" value="<c:out value='${requestScope.formCategory.caterogryId}' />">
            <input type="hidden" name="token" value="<c:out value='${sessionScope.categoryToken}' />">
            <label>
              Tên danh mục
              <input name="name" type="text" maxlength="255" required value="<c:out value='${requestScope.formCategory.name}' />">
            </label>
            <label>
              Mô tả
              <input name="description" type="text" maxlength="255" value="<c:out value='${requestScope.formCategory.description}' />">
            </label>
            <input type="submit" value="${empty requestScope.formCategory.caterogryId ? 'Thêm danh mục' : 'Lưu thay đổi'}">
            <a href="${pageContext.request.contextPath}/admin/categories">Hủy</a>
          </form>
        </div>

        <h2>Danh sách danh mục</h2>
        <div role="region" aria-label="Danh sách danh mục" tabindex="0">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Tên danh mục</th>
                <th>Mô tả</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="category" items="${requestScope.categories}">
                <tr>
                  <td><c:out value="${category.caterogryId}" /></td>
                  <td><c:out value="${category.name}" /></td>
                  <td><c:out value="${category.description}" /></td>
                  <td>${category.active ? 'Đang sử dụng' : 'Ngừng sử dụng'}</td>
                  <td>
                    <a href="${pageContext.request.contextPath}/admin/categories?action=edit&amp;categoryId=${category.caterogryId}">Sửa</a>
                    <form class="category-actions" action="${pageContext.request.contextPath}/admin/categories" method="post">
                      <input type="hidden" name="categoryId" value="${category.caterogryId}">
                      <input type="hidden" name="token" value="<c:out value='${sessionScope.categoryToken}' />">
                      <c:choose>
                        <c:when test="${category.active}">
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
              <c:if test="${empty requestScope.categories and not requestScope.categoryLoadFailed}">
                <tr><td colspan="5">Chưa có danh mục nào.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Quản lý danh mục</footer>
</body>
</html>
