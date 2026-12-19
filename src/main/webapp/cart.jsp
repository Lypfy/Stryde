<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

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
                        <tr>
                            <td>
                                <div class="cart-product">
                                    <input type="checkbox" class="cart-item-checkbox" name="selectedItems" value="${item.lineItemsId}" form="checkoutForm">
                                    <img class="cart-product-img" src="assets/NikeAir.webp" alt="Nike Air Max 97">
                                    <div class="cart-product-info">
                                        <p id="cart-product-name-1" class="cart-product-name">Nike Air Max 97 nam FN6957-101</p>
                                        <p class="cart-product-variant">Trắng / Xám &middot; Size 40</p>
                                        <form action = "cart" method = "post">
                                            <input type = "hidden" name = "action" value = "remove">
                                            <input type = "hidden" name = "itemId" value = "1">
                                            <button type="submit" class="btn-remove">Xóa</button>
                                        </form>

                                    </div>
                                </div>
                            </td>
                            <td>
                                <form class="qty-control" action = "cart" method = "post">
                                    <input type = "hidden" name = "userId" value = "${Cart.userId}">

                                    <input type="hidden" name="lineItemId" value="${LineItem.lineItemsId}">

                                    <button type="submit" class="qty-btn" name="action" value="down">−</button>

                                    <span class="qty-value">${LineItem.quantity}</span>

                                    <input type="hidden" name="quantity"
                                           value="${LineItem.quantity}">

                                    <button type="submit" class="qty-btn" name="action" value="up">+</button>
                                </form>
                            </td>
                            <td class="cart-unit-price">3.347.400đ</td>
                            <td class="cart-subtotal">3.347.400đ</td>
                        </tr>
                    </tbody>
                </table>

                <a href="home.jsp" class="continue-shopping">&larr; Tiếp tục mua sắm</a>
            </div>

            <aside class="order-summary">
                <h2 class="summary-title">Tóm tắt đơn hàng</h2>

                <div class="summary-row">
                    <span>Tạm tính</span>
                    <strong>3.347.400đ</strong>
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

                        <form action="cart"  method="post">
                            <button type="submit"  name="action"  value="viewCoupons" class="btn-view-coupons">
                                Xem mã giảm giá
                            </button>
                        </form>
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
                                        <strong> <c:out value="${coupon.code}"/> </strong><br>
                                        <c:out value="${coupon.description}"/>
                                    </span>
                                    <form action = "cart" method = "post">
                                        <input type = "hidden" name = "action" value = "chooseCoupon">
                                        <button type="submit" class="btn-apply-coupon"
                                               name = "couponCode" value='${coupon.couponId}'>
                                            Chọn mã
                                        </button>
                                    </form>

                                </li>
                            </c:forEach>

                        </ul>

                    </dialog>

                    <form class="coupon-form"
                          action="cart"
                          method="post">

                        <input type="hidden" name="action" value="applyCoupon">

                        <input type="text" id="couponCode" name="couponCode" class="coupon-input" placeholder="Nhập mã ưu đãi" required>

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

                <button type="button" class="btn-checkout">Thanh toán</button>

                <p class="summary-note">
                    Thông tin của bạn được bảo mật.<br>
                    Hỗ trợ đổi size trong 30 ngày.
                </p>
            </aside>
        </main>
    </div>

<%--    <script>--%>
<%--        const couponPicker = document.getElementById('couponPicker');--%>
<%--        const couponCodeInput = document.getElementById('couponCode');--%>

<%--        document.getElementById('viewCoupons').addEventListener('click', () => {--%>
<%--            couponPicker.showModal();--%>
<%--        });--%>

<%--        couponPicker.addEventListener('click', (event) => {--%>
<%--            const couponButton = event.target.closest('button[data-coupon]');--%>
<%--            if (couponButton) {--%>
<%--                couponCodeInput.value = couponButton.dataset.coupon;--%>
<%--                couponPicker.close();--%>
<%--                couponCodeInput.focus();--%>
<%--            }--%>
<%--        });--%>
<%--    </script>--%>

</body>

</html>
