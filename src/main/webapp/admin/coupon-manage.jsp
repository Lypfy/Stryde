<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Stryde - Quản lý mã giảm giá</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/styles/admin.css">
</head>

<body>

<header>
    <a href="${pageContext.request.contextPath}/admin.jsp">
        STRYDE <small>ADMIN</small>
    </a>
    <a href="${pageContext.request.contextPath}/home.jsp">
        Xem website
    </a>
    <span>Quản trị viên</span>
</header>

<div>
    <admin:adminSidebar activePage="coupons"/>

    <main>
        <h1>Quản lý mã giảm giá</h1>
        <p>Thêm, cập nhật và quản lý các mã giảm giá.</p>

        <%-- Thông báo từ Servlet --%>
        <c:if test="${not empty message}">
            <p class="message">
                <c:out value="${message}"/>
            </p>
        </c:if>

        <%-- Form thêm hoặc cập nhật mã giảm giá --%>
        <details open>
            <summary>
                ${empty editCoupon ? 'Thêm mã giảm giá' : 'Cập nhật mã giảm giá'}
            </summary>

            <form method="post"
                  action="${pageContext.request.contextPath}/admin/coupons">

                <input type="hidden" name="action"
                       value="${empty editCoupon ? 'add' : 'update'}">

                <input type="hidden" name="couponId"
                       value="${editCoupon.couponId}">

                <div class="coupon-admin-fields">

                    <label>Mã giảm giá
                        <input type="text"
                               name="couponCode"
                               value="<c:out value='${editCoupon.couponCode}'/>"
                               placeholder="Ví dụ STRYDE10"
                               required>
                    </label>

                    <select name="couponDiscountType" required>
                        <option value="PERCENTAGE"
                        ${editCoupon.couponDiscountType eq 'PERCENTAGE' ? 'selected' : ''}>
                            Phần trăm (%)
                        </option>
                        <option value="FIXED_AMOUNT"
                        ${editCoupon.couponDiscountType eq 'FIXED_AMOUNT' ? 'selected' : ''}>
                            Số tiền cố định (₫)
                        </option>
                    </select>

                    <label>Giá trị giảm
                        <input type="number"
                               name="discountValue"
                               value="${editCoupon.discountValue}"
                               min="0.01"
                               step="0.01"
                               placeholder="Ví dụ 10"
                               required>
                    </label>

<%--                    <label>Giảm tối đa--%>
<%--                        <input type="number"--%>
<%--                               name="maxDiscount"--%>
<%--                               value="${editCoupon.maxDiscount}"--%>
<%--                               min="0"--%>
<%--                               step="0.01"--%>
<%--                               placeholder="Ví dụ 100000">--%>
<%--                    </label>--%>

                    <label>Số lượng
                        <input type="number"
                               name="quantity"
                               value="${editCoupon.quantity}"
                               min="0"
                               step="1"
                               placeholder="Ví dụ 100"
                               required>
                    </label>

                </div>

                <button type="submit">
                    ${empty editCoupon ? 'Thêm mã' : 'Lưu thay đổi'}
                </button>

                <c:if test="${not empty editCoupon}">
                    <a href="${pageContext.request.contextPath}/admin/coupons">
                        Hủy chỉnh sửa
                    </a>
                </c:if>

            </form>
        </details>

        <%-- Danh sách mã giảm giá --%>
        <section aria-labelledby="couponListTitle">

            <h2 id="couponListTitle">Danh sách mã giảm giá</h2>

            <%-- Form tìm kiếm --%>
            <form method="get"
                  action="${pageContext.request.contextPath}/admin/coupons"
                  class="coupon-admin-search">

                <input type="hidden" name="action" value="search">

                <label for="couponSearch">
                    Tìm theo mã
                    <input type="search"
                           id="couponSearch"
                           name="keyword"
                           value="<c:out value='${keyword}'/>"
                           placeholder="Nhập mã giảm giá">
                </label>

                <button type="submit">Tìm kiếm</button>

                <a href="${pageContext.request.contextPath}/admin/coupons">
                    Tất cả
                </a>

            </form>

            <div role="region"
                 aria-labelledby="couponListTitle"
                 tabindex="0">

                <table>
                    <thead>
                    <tr>
                        <th scope="col">Mã giảm giá</th>
                        <th scope="col">Loại giảm giá</th>
                        <th scope="col">Giá trị giảm</th>
<%--                        <th scope="col">Giảm tối đa</th>--%>
                        <th scope="col">Số lượng</th>
                        <th scope="col">Thao tác</th>
                    </tr>
                    </thead>

                    <tbody>

                    <c:forEach var="coupon" items="${coupons}">
                        <tr>
                            <th scope="row">
                                <c:out value="${coupon.couponCode}"/>
                            </th>

                            <td>
                                <c:choose>
                                    <c:when test="${coupon.couponDiscountType == 'PERCENTAGE'}">
                                        Phần trăm
                                    </c:when>

                                    <c:otherwise>
                                        Số tiền cố định
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <c:choose>
                                    <c:when test="${coupon.couponDiscountType == 'PERCENTAGE'}">
                                        <fmt:formatNumber value="${coupon.discountValue}"/>%
                                    </c:when>

                                    <c:otherwise>
                                        <fmt:formatNumber value="${coupon.discountValue}"/> ₫
                                    </c:otherwise>
                                </c:choose>
                            </td>

<%--                            <td>--%>
<%--                                <c:choose>--%>
<%--                                    <c:when test="${not empty coupon.maxDiscount}">--%>
<%--                                        <fmt:formatNumber value="${coupon.maxDiscount}"/> ₫--%>
<%--                                    </c:when>--%>

<%--                                    <c:otherwise>--%>
<%--                                        Không giới hạn--%>
<%--                                    </c:otherwise>--%>
<%--                                </c:choose>--%>
<%--                            </td>--%>

                            <td>
                                <c:out value="${coupon.quantity}"/>
                            </td>

                            <td>
                                <div class="coupon-admin-actions">

                                        <%-- Nút sửa --%>
                                    <form method="get"
                                          action="${pageContext.request.contextPath}/admin/coupons">

                                        <input type="hidden"
                                               name="couponId"
                                               value="${coupon.couponId}">

                                        <button type="submit"
                                                name="action"
                                                value="edit">
                                            Sửa
                                        </button>

                                    </form>

                                        <%-- Nút xóa --%>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/coupons">

                                        <input type="hidden"
                                               name="couponId"
                                               value="${coupon.couponId}">

                                        <button type="submit"
                                                name="action"
                                                value="delete"
                                        disabled>
                                            Xóa
                                        </button>

                                    </form>

                                </div>
                            </td>
                        </tr>
                    </c:forEach>

                    <%-- Danh sách trống --%>
                    <c:if test="${empty coupons}">
                        <tr>
                            <td colspan="5">
                                Không tìm thấy mã giảm giá.
                            </td>
                        </tr>
                    </c:if>

                    </tbody>
                </table>
            </div>
        </section>
    </main>
</div>

<footer>STRYDE ADMIN · Quản lý mã giảm giá</footer>

</body>
</html>
