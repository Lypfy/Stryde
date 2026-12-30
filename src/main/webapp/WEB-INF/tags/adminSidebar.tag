<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="activePage" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<aside>
  <nav aria-label="Menu quản trị">
    <a href="${pageContext.request.contextPath}/admin.jsp"<c:if test="${activePage eq 'overview'}"> aria-current="page"</c:if>>Tổng quan</a>
    <a href="${pageContext.request.contextPath}/admin/user?action=getListUsers"<c:if test="${activePage eq 'users'}"> aria-current="page"</c:if>>Người dùng</a>
    <a href="${pageContext.request.contextPath}/admin/brands"<c:if test="${activePage eq 'brands'}"> aria-current="page"</c:if>>Thương hiệu</a>
    <a href="${pageContext.request.contextPath}/admin/categories?action=list">Danh mục</a>
    <a href="${pageContext.request.contextPath}/admin/orders"<c:if test="${activePage eq 'orders'}"> aria-current="page"</c:if>>Đơn hàng</a>
    <a href="${pageContext.request.contextPath}/admin/colors"<c:if test="${activePage eq 'colors'}"> aria-current="page"</c:if>>Màu sắc</a>
    <a href="${pageContext.request.contextPath}/admin/sizes"<c:if test="${activePage eq 'sizes'}"> aria-current="page"</c:if>>Kích cỡ</a>
    <a href="${pageContext.request.contextPath}/admin/coupons"<c:if test="${activePage eq 'coupons'}"> aria-current="page"</c:if>>Mã giảm giá</a>
    <a href="${pageContext.request.contextPath}/admin/products?action=list"<c:if test="${activePage eq 'products'}"> aria-current="page"</c:if>>Sản phẩm</a>
  </nav>
</aside>
