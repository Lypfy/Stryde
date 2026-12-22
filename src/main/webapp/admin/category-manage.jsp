<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Quản lý danh mục</title>
</head>
<body>
  <main>
    <a href="${pageContext.request.contextPath}/admin.jsp">Về trang quản trị</a>
    <h1>Quản lý danh mục</h1>

    <c:if test="${not empty requestScope.message}">
      <p><c:out value="${requestScope.message}" /></p>
    </c:if>

    <c:set var="editing" value="${not empty requestScope.category.caterogryId}" />
    <h2>${editing ? 'Sửa danh mục' : 'Thêm danh mục'}</h2>
    <form action="${pageContext.request.contextPath}/admin/categories" method="post">
      <input type="hidden" name="action" value="${editing ? 'update' : 'insert'}">
      <c:if test="${editing}">
        <input type="hidden" name="categoryId" value="${requestScope.category.caterogryId}">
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
      <button type="submit">Lưu</button>
      <c:if test="${editing}">
        <a href="${pageContext.request.contextPath}/admin/categories?action=list">Hủy sửa</a>
      </c:if>
    </form>

    <h2>Danh sách danh mục</h2>
    <c:if test="${requestScope.categories != null}">
      <c:choose>
        <c:when test="${empty requestScope.categories}">
          <p>No categories found.</p>
        </c:when>
        <c:otherwise>
          <table>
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
                    <a href="${pageContext.request.contextPath}/admin/categories?action=edit&amp;categoryId=${item.caterogryId}">Sửa</a>
                    <form action="${pageContext.request.contextPath}/admin/categories" method="post">
                      <input type="hidden" name="action" value="delete">
                      <input type="hidden" name="categoryId" value="${item.caterogryId}">
                      <button type="submit">Xóa</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </c:otherwise>
      </c:choose>
    </c:if>
  </main>
</body>
</html>
