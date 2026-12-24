<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Giỏ hàng của bạn</title>
    <c:url value="/styles/cart.css" var="cartStyles">
        <c:param name="v" value="3" />
    </c:url>
    <link rel="stylesheet" href="${cartStyles}">
</head>

<body>
    <div class="cart-page">
        <nav class="breadcrumb">
            <a href="home.jsp">Trang chủ</a>
            <span>/</span>
            <span>Giỏ hàng</span>
        </nav>

        <div class="cart-header">
            <h1 class="cart-title">Giỏ hàng của bạn</h1>
            <p class="cart-subtitle">1 sản phẩm đã sẵn sàng cho những bước đi mới.</p>
        </div>

        <main class="cart-layout">
            <div>
                <table class="cart-table">
                    <thead>
                        <tr>
                            <th>Sản phẩm</th>
                            <th>Số lượng</th>
                            <th>Đơn giá</th>
                            <th>Thành tiền</th>
                        </tr>
                    </thead>
                    <tbody>

                        <c:forEach var="item" items="${lineItems}">

                            <c:set var="variant" value="${item.productVariant}"/>

                            <c:set var="product" value="${variant.product}"/>

                            <c:set var="unitPrice"
                                   value="${product.basePrice + variant.priceAdjustment}"/>
                            <tr>
                                <td>
                                    <div class="cart-product">

                                        <input type="checkbox" class="cart-item-checkbox" name="selectedItems" value="${item.lineItemId}" form="checkoutForm"
                                            ${not empty selectedItemIds and selectedItemIds.contains(item.lineItemId) ? 'checked' : ''}
                                               data-subtotal="${unitPrice * item.quantity}">

                                        <img class="cart-product-img" src="${variant.productImage.imageUrl}" alt="${product.name}">

                                        <div class="cart-product-info">

                                            <p class="cart-product-name"> <c:out value="${product.name}"/> </p>

                                            <p class="cart-product-variant"> <c:out value="${variant.color.name}"/> &middot;
                                                Size ${variant.size.sizeValue}
                                            </p>

                                            <form action="cart" method="post">

                                                <input type="hidden" name="action" value="remove">

                                                <input type="hidden" name="lineItemId" value="${item.lineItemId}">

                                                <button type="submit" class="btn-remove">
                                                    Xóa
                                                </button>

                                            </form>

                                        </div>
                                    </div>
                                </td>

                                <td>
                                    <form class="qty-control" action="cart" method="post">

                                        <input type="hidden" name="lineItemId" value="${item.lineItemId}">

                                        <button type="submit" class="qty-btn" name="action" value="down">
                                            −
                                        </button>

                                        <span class="qty-value">${item.quantity}
                                        </span>

                                        <input type="hidden" name="quantity" value="${item.quantity}">

                                        <button type="submit" class="qty-btn" name="action" value="up">
                                            +
                                        </button>

                                    </form>
                                </td>

                                <td class="cart-unit-price">

                                    <fmt:formatNumber value="${unitPrice}"
                                                      pattern="#,##0"/>đ
                                </td>

                                <td class="cart-subtotal">
                                    <fmt:formatNumber
                                            value="${unitPrice * item.quantity}"
                                            pattern="#,##0"/>đ
                                </td>

                            </tr>

                        </c:forEach>
                        <c:if test="${empty lineItems}">
                            <tr>
                                <td colspan="4">
                                    Giỏ hàng của bạn đang trống.
                                </td>
                            </tr>
                        </c:if>

                    </tbody>
                </table>

                <a href="home.jsp" class="continue-shopping">&larr; Tiếp tục mua sắm</a>
            </div>

            <aside class="order-summary">
                <h2 class="summary-title">Tóm tắt đơn hàng</h2>

                <div class="summary-row">
                    <span>Tạm tính</span>
                    <strong  id="cartSubtotal" ><fmt:formatNumber value="${empty subtotal ? 0 : subtotal}"
                                              pattern="#,##0"/>đ</strong>
                </div>

                <div class="summary-row">
                    <span>Phí vận chuyển</span>
                    <strong>Miễn phí</strong>
                </div>

                <div class="coupon-section">

                    <div class="coupon-heading">
                        <label for="couponCode" class="coupon-label">
                            Mã ưu đãi
                        </label>

                        <button type="submit" class="btn-view-coupons"
                                form="checkoutForm" name="action" value="viewCoupons" formnovalidate>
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
                                    <button type="submit" class="btn-apply-coupon"
                                            form="checkoutForm" formnovalidate
                                            formaction="${pageContext.request.contextPath}/cart?action=chooseCoupon"
                                            name="chosenCouponCode"
                                            value="<c:out value='${coupon.coupon.couponCode}'/>">
                                        Chọn mã
                                    </button>

                                </li>
                            </c:forEach>

                        </ul>

                    </dialog>

                    <form id="checkoutForm" class="coupon-form" action="cart" method="post">

                        <input type="hidden" name="action" value="applyCoupon">

                        <input type="text" id="couponCode" name="couponCode" value="<c:out value='${couponCode}'/>" class="coupon-input"  placeholder="Nhập mã ưu đãi" required>

                        <button type="submit" class="btn-apply-coupon">
                            Áp dụng
                        </button>

                    </form>
                    <p><c:out value="${message}"/></p>
                </div>

                <div class="summary-total-row">
                    <span class="summary-total-label">Tổng cộng</span>
                    <span class="summary-total-value">${total}</span>
                </div>
                <p class="summary-vat">Đã bao gồm VAT</p>

                <button type="submit" class="btn-checkout"
                        form="checkoutForm"
                        formaction="${pageContext.request.contextPath}/checkout"
                        formnovalidate>Thanh toán</button>

                <p class="summary-note">
                    Thông tin của bạn được bảo mật.<br>
                    Hỗ trợ đổi size trong 30 ngày.
                </p>
            </aside>
        </main>
    </div>
    <script>
        const cartItems = document.querySelectorAll('.cart-item-checkbox');
        const subtotal = document.getElementById('cartSubtotal');
        const numberFormat = new Intl.NumberFormat('vi-VN');

        function updateSubtotal() {
            let total = 0;
            cartItems.forEach(item => {
                if (item.checked) {
                    total += Number(item.dataset.subtotal);
                }
            });
            subtotal.textContent = numberFormat.format(total) + 'đ';
        }

        cartItems.forEach(item => item.addEventListener('change', updateSubtotal));
        updateSubtotal();
    </script>

</body>

</html>
