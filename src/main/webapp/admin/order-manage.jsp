<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Stryde - Quản lý đơn hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>

<header>
    <a href="${pageContext.request.contextPath}/admin.jsp">
        STRYDE <small>ADMIN</small>
    </a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
</header>

<div>
    <admin:adminSidebar activePage="orders" />

    <main>
        <h1>Quản lý đơn hàng</h1>
        <p>Danh sách đơn hàng của khách hàng.</p>

        <c:if test="${not empty error}">
            <p role="alert"><c:out value="${error}"/></p>
        </c:if>

        <fmt:setLocale value="vi_VN"/>

        <div role="region" aria-label="Danh sách đơn hàng" tabindex="0">
            <table>
                <thead>
                <tr>
                    <th>Mã đơn</th>
                    <th>Khách hàng</th>
                    <th>Số điện thoại</th>
                    <th>Số tiền</th>
                    <th>Thanh toán</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
                </thead>

                <tbody>
                <c:forEach var="order" items="${orders}">
                    <tr>
                        <td>#${order.orderId}</td>

                        <td>
                            <c:out value="${order.user.fullName}" default="—"/>
                        </td>

                        <td>
                            <c:out value="${order.user.phone}" default="—"/>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${order.payment.amount != null}">
                                    <fmt:formatNumber value="${order.payment.amount}"
                                                      type="currency"
                                                      currencyCode="VND"/>
                                </c:when>
                                <c:otherwise>—</c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${order.payment.paymentMethod == 'COD'}">
                                    COD
                                </c:when>
                                <c:when test="${order.payment.paymentMethod == 'BANK_TRANSFER'}">
                                    Chuyển khoản
                                </c:when>
                                <c:otherwise>—</c:otherwise>
                            </c:choose>
                            <c:if test="${order.payment != null}">
                                <c:choose>
                                    <c:when test="${order.payment.paymentDate != null}">— Đã TT</c:when>
                                    <c:otherwise>— Chưa TT</c:otherwise>
                                </c:choose>
                            </c:if>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${order.status == 'PENDING'}">
                                    Chờ xác nhận
                                </c:when>
                                <c:when test="${order.status == 'CONFIRMED'}">
                                    Đã xác nhận
                                </c:when>
                                <c:when test="${order.status == 'SHIPPING'}">
                                    Đang giao hàng
                                </c:when>
                                <c:when test="${order.status == 'DELIVERED'}">
                                    Đã giao hàng
                                </c:when>
                                <c:when test="${order.status == 'CANCELLED'}">
                                    Đã hủy
                                </c:when>
                                <c:otherwise>Không xác định</c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <a href="${pageContext.request.contextPath}/admin/orders?action=detail&amp;orderId=${order.orderId}">
                                Xem chi tiết
                            </a>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty orders}">
                    <tr>
                        <td colspan="7">Chưa có đơn hàng nào.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </main>
</div>

<footer>STRYDE ADMIN · Quản lý đơn hàng</footer>

</body>
</html>