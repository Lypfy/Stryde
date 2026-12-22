<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:if test="${empty requestScope.order}">
    <c:redirect url="/orders"/>
</c:if>
<fmt:setLocale value="vi_VN"/>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chi tiết đơn hàng #${order.orderId}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/user.css">
</head>
<body class="account-body">
<main class="user-page">
    <p class="user-breadcrumb">
        <a href="${pageContext.request.contextPath}/orders">Quay về đơn hàng của tôi</a>
    </p>

    <header class="user-heading">
        <h1>Chi tiết đơn hàng #${order.orderId}</h1>
    </header>

    <section class="user-content">
        <h2>Thông tin đơn hàng</h2>
        <dl class="profile-details">
            <div>
                <dt>Trạng thái</dt>
                <dd>
                    <c:choose>
                        <c:when test="${order.status == 'PENDING'}">Chờ xác nhận</c:when>
                        <c:when test="${order.status == 'CONFIRMED'}">Đã xác nhận</c:when>
                        <c:when test="${order.status == 'SHIPPING'}">Đang giao hàng</c:when>
                        <c:when test="${order.status == 'DELIVERED'}">Đã giao hàng</c:when>
                        <c:when test="${order.status == 'CANCELLED'}">Đã hủy</c:when>
                        <c:otherwise>Không xác định</c:otherwise>
                    </c:choose>
                </dd>
            </div>

            <div>
                <dt>Địa chỉ giao hàng</dt>
                <dd><c:out value="${order.shippingAddress}" default="—"/></dd>
            </div>

            <div>
                <dt>Thanh toán</dt>
                <dd>
                    <c:choose>
                        <c:when test="${order.payment.paymentMethod == 'COD'}">COD</c:when>
                        <c:when test="${order.payment.paymentMethod == 'BANK_TRANSFER'}">Chuyển khoản</c:when>
                        <c:otherwise>—</c:otherwise>
                    </c:choose>
                </dd>
            </div>

            <div>
                <dt>Tổng tiền</dt>
                <dd>
                    <c:choose>
                        <c:when test="${order.payment.amount != null}">
                            <fmt:formatNumber value="${order.payment.amount}"
                                              type="currency" currencyCode="VND"/>
                        </c:when>
                        <c:otherwise>—</c:otherwise>
                    </c:choose>
                </dd>
            </div>
            <div>
                <dt>Trạng thái thanh toán</dt>
                <dd>
                    <c:choose>
                        <c:when test="${order.payment.paymentDate != null}">Đã thanh toán</c:when>
                        <c:otherwise>Chưa thanh toán</c:otherwise>
                    </c:choose>
                </dd>
            </div>
        </dl>
        <c:if test="${order.status == 'PENDING'}">
            <form method="post" action="${pageContext.request.contextPath}/orders">
                <input type="hidden" name="action" value="cancel">
                <input type="hidden" name="orderId" value="${order.orderId}">
                <button type="submit">Hủy đơn</button>
            </form>
        </c:if>
        <h2>Sản phẩm</h2>
        <c:if test="${empty order.lineItems}">
            <p>Đơn hàng này chưa có thông tin sản phẩm.</p>
        </c:if>

        <c:forEach var="item" items="${order.lineItems}">
            <article>
                <h3><c:out value="${item.productVariant.product.name}" default="Sản phẩm"/></h3>
                <p>Màu <c:out value="${item.productVariant.color.name}" default="—"/></p>
                <p>Cỡ <c:out value="${item.productVariant.size.sizeValue}" default="—"/></p>
                <p>Số lượng ${item.quantity}</p>
            </article>
        </c:forEach>
    </section>
</main>
</body>
</html>