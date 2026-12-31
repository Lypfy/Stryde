<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<fmt:setLocale value="vi_VN"/>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thanh toán</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/user.css">
</head>
<body class="account-body">
<main class="user-page">
    <p class="user-breadcrumb">
        <a href="${pageContext.request.contextPath}/cart">Quay về giỏ hàng</a>
    </p>

    <header class="user-heading">
        <h1>Xác nhận đặt hàng</h1>
    </header>

    <c:if test="${not empty message}">
        <p class="order-alert" role="alert"><c:out value="${message}"/></p>
    </c:if>

    <form id="placeOrderForm" method="post" action="${pageContext.request.contextPath}/checkout">
        <input type="hidden" name="action" value="createOrder">
        <input type="hidden" name="couponCode" value="<c:out value='${couponCode}'/>">
        <c:forEach var="id" items="${selectedItems}">
            <input type="hidden" name="selectedItems" value="${id}">
        </c:forEach>

    </form>

    <div class="checkout-form">
        <div class="checkout-main">
            <section class="user-content">
                <h2>Sản phẩm</h2>
                <div class="order-items-list">
                    <c:forEach var="item" items="${items}">
                        <c:set var="variant" value="${item.productVariant}"/>
                        <c:set var="product" value="${variant.product}"/>
                        <c:set var="unitPrice" value="${product.basePrice + variant.priceAdjustment}"/>
                        <article class="order-item-card">
                            <div>
                                <h3><c:out value="${product.name}"/></h3>
                                <p>
                                    <c:out value="${variant.color.name}"/> &middot;
                                    Size <c:out value="${variant.size.sizeValue}"/> &middot;
                                    SL: ${item.quantity}
                                </p>
                            </div>
                            <p class="order-item-price">
                                <fmt:formatNumber value="${unitPrice * item.quantity}"
                                                  type="currency" currencyCode="VND"/>
                            </p>
                        </article>
                    </c:forEach>
                </div>
            </section>

            <section class="user-content">
                <h2>Địa chỉ giao hàng</h2>
                <c:choose>
                    <c:when test="${empty addresses}">
                        <p class="order-empty">
                            Bạn chưa có địa chỉ giao hàng.
                            <a href="${pageContext.request.contextPath}/address">Thêm địa chỉ</a>
                        </p>
                    </c:when>
                    <c:otherwise>
                        <div class="checkout-option-list">
                            <c:forEach var="addr" items="${addresses}" varStatus="st">
                                <label class="checkout-option">
                                    <input type="radio" form="placeOrderForm" name="addressId" value="${addr.addressId}" required
                                        ${addr.isDefault or st.first ? 'checked' : ''}>
                                    <span>
                                        <c:out value="${addr.street}, ${addr.district}, ${addr.city}"/>
                                        <c:if test="${addr.isDefault}"> <strong>(Mặc định)</strong></c:if>
                                    </span>
                                </label>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>

            <div class="coupon-section">

                <div class="coupon-heading">
                    <label for="couponCode" class="coupon-label">
                        Mã ưu đãi
                    </label>

                    <button type="submit" form="checkoutForm" class="btn-view-coupons"
                            name="action" value="viewCoupons" formnovalidate>
                        Xem mã giảm giá
                    </button>
                </div>

                <dialog id="couponPicker" class="coupon-picker" aria-labelledby="couponPickerTitle"  ${showCoupons ? 'open' : ''}>

                    <div class="coupon-heading">
                        <h3 id="couponPickerTitle">Mã giảm giá</h3>
                        <%-- dong hop thoat khi clich Dong--%>
                        <form method="dialog">
                            <button type="submit" class="btn-view-coupons">
                                Đóng
                            </button>
                        </form>
                    </div>

                    <ul class="coupon-list">

                        <c:forEach var="coupon" items="${coupons}">
                            <li>
                                <span>
                                    <strong><c:out value="${coupon.coupon.couponCode}"/></strong>
                                </span>
                                <button type="submit" form="checkoutForm" class="btn-apply-coupon" formnovalidate
                                        formaction="${pageContext.request.contextPath}/checkout?action=chooseCoupon"
                                        name="chosenCouponCode"
                                        value="<c:out value='${coupon.coupon.couponCode}'/>">
                                    Chọn mã
                                </button>

                            </li>
                        </c:forEach>

                    </ul>

                </dialog>

                <form id="checkoutForm" class="coupon-form" action="${pageContext.request.contextPath}/checkout" method="post">

                    <c:forEach var="id" items="${selectedItems}">
                        <input type="hidden" name="selectedItems" value="${id}">
                    </c:forEach>

                    <input type="text" id="couponCode" class="coupon-input" name="couponCode"
                           value="<c:out value='${couponCode}'/>"
                           placeholder="Nhập mã giảm giá">

                    <button type="submit" class="btn-apply-coupon" name="action" value="applyCoupon">
                        Áp dụng
                    </button>
                </form>
            </div>

            <section class="user-content">
                <h2>Phương thức thanh toán</h2>
                <div class="checkout-option-list">
                    <label class="checkout-option">
                        <input type="radio" form="placeOrderForm" name="paymentMethod" value="COD" checked required>
                        <span>Thanh toán khi nhận hàng (COD)</span>
                    </label>
                    <label class="checkout-option">
                        <input type="radio" form="placeOrderForm" name="paymentMethod" value="BANK_TRANSFER" required>
                        <span>Chuyển khoản ngân hàng</span>
                    </label>
                </div>
                <p class="checkout-hint">
                    Nếu chọn chuyển khoản, vui lòng ghi rõ mã đơn hàng sau khi đặt.
                    Đơn hàng sẽ được xác nhận thanh toán sau khi Admin kiểm tra.
                </p>
            </section>

            <section class="user-content">
                <h2>Ghi chú</h2>
                <textarea form="placeOrderForm" class="checkout-note" name="note" maxlength="255" rows="3"
                          placeholder="Ghi chú cho người giao hàng (không bắt buộc)"></textarea>
            </section>
        </div>

        <aside class="user-content checkout-summary">
            <h2>Tóm tắt thanh toán</h2>
            <dl class="profile-details">
                <div>
                    <dt>Tạm tính</dt>
                    <dd><fmt:formatNumber value="${subTotal}" type="currency" currencyCode="VND"/></dd>
                </div>
                <c:if test="${not empty couponCode}">
                    <div>
                        <dt>Mã giảm giá</dt>
                        <dd><c:out value="${couponCode}"/></dd>
                    </div>
                </c:if>
                <div class="checkout-total">
                    <dt>Tổng cộng</dt>
                    <dd><fmt:formatNumber value="${total}" type="currency" currencyCode="VND"/></dd>
                </div>
            </dl>
            <button type="submit" form="placeOrderForm" class="checkout-submit" ${empty addresses ? 'disabled' : ''}>Đặt hàng</button>
        </aside>
    </div>
</main>
</body>
</html>
