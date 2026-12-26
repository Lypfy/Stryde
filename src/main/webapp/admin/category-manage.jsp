<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/category.css">
  <title>Quản lý danh mục</title>
</head>
<body class="category-page">
  <div>
  <admin:adminSidebar activePage="categories" />
  <main>
    <a class="category-back" href="${pageContext.request.contextPath}/admin.jsp">Về trang quản trị</a>
    <h1>Quản lý danh mục</h1>

    <c:if test="${not empty requestScope.message}">
      <p class="category-notice" role="status"><c:out value="${requestScope.message}" /></p>
    </c:if>

    <c:set var="editing" value="${not empty requestScope.category.categoryId}" />
    <section class="category-panel" aria-labelledby="category-form-title">
    <h2 id="category-form-title">${editing ? 'Sửa danh mục' : 'Thêm danh mục'}</h2>
    <form class="category-form" action="${pageContext.request.contextPath}/admin/categories" method="post">
      <input type="hidden" name="action" value="${editing ? 'update' : 'insert'}">
      <c:if test="${editing}">
        <input type="hidden" name="categoryId" value="${requestScope.category.categoryId}">
      </c:if>

      <p>
        <label for="name">Tên danh mục</label>
        <input id="name" name="name" type="text" maxlength="255" required
               value="<c:out value='${requestScope.category.name}' />">
      </p>
      <p>
        <label for="description">Mô tả</label>
        <textarea id="description" name="description" maxlength="255"><c:out value="${requestScope.category.description}" /></textarea>
      </p>
      <div class="category-form-actions">
      <button class="category-save" type="submit">Lưu</button>
      <c:if test="${editing}">
        <a class="category-cancel" href="${pageContext.request.contextPath}/admin/categories?action=list">Hủy sửa</a>
      </c:if>
      </div>
    </form>
    </section>

    <section class="category-panel" aria-labelledby="category-list-title">
    <h2 id="category-list-title">Danh sách danh mục</h2>
    <c:if test="${requestScope.categories != null}">
      <c:choose>
        <c:when test="${empty requestScope.categories}">
          <p class="category-empty">Chưa có danh mục nào.</p>
        </c:when>
        <c:otherwise>
          <div class="category-table-wrap" role="region" aria-labelledby="category-list-title" tabindex="0">
          <table class="category-table" aria-labelledby="category-list-title">
            <thead>
              <tr>
                <th scope="col">Tên danh mục</th>
                <th scope="col">Mô tả</th>
                <th scope="col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="item" items="${requestScope.categories}">
                <tr>
                  <td><c:out value="${item.name}" /></td>
                  <td><c:out value="${item.description}" /></td>
                  <td>
                    <div class="category-row-actions">
                    <a class="category-edit" href="${pageContext.request.contextPath}/admin/categories?action=edit&amp;categoryId=${item.categoryId}">Sửa</a>
                    <form class="category-delete-form" action="${pageContext.request.contextPath}/admin/categories" method="post">
                      <input type="hidden" name="action" value="delete">
                      <input type="hidden" name="categoryId" value="${item.categoryId}">
                      <button type="submit">Xóa</button>
                    </form>
                    </div>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
          </div>
        </c:otherwise>
      </c:choose>
    </c:if>
    </section>
  </main>
</div>
  <footer>STRYDE ADMIN · Quản lý danh mục</footer>
</body>
</html>
