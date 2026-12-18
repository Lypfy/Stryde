<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý thương hiệu</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 24px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }
        .error { color: red; margin: 10px 0; }
        .box { border: 1px solid #ddd; padding: 12px; margin-bottom: 16px; }
    </style>
</head>
<body>
<h2>Quản lý thương hiệu (Test)</h2>

<c:if test="${not empty error}">
    <p class="error"><c:out value="${error}" /></p>
</c:if>

<!-- Form Thêm / Sửa -->
<div class="box">
    <h3>${editBrand != null ? 'Sửa thương hiệu' : 'Thêm thương hiệu mới'}</h3>
    <form method="post" action="${pageContext.request.contextPath}/admin/brands">
        <input type="hidden" name="action" value="${editBrand != null ? 'update' : 'insert'}" />
        <c:if test="${editBrand != null}">
            <input type="hidden" name="id" value="${editBrand.brandId}" />
        </c:if>

        <div>
            <label>Tên thương hiệu:</label><br />
            <input type="text" name="name" value="<c:out value='${editBrand.name}' />" required />
        </div>
        <br />
        <div>
            <label>Logo URL:</label><br />
            <input type="text" name="logoUrl" value="<c:out value='${editBrand.logoUrl}' />" />
        </div>
        <br />
        <button type="submit">${editBrand != null ? 'Cập nhật' : 'Thêm mới'}</button>
        <c:if test="${editBrand != null}">
            <a href="${pageContext.request.contextPath}/admin/brands">Hủy sửa</a>
        </c:if>
    </form>
</div>

<!-- Form Tìm kiếm -->
<form method="get" action="${pageContext.request.contextPath}/admin/brands">
    <input type="text" name="keyword" placeholder="Tìm theo tên..." value="<c:out value='${keyword}' />" />
    <button type="submit">Tìm kiếm</button>
    <a href="${pageContext.request.contextPath}/admin/brands">Xem tất cả</a>
</form>

<!-- Bảng danh sách -->
<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Tên thương hiệu</th>
        <th>Logo URL</th>
        <th>Thao tác</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="b" items="${brands}">
        <tr>
            <td>${b.brandId}</td>
            <td><c:out value="${b.name}" /></td>
            <td><c:out value="${b.logoUrl}" /></td>
            <td>
                <a href="${pageContext.request.contextPath}/admin/brands?action=edit&id=${b.brandId}">Sửa</a>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty brands}">
        <tr>
            <td colspan="4">Không có thương hiệu nào.</td>
        </tr>
    </c:if>
    </tbody>
</table>
</body>
</html>