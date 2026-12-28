<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Stryde - Chi tiết đơn hàng</title>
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
        <h1>Chi tiết đơn hàng #${order.orderId}</h1>

        <a href="${pageContext.request.contextPath}/admin/orders">
            ← Quay lại danh sách đơn hàng
        </a>

        <fmt:setLocale value="vi_VN"/>

        <%-- Hiển thị thông báo lỗi từ Controller --%>
        <c:if test="${not empty error}">
            <p role="alert">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <h2>Thông tin khách hàng</h2>

        <p>
            <strong>Họ tên:</strong>
            <c:out value="${order.user.fullName}" default="—"/>
        </p>

        <p>
            <strong>Số điện thoại:</strong>
            <c:out value="${order.user.phone}" default="—"/>
        </p>

        <p>
            <strong>Email:</strong>
            <c:out value="${order.user.email}" default="—"/>
        </p>

        <p>
            <strong>Địa chỉ giao hàng:</strong>
            <c:out value="${order.shippingAddress}" default="—"/>
        </p>

        <p>
            <strong>Ghi chú:</strong>
            <c:out value="${order.note}" default="Không có"/>
        </p>

        <h2>Danh sách sản phẩm</h2>

        <div role="region" aria-label="Sản phẩm trong đơn" tabindex="0">
            <table>
                <thead>
                <tr>
                    <th>STT</th>
                    <th>Tên sản phẩm</th>
                    <th>Màu sắc</th>
                    <th>Kích cỡ</th>
                    <th>Số lượng</th>
                </tr>
                </thead>

                <tbody>
                <c:forEach var="item" items="${order.lineItems}" varStatus="st">
                    <tr>
                        <td>${st.count}</td>

                        <td>
                            <c:out value="${item.productVariant.product.name}"/>
                        </td>

                        <td>
                            <c:out value="${item.productVariant.color.name}"/>
                        </td>

                        <td>
                            <c:out value="${item.productVariant.size.sizeValue}"/>
                        </td>

                        <td>${item.quantity}</td>
                    </tr>
                </c:forEach>

                <c:if test="${empty order.lineItems}">
                    <tr>
                        <td colspan="5">Chưa có sản phẩm trong đơn hàng.</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>

        <h2>Thông tin thanh toán</h2>

        <p>
            <strong>Phương thức thanh toán:</strong>

            <c:choose>
                <c:when test="${order.payment.paymentMethod == 'COD'}">
                    Thanh toán khi nhận hàng
                </c:when>
                <c:when test="${order.payment.paymentMethod == 'BANK_TRANSFER'}">
                    Chuyển khoản ngân hàng
                </c:when>
                <c:otherwise>Chưa xác định</c:otherwise>
            </c:choose>
        </p>

        <c:if test="${order.payment != null && order.payment.paymentMethod == 'BANK_TRANSFER'}">
            <p>
                <strong>Nội dung chuyển khoản:</strong>
                <strong>STRYDE${order.orderId}</strong>
            </p>
        </c:if>

        <p>
            <strong>Số tiền thanh toán:</strong>

            <c:choose>
                <c:when test="${order.payment.amount != null}">
                    <fmt:formatNumber value="${order.payment.amount}"
                                      type="currency"
                                      currencyCode="VND"/>
                </c:when>
                <c:otherwise>Chưa có thông tin</c:otherwise>
            </c:choose>
        </p>
        <p>
            <strong>Trạng thái thanh toán:</strong>
            <c:choose>
                <c:when test="${order.payment.paymentDate != null}">Đã thanh toán</c:when>
                <c:otherwise>Chưa thanh toán</c:otherwise>
            </c:choose>
        </p>

        <c:if test="${order.payment != null
            && order.payment.paymentDate == null
            && order.status != 'CANCELLED'}">
            <form method="post" action="${pageContext.request.contextPath}/admin/orders">
                <input type="hidden" name="action" value="confirmPayment">
                <input type="hidden" name="orderId" value="${order.orderId}">
                <button type="submit">Xác nhận đã thanh toán</button>
            </form>
        </c:if>
        <h2>Trạng thái đơn hàng</h2>

        <p>
            <strong>Trạng thái hiện tại:</strong>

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
        </p>

        <%-- Chỉ hiển thị thao tác phù hợp với trạng thái hiện tại --%>
        <c:if test="${order.status == 'PENDING'
                    || order.status == 'CONFIRMED'
                    || order.status == 'SHIPPING'}">

            <c:choose>
                <c:when test="${order.status == 'PENDING'
                                && order.payment != null
                                && order.payment.paymentMethod == 'BANK_TRANSFER'
                                && order.payment.paymentDate == null}">
                    <p>Vui lòng xác nhận đã thanh toán trước khi xác nhận đơn hàng.</p>
                </c:when>
                <c:otherwise>
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/orders">

                        <input type="hidden" name="action" value="updateStatus">
                        <input type="hidden" name="orderId" value="${order.orderId}">

                        <c:choose>
                            <c:when test="${order.status == 'PENDING'}">
                                <button type="submit" name="status" value="CONFIRMED">
                                    Xác nhận đơn hàng
                                </button>
                            </c:when>

                            <c:when test="${order.status == 'CONFIRMED'}">
                                <button type="submit" name="status" value="SHIPPING">
                                    Bắt đầu giao hàng
                                </button>
                            </c:when>

                            <c:when test="${order.status == 'SHIPPING'}">
                                <button type="submit" name="status" value="DELIVERED">
                                    Xác nhận đã giao hàng
                                </button>
                            </c:when>
                        </c:choose>

                    </form>
                </c:otherwise>
            </c:choose>
        </c:if>
    </main>
</div>

<footer>STRYDE ADMIN · Chi tiết đơn hàng</footer>

</body>
</html>