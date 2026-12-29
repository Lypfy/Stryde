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
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/user.css">
</head>
<body class="account-body">
<c:import url="/header.jsp" charEncoding="UTF-8" />
<main class="user-page">
    <nav class="user-breadcrumb" aria-label="Đường dẫn">
        <a href="${pageContext.request.contextPath}/home.jsp">Trang chủ</a>
        <span>/</span>
        <a href="${pageContext.request.contextPath}/orders">Đơn hàng của tôi</a>
        <span>/</span>
        <span>Đơn hàng #${order.orderId}</span>
    </nav>

    <header class="user-heading">
        <h1>Chi tiết đơn hàng #${order.orderId}</h1>
    </header>

    <c:set var="showTransfer"
           value="${order.status == 'PENDING'
                    && order.payment.paymentMethod == 'BANK_TRANSFER'
                    && order.payment.paymentDate == null}"/>

    <div class="order-detail-layout ${showTransfer ? 'order-detail-layout--two-col' : ''}">
        <section class="user-content order-detail-content">
            <div class="order-detail-head">
                <h2>Thông tin đơn hàng</h2>
                <c:choose>
                    <c:when test="${order.status == 'PENDING'}"><span class="order-status order-status--pending">Chờ xác nhận</span></c:when>
                    <c:when test="${order.status == 'CONFIRMED'}"><span class="order-status order-status--confirmed">Đã xác nhận</span></c:when>
                    <c:when test="${order.status == 'SHIPPING'}"><span class="order-status order-status--shipping">Đang giao hàng</span></c:when>
                    <c:when test="${order.status == 'DELIVERED'}"><span class="order-status order-status--delivered">Đã giao hàng</span></c:when>
                    <c:when test="${order.status == 'CANCELLED'}"><span class="order-status order-status--cancelled">Đã hủy</span></c:when>
                    <c:otherwise><span class="order-status">Không xác định</span></c:otherwise>
                </c:choose>
            </div>

            <dl class="profile-details">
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
                    <dd class="order-amount">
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
                            <c:when test="${order.payment.paymentDate != null}"><span class="order-status order-status--delivered">Đã thanh toán</span></c:when>
                            <c:otherwise><span class="order-status order-status--pending">Chưa thanh toán</span></c:otherwise>
                        </c:choose>
                    </dd>
                </div>
            </dl>

            <section class="order-detail-section">
                <h2>Sản phẩm</h2>
                <c:if test="${empty order.lineItems}">
                    <p class="order-empty">Đơn hàng này chưa có thông tin sản phẩm.</p>
                </c:if>

                <div class="order-items-list">
                    <c:forEach var="item" items="${order.lineItems}">
                        <article class="order-item-card">
                            <div>
                                <h3><c:out value="${item.productVariant.product.name}" default="Sản phẩm"/></h3>
                                <p class="order-item-meta">
                                    <span>Màu <c:out value="${item.productVariant.color.name}" default="—"/></span>
                                    <span>Cỡ <c:out value="${item.productVariant.size.sizeValue}" default="—"/></span>
                                    <span>Số lượng ${item.quantity}</span>
                                </p>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </section>

            <c:if test="${order.status == 'PENDING'}">
                <form class="order-detail-cancel" method="post" action="${pageContext.request.contextPath}/orders">
                    <input type="hidden" name="action" value="cancel">
                    <input type="hidden" name="orderId" value="${order.orderId}">
                    <button type="submit" class="btn-outline-danger">Hủy đơn</button>
                </form>
            </c:if>
        </section>

        <c:if test="${showTransfer}">
            <aside class="user-content order-transfer-box">
                <h2>Thông tin chuyển khoản</h2>
                <c:if test="${not empty vietQrUrl}">
                    <div class="order-transfer-qr">
                        <img src="<c:out value='${vietQrUrl}'/>"
                             alt="Mã QR chuyển khoản đơn hàng #${order.orderId}"
                             width="260">
                    </div>
                </c:if>
                <dl class="profile-details">
                    <div>
                        <dt>Ngân hàng</dt>
                        <dd><c:out value="${bankName}" default="—"/></dd>
                    </div>
                    <div>
                        <dt>Số tài khoản</dt>
                        <dd>
                            <c:out value="${bankAccountNo}" default="—"/>
                            <button type="button"
                                    class="btn-copy"
                                    data-copy="<c:out value='${bankAccountNo}'/>"
                                    onclick="copyTransferText(this)">Sao chép</button>
                        </dd>
                    </div>
                    <div>
                        <dt>Chủ tài khoản</dt>
                        <dd><c:out value="${bankAccountName}" default="—"/></dd>
                    </div>
                    <div>
                        <dt>Số tiền</dt>
                        <dd class="order-amount">
                            <fmt:formatNumber value="${order.payment.amount}"
                                              type="currency" currencyCode="VND"/>
                        </dd>
                    </div>
                    <div>
                        <dt>Nội dung chuyển khoản</dt>
                        <dd>
                            <strong><c:out value="${transferContent}" default="—"/></strong>
                            <button type="button"
                                    class="btn-copy"
                                    data-copy="<c:out value='${transferContent}'/>"
                                    onclick="copyTransferText(this)">Sao chép</button>
                        </dd>
                    </div>
                </dl>
                <p class="order-transfer-note">Vui lòng chuyển khoản đúng số tiền và nội dung trong vòng 24 giờ để cửa hàng đối soát và xác nhận đơn.</p>
            </aside>
        </c:if>
    </div>
</main>
<c:import url="/footer.jsp" charEncoding="UTF-8" />
<script>
    function copyTransferText(btn) {
        const text = btn.getAttribute("data-copy");
        if (!text || !navigator.clipboard) return;
        navigator.clipboard.writeText(text).then(() => {
            const oldText = btn.textContent;
            btn.textContent = "Đã chép";
            setTimeout(() => { btn.textContent = oldText; }, 1500);
        });
    }
</script>
</body>
</html>