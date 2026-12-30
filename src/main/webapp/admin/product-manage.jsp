<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${not requestScope.productLoaded}">
  <c:redirect url="/admin/products?action=list" />
</c:if>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý sản phẩm</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
  <header>
    <a href="${pageContext.request.contextPath}/admin.jsp">STRYDE <small>ADMIN</small></a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
  </header>

  <div>
    <admin:adminSidebar activePage="products" />

    <main>
      <section>
        <h1>Quản lý sản phẩm</h1>
        <p>Tìm kiếm, lọc, thêm, sửa, ẩn/hiện và xóa sản phẩm.</p>

        <c:if test="${not empty requestScope.message}">
          <p role="status"><c:out value="${requestScope.message}" /></p>
        </c:if>

        <c:set var="editing" value="${not empty requestScope.formProduct.productId}" />
        <div>
          <h2>${editing ? 'Sửa sản phẩm' : 'Thêm sản phẩm'}</h2>
          <form action="${pageContext.request.contextPath}/admin/products" method="post" accept-charset="UTF-8">
            <input type="hidden" name="action" value="${editing ? 'update' : 'insert'}">
            <c:if test="${editing}">
              <input type="hidden" name="productId" value="${requestScope.formProduct.productId}">
            </c:if>

            <label>
              Tên sản phẩm
              <input name="name" type="text" maxlength="255" required
                     value="<c:out value='${requestScope.formProduct.name}' />">
            </label>

            <label>
              Giá cơ bản (VNĐ)
              <input name="basePrice" type="number" min="0" max="9999999999.99" step="0.01" required
                     value="<c:out value='${requestScope.formProduct.basePrice}' />">
            </label>

            <label>
              Thương hiệu
              <select name="brandId" required>
                <option value="">-- Chọn thương hiệu --</option>
                <c:forEach var="brand" items="${requestScope.brands}">
                  <c:if test="${brand.active or requestScope.formBrandId eq brand.brandId}">
                    <option value="${brand.brandId}"
                            <c:if test="${requestScope.formBrandId eq brand.brandId}">selected</c:if>>
                      <c:out value="${brand.name}" /><c:if test="${not brand.active}"> (Đã ẩn)</c:if>
                    </option>
                  </c:if>
                </c:forEach>
              </select>
            </label>

            <label>
              Mô tả
              <textarea name="description" rows="4"><c:out value="${requestScope.formProduct.description}" /></textarea>
            </label>

            <fieldset class="category-checklist">
              <legend>Danh mục</legend>
              <c:forEach var="cat" items="${requestScope.categories}">
                <c:set var="checked" value="${not empty requestScope.formCategoryIds and requestScope.formCategoryIds.contains(cat.categoryId)}" />
                <c:if test="${cat.active or checked}">
                  <label class="category-check-item">
                    <input type="checkbox" name="categoryIds" value="${cat.categoryId}"
                           <c:if test="${checked}">checked</c:if>>
                    <span><c:out value="${cat.name}" /><c:if test="${not cat.active}"> (Ngừng dùng)</c:if></span>
                  </label>
                </c:if>
              </c:forEach>
              <c:if test="${empty requestScope.categories}">
                <p>Chưa có danh mục nào.</p>
              </c:if>
            </fieldset>

            <button type="submit">${editing ? 'Lưu thay đổi' : 'Thêm sản phẩm'}</button>
            <c:if test="${editing}">
              <a href="${pageContext.request.contextPath}/admin/products?action=list">Hủy sửa</a>
            </c:if>
          </form>
        </div>

        <h2>Danh sách sản phẩm (${requestScope.totalItems})</h2>
        <form class="product-filter-form" action="${pageContext.request.contextPath}/admin/products" method="get">
          <input type="hidden" name="action" value="list">
          <input type="search" name="keyword" placeholder="Tìm theo tên sản phẩm..."
                 aria-label="Tìm theo tên sản phẩm" value="<c:out value='${requestScope.keyword}' />">
          <select name="brandId" aria-label="Lọc theo thương hiệu">
            <option value="">Tất cả thương hiệu</option>
            <c:forEach var="brand" items="${requestScope.brands}">
              <option value="${brand.brandId}"
                      <c:if test="${requestScope.selectedBrandId eq brand.brandId}">selected</c:if>>
                <c:out value="${brand.name}" />
              </option>
            </c:forEach>
          </select>
          <select name="categoryId" aria-label="Lọc theo danh mục">
            <option value="">Tất cả danh mục</option>
            <c:forEach var="cat" items="${requestScope.categories}">
              <option value="${cat.categoryId}"
                      <c:if test="${requestScope.selectedCategoryId eq cat.categoryId}">selected</c:if>>
                <c:out value="${cat.name}" />
              </option>
            </c:forEach>
          </select>
          <select name="active" aria-label="Lọc theo trạng thái">
            <option value="all" <c:if test="${requestScope.selectedActive eq 'all'}">selected</c:if>>Tất cả trạng thái</option>
            <option value="true" <c:if test="${requestScope.selectedActive eq 'true'}">selected</c:if>>Đang hiện</option>
            <option value="false" <c:if test="${requestScope.selectedActive eq 'false'}">selected</c:if>>Đang ẩn</option>
          </select>
          <button type="submit">Lọc</button>
          <a href="${pageContext.request.contextPath}/admin/products?action=list">Đặt lại</a>
        </form>

        <div role="region" aria-label="Danh sách sản phẩm" tabindex="0">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Tên sản phẩm</th>
                <th>Thương hiệu</th>
                <th>Danh mục</th>
                <th>Giá cơ bản</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="p" items="${requestScope.products}">
                <tr>
                  <td><c:out value="${p.productId}" /></td>
                  <td><c:out value="${p.name}" /></td>
                  <td><c:out value="${p.brand != null ? p.brand.name : '—'}" /></td>
                  <td>
                    <c:choose>
                      <c:when test="${empty p.categories}">—</c:when>
                      <c:otherwise>
                        <c:forEach var="cat" items="${p.categories}" varStatus="st">
                          <c:out value="${cat.name}" /><c:if test="${not st.last}">, </c:if>
                        </c:forEach>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td><fmt:formatNumber value="${p.basePrice}" pattern="#,##0" />đ</td>
                  <td>${p.active ? 'Đang hiện' : 'Đang ẩn'}</td>
                  <td>
                    <a href="${pageContext.request.contextPath}/admin/products?action=edit&amp;productId=${p.productId}">Sửa</a>
                    <a class="product-variants-link" href="${pageContext.request.contextPath}/admin/variants?productId=${p.productId}">Biến thể</a>
                    <form class="product-actions" action="${pageContext.request.contextPath}/admin/products" method="post">
                      <input type="hidden" name="productId" value="${p.productId}">
                      <c:choose>
                        <c:when test="${p.active}">
                          <button type="submit" name="action" value="deactivate">Ẩn</button>
                        </c:when>
                        <c:otherwise>
                          <button type="submit" name="action" value="activate">Hiện</button>
                        </c:otherwise>
                      </c:choose>
                      <button type="submit" name="action" value="delete"
                              onclick="return confirm('Bạn có chắc muốn xóa sản phẩm này không?');">Xóa</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty requestScope.products and not requestScope.productLoadFailed}">
                <tr><td colspan="7">Không có sản phẩm nào phù hợp.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>

        <c:if test="${requestScope.totalPages > 1}">
          <nav class="admin-pagination" aria-label="Phân trang sản phẩm">
            <c:if test="${requestScope.currentPage > 1}">
              <c:url var="prevUrl" value="/admin/products">
                <c:param name="action" value="list" />
                <c:param name="keyword" value="${requestScope.keyword}" />
                <c:if test="${not empty requestScope.selectedBrandId}"><c:param name="brandId" value="${requestScope.selectedBrandId}" /></c:if>
                <c:if test="${not empty requestScope.selectedCategoryId}"><c:param name="categoryId" value="${requestScope.selectedCategoryId}" /></c:if>
                <c:param name="active" value="${requestScope.selectedActive}" />
                <c:param name="page" value="${requestScope.currentPage - 1}" />
              </c:url>
              <a href="<c:out value='${prevUrl}' />">&laquo; Trước</a>
            </c:if>

            <span>Trang ${requestScope.currentPage} / ${requestScope.totalPages}</span>

            <c:if test="${requestScope.currentPage < requestScope.totalPages}">
              <c:url var="nextUrl" value="/admin/products">
                <c:param name="action" value="list" />
                <c:param name="keyword" value="${requestScope.keyword}" />
                <c:if test="${not empty requestScope.selectedBrandId}"><c:param name="brandId" value="${requestScope.selectedBrandId}" /></c:if>
                <c:if test="${not empty requestScope.selectedCategoryId}"><c:param name="categoryId" value="${requestScope.selectedCategoryId}" /></c:if>
                <c:param name="active" value="${requestScope.selectedActive}" />
                <c:param name="page" value="${requestScope.currentPage + 1}" />
              </c:url>
              <a href="<c:out value='${nextUrl}' />">Sau &raquo;</a>
            </c:if>
          </nav>
        </c:if>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Quản lý sản phẩm</footer>
</body>
</html>
