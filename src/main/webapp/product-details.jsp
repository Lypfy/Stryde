
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${product.name}"/></title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/styles/product-detail.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/styles/product-review.css">
</head>

<body>

<%--<c:import url="/header.html" charEncoding="UTF-8"/>--%>

<main>
    <c:if test="${not empty requestScope.message}">
        <p role="status"><c:out value="${requestScope.message}"/></p>
    </c:if>

    <nav class="breadcrumb">
        <a href="home.jsp">Trang Chủ</a>
        <span>/</span>
        <a href="sneaker.jsp">Sneaker</a>
        <span>/</span>

        <a href="${pageContext.request.contextPath}/product?id=${product.productId}">
            <c:out value="${product.name}"/>
        </a>
    </nav>

    <section class="introduction">

        <img src="<c:out value='${productImage.imageUrl}'/>"
             alt="<c:out value='${product.name}'/>">

        <form id="product-purchase" class="addToCart"
              action="${pageContext.request.contextPath}/cart"
              method="post">

            <input type="hidden" name="action" value="addToCart">
            <input type="hidden" name="variantId">

            <input type="hidden" name="productId"
                   value="${product.productId}">

<%--            <template id="purchase-variants">--%>
<%--                <c:forEach var="variant" items="${productVariants}">--%>
<%--                    <c:if test="${variant.active}">--%>
<%--                        <span data-variant-id="${variant.variantId}"--%>
<%--                              data-color-id="${variant.color.colorId}"--%>
<%--                              data-size-id="${variant.size.sizeId}"--%>
<%--                              data-name="<c:out value='${product.name}'/>"--%>
<%--                              data-color="<c:out value='${variant.color.name}'/>"--%>
<%--                              data-size="<c:out value='${variant.size.sizeValue}'/>"--%>
<%--                              data-image="<c:out value='${variant.productImage.imageUrl}'/>"></span>--%>
<%--                    </c:if>--%>
<%--                </c:forEach>--%>
<%--            </template>--%>

            <p>Stryde essentials</p>

            <h1>
                <c:out value="${product.name}"/>
            </h1>

            <p>
                <fmt:formatNumber value="${product.basePrice}"
                                  pattern="#,##0"/> đ
            </p>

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
                <button class="add-cart" type="submit">Thêm vào giỏ hàng</button>
                <button class="buy-now" type="submit" id="buy-now">Mua ngay</button>
            </div>
            <p id="purchase-message" role="alert" hidden></p>

            <h3>Miễn phí giao hàng cho đơn từ 1.000.000đ</h3>

            <p>đổi size trong 30 ngày - thanh toán an toàn</p>

        </form>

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

<%--<c:import url="/footer.jsp" charEncoding="UTF-8"/>--%>

</body>
</html>
