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
        <p role="alert"><c:out value="${message}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/checkout">
        <input type="hidden" name="action" value="createOrder">
        <input type="hidden" name="couponCode" value="<c:out value='${couponCode}'/>">
        <c:forEach var="id" items="${selectedItems}">
            <input type="hidden" name="selectedItems" value="${id}">
        </c:forEach>

        <section class="user-content">
            <h2>Sản phẩm</h2>
            <c:forEach var="item" items="${items}">
                <c:set var="variant" value="${item.productVariant}"/>
                <c:set var="product" value="${variant.product}"/>
                <c:set var="unitPrice" value="${product.basePrice + variant.priceAdjustment}"/>
                <article>
                    <h3><c:out value="${product.name}"/></h3>
                    <p>
                        <c:out value="${variant.color.name}"/> &middot;
                        Size <c:out value="${variant.size.sizeValue}"/> &middot;
                        SL: ${item.quantity}
                    </p>
                    <p>
                        <fmt:formatNumber value="${unitPrice * item.quantity}"
                                          type="currency" currencyCode="VND"/>
                    </p>
                </article>
            </c:forEach>
        </section>

        <section class="user-content">
            <h2>Địa chỉ giao hàng</h2>
            <c:choose>
                <c:when test="${empty addresses}">
                    <p>
                        Bạn chưa có địa chỉ giao hàng.
                        <a href="${pageContext.request.contextPath}/address">Thêm địa chỉ</a>
                    </p>
                </c:when>
                <c:otherwise>
                    <c:forEach var="addr" items="${addresses}" varStatus="st">
                        <label style="display:block; margin-bottom:8px;">
                            <input type="radio" name="addressId" value="${addr.addressId}" required
                                ${addr.isDefault or st.first ? 'checked' : ''}>
                            <c:out value="${addr.street}, ${addr.district}, ${addr.city}"/>
                            <c:if test="${addr.isDefault}"> (Mặc định)</c:if>
                        </label>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="user-content">
            <h2>Phương thức thanh toán</h2>
            <label style="display:block; margin-bottom:8px;">
                <input type="radio" name="paymentMethod" value="COD" checked required>
                Thanh toán khi nhận hàng (COD)
            </label>
            <label style="display:block; margin-bottom:8px;">
                <input type="radio" name="paymentMethod" value="BANK_TRANSFER" required>
                Chuyển khoản ngân hàng
            </label>
            <p>
                <small>
                    Nếu chọn chuyển khoản, vui lòng ghi rõ mã đơn hàng sau khi đặt.
                    Đơn hàng sẽ được xác nhận thanh toán sau khi Admin kiểm tra.
                </small>
            </p>
        </section>

        <section class="user-content">
            <h2>Ghi chú</h2>
            <textarea name="note" maxlength="255" rows="3"
                      placeholder="Ghi chú cho người giao hàng (không bắt buộc)"></textarea>
        </section>

        <section class="user-content">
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
                <div>
                    <dt>Tổng cộng</dt>
                    <dd><strong><fmt:formatNumber value="${total}" type="currency" currencyCode="VND"/></strong></dd>
                </div>
            </dl>
            <button type="submit" ${empty addresses ? 'disabled' : ''}>Đặt hàng</button>
        </section>
    </form>
</main>
</body>
</html>