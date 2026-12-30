<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${not requestScope.variantLoaded}">
  <c:redirect url="/admin/products?action=list" />
</c:if>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý biến thể sản phẩm</title>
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
        <p><a href="${pageContext.request.contextPath}/admin/products?action=list">&larr; Quay lại danh sách sản phẩm</a></p>
        <h1>Quản lý biến thể</h1>

        <div class="product-summary-bar">
          <strong><c:out value="${product.name}" /></strong>
          <span> · Thương hiệu: <c:out value="${product.brand != null ? product.brand.name : '—'}" /></span>
          <span> · Giá cơ bản: <fmt:formatNumber value="${product.basePrice}" pattern="#,##0" />đ</span>
          <span> · Trạng thái: ${product.active ? 'Đang hiện' : 'Đang ẩn'}</span>
        </div>

        <c:if test="${not empty requestScope.message}">
          <p role="status"><c:out value="${requestScope.message}" /></p>
        </c:if>

        <c:set var="editing" value="${not empty requestScope.formVariant.variantId}" />
        <div>
          <h2>${editing ? 'Sửa biến thể' : 'Thêm biến thể'}</h2>
          <form action="${pageContext.request.contextPath}/admin/variants" method="post" accept-charset="UTF-8">
            <input type="hidden" name="productId" value="${product.productId}">
            <input type="hidden" name="action" value="${editing ? 'update' : 'insert'}">
            <c:if test="${editing}">
              <input type="hidden" name="variantId" value="${requestScope.formVariant.variantId}">
            </c:if>

            <label>
              Màu sắc
              <select name="colorId" required>
                <option value="">-- Chọn màu sắc --</option>
                <c:forEach var="color" items="${requestScope.colors}">
                  <c:if test="${color.active or requestScope.formColorId eq color.colorId}">
                    <option value="${color.colorId}"
                            <c:if test="${requestScope.formColorId eq color.colorId}">selected</c:if>>
                      <c:out value="${color.name}" /> (<c:out value="${color.hexCode}" />)<c:if test="${not color.active}"> [Ngừng dùng]</c:if>
                    </option>
                  </c:if>
                </c:forEach>
              </select>
            </label>

            <label>
              Kích cỡ
              <select name="sizeId" required>
                <option value="">-- Chọn kích cỡ --</option>
                <c:forEach var="size" items="${requestScope.sizes}">
                  <c:if test="${size.active or requestScope.formSizeId eq size.sizeId}">
                    <option value="${size.sizeId}"
                            <c:if test="${requestScope.formSizeId eq size.sizeId}">selected</c:if>>
                      Size <c:out value="${size.sizeValue}" /><c:if test="${not size.active}"> [Ngừng dùng]</c:if>
                    </option>
                  </c:if>
                </c:forEach>
              </select>
            </label>

            <label>
              Phụ thu giá (VNĐ, có thể âm hoặc 0)
              <input name="priceAdjustment" type="number" step="0.01"
                     value="<c:out value='${empty requestScope.formVariant.priceAdjustment ? "0" : requestScope.formVariant.priceAdjustment}' />">
            </label>

            <label>
              Tồn kho
              <input name="stockQuantity" type="number" min="0" step="1" required
                     value="<c:out value='${empty requestScope.formVariant ? "0" : requestScope.formVariant.stockQuantity}' />">
            </label>

            <button type="submit">${editing ? 'Lưu thay đổi' : 'Thêm biến thể'}</button>
            <c:if test="${editing}">
              <a href="${pageContext.request.contextPath}/admin/variants?productId=${product.productId}">Hủy sửa</a>
            </c:if>
          </form>
        </div>

        <h2>Danh sách biến thể (${requestScope.variants.size()})</h2>
        <div role="region" aria-label="Danh sách biến thể sản phẩm" tabindex="0">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Màu sắc</th>
                <th>Size</th>
                <th>Phụ thu</th>
                <th>Giá bán</th>
                <th>Tồn kho</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="v" items="${requestScope.variants}">
                <c:set var="adj" value="${v.priceAdjustment != null ? v.priceAdjustment : 0}" />
                <c:set var="salePrice" value="${product.basePrice + adj}" />
                <tr>
                  <td><c:out value="${v.variantId}" /></td>
                  <td>
                    <c:if test="${v.color != null}">
                      <span class="color-swatch" style="background-color: <c:out value='${v.color.hexCode}' />;"></span>
                      <c:out value="${v.color.name}" />
                    </c:if>
                  </td>
                  <td><c:out value="${v.size != null ? v.size.sizeValue : '—'}" /></td>
                  <td><fmt:formatNumber value="${adj}" pattern="#,##0" />đ</td>
                  <td><fmt:formatNumber value="${salePrice}" pattern="#,##0" />đ</td>
                  <td>
                    <form class="variant-stock-form" action="${pageContext.request.contextPath}/admin/variants" method="post">
                      <input type="hidden" name="productId" value="${product.productId}">
                      <input type="hidden" name="variantId" value="${v.variantId}">
                      <input type="hidden" name="action" value="updateStock">
                      <input type="number" name="stockQuantity" min="0" step="1" required
                             value="${v.stockQuantity}" aria-label="Tồn kho biến thể ${v.variantId}">
                      <button type="submit">Lưu</button>
                    </form>
                  </td>
                  <td>${v.active ? 'Đang bán' : 'Ngừng bán'}</td>
                  <td>
                    <a href="${pageContext.request.contextPath}/admin/variants?action=edit&amp;productId=${product.productId}&amp;variantId=${v.variantId}">Sửa</a>
                    <form class="variant-actions" action="${pageContext.request.contextPath}/admin/variants" method="post">
                      <input type="hidden" name="productId" value="${product.productId}">
                      <input type="hidden" name="variantId" value="${v.variantId}">
                      <c:choose>
                        <c:when test="${v.active}">
                          <button type="submit" name="action" value="deactivate">Tắt bán</button>
                        </c:when>
                        <c:otherwise>
                          <button type="submit" name="action" value="activate">Bật bán</button>
                        </c:otherwise>
                      </c:choose>
                      <button type="submit" name="action" value="delete"
                              onclick="return confirm('Bạn có chắc muốn xóa biến thể này không?');">Xóa</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty requestScope.variants and not requestScope.variantLoadFailed}">
                <tr><td colspan="8">Sản phẩm này chưa có biến thể nào.</td></tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <footer>STRYDE ADMIN · Quản lý biến thể sản phẩm</footer>
</body>
</html>
