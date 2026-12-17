<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Giỏ hàng của bạn</title>
    <link rel="stylesheet" href="view/styles/cart.css">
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
                                    <img class="cart-product-img" src="assets/NikeAir.webp" alt="Nike Air Max 97">
                                    <div class="cart-product-info">
                                        <p class="cart-product-name">Nike Air Max 97 nam FN6957-101</p>
                                        <p class="cart-product-variant">Trắng / Xám &middot; Size 40</p>
                                        <form action = "cart" method = "post">
                                            <input type = "hidden" name = "action" value = "remove">
                                            <input type = "hidden" name = "itemId" value = "1">
                                            <button type="button" class="btn-remove">Xóa</button>
                                        </form>

                                    </div>
                                </div>
                            </td>
                            <td>
<<<<<<< HEAD:src/main/webapp/cart.jsp
                                <form class="qty-control" action = "cart" mathod = "post">
                                    <input type = "hidden" name = "userId" value = "${Cart.userId}">

                                    <input type="hidden" name="lineItemId" value="${LineItem.lineItemsId}">

                                    <button type="submit" class="qty-btn" name="action" value="down">−</button>

                                    <span class="qty-value">${LineItem.quantity}</span>

                                    <input type="hidden" name="quantity"
                                           value="${LineItem.quantity}">

                                    <button type="submit" class="qty-btn" name="action" value="up">+</button>
=======
                                <form class="qty-control" action="cart" method="post">
                                    <input type="hidden" name="itemId" value="1">

                                    <!-- Nút mặc định đứng đầu: bắt sự kiện nhấn Enter khi gõ trong ô input -->
                                    <button type="submit" name="action" value="update" hidden></button>

                                    <button type="submit" name="action" value="down" class="qty-btn">−</button>

                                    <input type="number"
                                           class="qty-value"
                                           name="quantity"
                                           value="${lineItem.quantity}"
                                           min="1">

                                    <button type="submit" name="action" value="up" class="qty-btn">+</button>
>>>>>>> 39687a35eaa110d934bc56304830cb47e71b088d:src/main/webapp/cart.html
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
                    <label for="couponCode" class="coupon-label">Mã ưu đãi</label>
                    <form class="coupon-form" action = "coupon" method = "post">
                        <input type="text" id="couponCode" class="coupon-input" placeholder="Nhập mã ưu đãi">
                        <input type="submit" name="applyCoupon" class="btn-apply-coupon" value="Áp dụng">
                    </form>
                </div>

                <div class="summary-total-row">
                    <span class="summary-total-label">Tổng cộng</span>
                    <span class="summary-total-value">3.347.400đ</span>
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
</body>

</html>