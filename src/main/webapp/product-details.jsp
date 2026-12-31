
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

<c:import url="/header.jsp" charEncoding="UTF-8"/>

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
             src="<c:out value='${displayImage}'/>"
             alt="<c:out value='${product.name}'/>">

        <form id="product-purchase" class="addToCart"
              action="${pageContext.request.contextPath}/cart"
              method="post">

            <input type="hidden" id="selected-variant-id" name="variantId"
                   value="${selectedVariant != null ? selectedVariant.variantId : ''}">

            <input type="hidden" name="productId"
                   value="${product.productId}">

            <p>Stryde essentials</p>

            <h1>
                <c:out value="${product.name}"/>
            </h1>

            <p id="variant-price" class="variant-price">
                <fmt:formatNumber value="${displayPrice}"
                                  pattern="#,##0"/> đ
            </p>
            <c:choose>
                <c:when test="${selectedVariant == null}">
                    <p id="variant-stock" class="variant-stock">Vui lòng chọn màu sắc và size để xem tồn hàng.</p>
                </c:when>
                <c:when test="${selectedVariant.stockQuantity > 0}">
                    <p id="variant-stock" class="variant-stock in-stock">Còn ${selectedVariant.stockQuantity} sản phẩm</p>
                </c:when>
                <c:otherwise>
                    <p id="variant-stock" class="variant-stock out-of-stock">Hết hàng</p>
                </c:otherwise>
            </c:choose>

            <p>
                <c:out value="${product.description}"/>
            </p>

            <h3>Màu sắc:</h3>

            <div class="color-item">

                <c:forEach var="color" items="${colors}">
                    <c:url var="colorUrl" value="/product-detail">
                        <c:param name="productId" value="${product.productId}"/>
                        <c:param name="colorId" value="${color.colorId}"/>
                        <c:if test="${not empty selectedSizeId}">
                            <c:param name="sizeId" value="${selectedSizeId}"/>
                        </c:if>
                    </c:url>
                    <a href="<c:out value='${colorUrl}'/>"
                       class="color ${selectedColorId eq color.colorId ? 'selected' : ''}"
                       style="background-color: ${color.hexCode};"
                       title="<c:out value='${color.name}'/>"
                       aria-label="<c:out value='${color.name}'/>"></a>
                </c:forEach>

            </div>

            <div class="size1">
                <h3>Chọn size:</h3>
                <a href="${pageContext.request.contextPath}/size-guide.jsp" class="size-guide">
                    Hướng dẫn chọn size
                </a>
            </div>

            <div class="size-item">

                <c:forEach var="size" items="${sizes}">
                    <c:set var="sizeAllowed" value="${empty selectedColorId or validSizeIds.contains(size.sizeId)}"/>
                    <c:choose>
                        <c:when test="${sizeAllowed}">
                            <c:url var="sizeUrl" value="/product-detail">
                                <c:param name="productId" value="${product.productId}"/>
                                <c:if test="${not empty selectedColorId}">
                                    <c:param name="colorId" value="${selectedColorId}"/>
                                </c:if>
                                <c:param name="sizeId" value="${size.sizeId}"/>
                            </c:url>
                            <a href="<c:out value='${sizeUrl}'/>"
                               class="size ${selectedSizeId eq size.sizeId ? 'selected' : ''}">
                                <c:out value="${size.sizeValue}"/>
                            </a>
                        </c:when>
                        <c:otherwise>
                            <span class="size disabled" aria-disabled="true">
                                <c:out value="${size.sizeValue}"/>
                            </span>
                        </c:otherwise>
                    </c:choose>
                </c:forEach>

            </div>

            <div class="quantity">
                <label for="product-quantity">Số lượng</label>
                <input id="product-quantity" type="number" name="quantity" value="1"
                       min="1" max="${canBuy ? selectedVariant.stockQuantity : 1}"
                       ${canBuy ? '' : 'disabled'} required>
            </div>

            <div class="purchase-actions">
                <button class="add-cart" id="add-to-cart-btn" type="submit" name="action" value="addToCart"
                        ${canBuy ? '' : 'disabled'}>Thêm vào giỏ hàng</button>
                <button class="buy-now" type="submit" id="buy-now"
                        formaction="${pageContext.request.contextPath}/checkout"
                        name="action" value="buyNow" ${canBuy ? '' : 'disabled'}>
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
</body>
</html>
