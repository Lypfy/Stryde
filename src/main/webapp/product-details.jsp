
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${product.name}"/></title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/product-detail.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/product-review.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
    <link rel="stylesheet"
          href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
</head>

<body>

<c:import url="/header.html" charEncoding="UTF-8"/>

<main>
    <c:if test="${not empty requestScope.message}">
        <p role="status"><c:out value="${requestScope.message}"/></p>
    </c:if>

    <nav class="breadcrumb">
        <a href="home.jsp">Trang Chủ</a>
        <span>/</span>
        <a href="sneaker.jsp">Sneaker</a>
        <span>/</span>

        <a href="${pageContext.request.contextPath}/product-detail?productId=${product.productId}">
            <c:out value="${product.name}"/>
        </a>
    </nav>

    <section class="introduction">

        <img id="main-product-image"
             src="<c:out value='${productImage.imageUrl}'/>"
             data-default-src="<c:out value='${productImage.imageUrl}'/>"
             alt="<c:out value='${product.name}'/>">

        <form id="product-purchase" class="addToCart"
              action="${pageContext.request.contextPath}/cart"
              method="post">

<%--            <input type="hidden" name="action" value="addToCart">--%>
            <input type="hidden" id="selected-variant-id" name="variantId" value="">

            <input type="hidden" name="productId"
                   value="${product.productId}">

            <template id="purchase-variants">
                <c:forEach var="variant" items="${productVariants}">
                    <c:if test="${variant.active}">
                        <c:set var="adj" value="${variant.priceAdjustment != null ? variant.priceAdjustment : 0}"/>
                        <c:set var="finalPrice" value="${product.basePrice + adj}"/>
                        <span data-variant-id="${variant.variantId}"
                              data-color-id="${variant.color.colorId}"
                              data-size-id="${variant.size.sizeId}"
                              data-price="${finalPrice}"
                              data-stock="${variant.stockQuantity}"
                              data-name="<c:out value='${product.name}'/>"
                              data-color="<c:out value='${variant.color.name}'/>"
                              data-size="<c:out value='${variant.size.sizeValue}'/>"
                              data-image="<c:out value='${variant.productImage != null ? variant.productImage.imageUrl : ""}'/>"></span>
                    </c:if>
                </c:forEach>
            </template>

            <p>Stryde essentials</p>

            <h1>
                <c:out value="${product.name}"/>
            </h1>

            <p id="variant-price" class="variant-price">
                <fmt:formatNumber value="${product.basePrice}"
                                  pattern="#,##0"/> đ
            </p>
            <p id="variant-stock" class="variant-stock">Vui lòng chọn màu sắc và size để xem tồn hàng.</p>

            <p>
                <c:out value="${product.description}"/>
            </p>

            <h3>Màu sắc:</h3>

            <div class="color-item">

                <c:forEach var="color" items="${colors}">

                    <label>
                        <input type="radio" name="color" value="${color.colorId}" required>

                        <span class="color" style="background-color: ${color.hexCode};" title="<c:out value='${color.name}'/>"></span>
                    </label>

                </c:forEach>

            </div>

            <div class="size1">
                <h3>Chọn size:</h3>
                <a href="size-guide.jsp" class="size-guide">
                    Hướng dẫn chọn size
                </a>
            </div>

            <div class="size-item">

                <c:forEach var="size" items="${sizes}">

                    <label>

                        <input type="radio" name="size" value="${size.sizeId}" required>

                        <span class="size">
                            <c:out value="${size.sizeValue}"/>
                        </span>

                    </label>

                </c:forEach>

            </div>

            <div class="quantity">
                <label for="product-quantity">Số lượng</label>
                <input id="product-quantity" type="number" name="quantity" value="1" min="1" max="99" required>
            </div>

            <div class="purchase-actions">
                <button class="add-cart" id="add-to-cart-btn" type="submit" name="action" value="addToCart" disabled>Thêm vào giỏ hàng</button>
                <button class="buy-now" type="submit" id="buy-now"
                        formaction="${pageContext.request.contextPath}/checkout"
                        name="action" value="buyNow" disabled>
                    Mua ngay
                </button>
            </div>
            <p id="purchase-message" role="alert" hidden></p>

            <h3>Miễn phí giao hàng cho đơn từ 1.000.000đ</h3>

            <p>đổi size trong 30 ngày - thanh toán an toàn</p>

        </form>

        <from action = "checkOut">

        </from>

    </section>

    <form id="buy-now-checkout" action="${pageContext.request.contextPath}/checkout" method="post" hidden>
        <input type="hidden" name="selectedItems">
    </form>

    <div class="product-story">
        <p class="product-story-caption">${product.name}· TRẮNG / XÁM</p>
        <div class="product-story-columns">
            <section class="product-story-description">
                <h2>Đơn giản, không đơn điệu.</h2>
                <p>
                    ${product.name} được thiết kế để trở thành đôi giày bạn luôn muốn mang theo.
                    Đường nét gọn gàng, tông màu trung tính và đệm lót êm ái giúp mỗi bước chân đều nhẹ nhàng.
                </p>
            </section>

            <section class="product-story-details">
                <h2>Chi tiết sản phẩm</h2>
                <p>
                    <strong>Phối đồ.</strong> Kết hợp giày với quần jeans và áo thun khi đi học hoặc dạo phố,
                    hoặc với quần chinos và áo sơ mi khi cần ăn mặc chỉn chu hơn.
                </p>
                <p>
                    <strong>Chọn size.</strong> Đo từ gót đến đầu ngón chân dài nhất
                    và đối chiếu với bảng hướng dẫn chọn size trên trang.
                </p>
                <p>
                    <strong>Bảo quản.</strong> Lau bụi bằng khăn mềm. Nếu giày bị ẩm,
                    để khô tự nhiên ở nơi thoáng mát, tránh ánh nắng trực tiếp.
                </p>
            </section>
        </div>

        <c:if test="${not empty product}">
            <jsp:include page="/product-review.jsp"/>
        </c:if>

        <h2 class="product-recommendations-title">Có thể bạn sẽ thích</h2>
    </div>

    <section class="display-product">

        <c:forEach var="item" items="${relatedProducts}">

            <c:url var="detailUrl" value="/product-details">
                <c:param name="productId" value="${item.productId}"/>
            </c:url>

            <article>

                <a href="${detailUrl}">

                    <c:if test="${not empty item.productVariants}">
                        <img src="<c:out value='${item.productVariants[0].productImage.imageUrl}'/>"
                             alt="<c:out value='${item.name}'/>">
                    </c:if>

                    <h3>
                        <c:out value="${item.name}"/>
                    </h3>

                    <p>
                        <fmt:formatNumber value="${item.basePrice}"
                                          pattern="#,##0"/> đ
                    </p>

                </a>

            </article>

        </c:forEach>

    </section>

</main>

<c:import url="/footer.jsp" charEncoding="UTF-8"/>

<script>
(function () {
    const tpl = document.getElementById('purchase-variants');
    if (!tpl) return;

    const variants = Array.from(tpl.content.querySelectorAll('span')).map(el => ({
        variantId: el.dataset.variantId,
        colorId: el.dataset.colorId,
        sizeId: el.dataset.sizeId,
        price: Number(el.dataset.price),
        stock: Number(el.dataset.stock),
        color: el.dataset.color,
        size: el.dataset.size,
        image: el.dataset.image
    }));

    const colorInputs = Array.from(document.querySelectorAll('input[name="color"]'));
    const sizeInputs = Array.from(document.querySelectorAll('input[name="size"]'));
    const variantIdInput = document.getElementById('selected-variant-id');
    const mainImage = document.getElementById('main-product-image');
    const priceEl = document.getElementById('variant-price');
    const stockEl = document.getElementById('variant-stock');
    const qtyInput = document.getElementById('product-quantity');
    const addCartBtn = document.getElementById('add-to-cart-btn');
    const buyNowBtn = document.getElementById('buy-now');
    const msgEl = document.getElementById('purchase-message');
    const form = document.getElementById('product-purchase');
    const formatter = new Intl.NumberFormat('vi-VN');

    function getSelected(inputs) {
        const checked = inputs.find(i => i.checked && !i.disabled);
        return checked ? checked.value : null;
    }

    function setButtonsEnabled(enabled) {
        if (addCartBtn) addCartBtn.disabled = !enabled;
        if (buyNowBtn) buyNowBtn.disabled = !enabled;
    }

    function updateAvailableSizes(colorId) {
        if (!colorId) {
            sizeInputs.forEach(s => { s.disabled = false; });
            return;
        }
        const validSizeIds = new Set(
            variants.filter(v => v.colorId === colorId).map(v => v.sizeId)
        );
        sizeInputs.forEach(s => {
            const allowed = validSizeIds.has(s.value);
            s.disabled = !allowed;
            if (!allowed && s.checked) {
                s.checked = false;
            }
        });
    }

    function updateUI() {
        const colorId = getSelected(colorInputs);
        updateAvailableSizes(colorId);
        const sizeId = getSelected(sizeInputs);

        if (msgEl) {
            msgEl.hidden = true;
            msgEl.textContent = '';
        }

        if (colorId && mainImage) {
            const byColor = variants.find(v => v.colorId === colorId && v.image);
            mainImage.src = byColor ? byColor.image : (mainImage.dataset.defaultSrc || mainImage.src);
        }

        if (!colorId || !sizeId) {
            variantIdInput.value = '';
            stockEl.textContent = 'Vui lòng chọn màu sắc và size để xem tồn hàng.';
            stockEl.className = 'variant-stock';
            setButtonsEnabled(false);
            return;
        }

        const match = variants.find(v => v.colorId === colorId && v.sizeId === sizeId);
        if (!match) {
            variantIdInput.value = '';
            stockEl.textContent = 'Tổ hợp màu và size này không khả dụng.';
            stockEl.className = 'variant-stock out-of-stock';
            setButtonsEnabled(false);
            return;
        }

        variantIdInput.value = match.variantId;
        priceEl.textContent = formatter.format(match.price) + ' đ';
        if (match.image && mainImage) {
            mainImage.src = match.image;
        }

        if (match.stock > 0) {
            stockEl.textContent = 'Còn ' + match.stock + ' sản phẩm';
            stockEl.className = 'variant-stock in-stock';
            qtyInput.disabled = false;
            qtyInput.max = String(match.stock);
            if (Number(qtyInput.value) > match.stock) {
                qtyInput.value = String(match.stock);
            }
            if (Number(qtyInput.value) < 1) {
                qtyInput.value = '1';
            }
            setButtonsEnabled(true);
        } else {
            stockEl.textContent = 'Hết hàng';
            stockEl.className = 'variant-stock out-of-stock';
            qtyInput.disabled = true;
            setButtonsEnabled(false);
        }
    }

    colorInputs.forEach(i => i.addEventListener('change', updateUI));
    sizeInputs.forEach(i => i.addEventListener('change', updateUI));

    form.addEventListener('submit', function (e) {
        if (!variantIdInput.value) {
            e.preventDefault();
            if (msgEl) {
                msgEl.textContent = 'Vui lòng chọn màu sắc và size hợp lệ trước khi mua.';
                msgEl.hidden = false;
            }
        }
    });

    updateUI();
})();
</script>
</body>
</html>
