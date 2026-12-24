
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><c:out value="${product.name}"/></title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/styles/product-detail.css">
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

        <form class="addToCart"
              action="${pageContext.request.contextPath}/cart"
              method="post">

            <input type="hidden" name="action" value="addToCart">

            <input type="hidden" name="productId"
                   value="${product.productId}">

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

                <p>Số Lượng:</p>

                <input type="number" name="quantity" value="1" min="1" max="99" required>

            </div>

            <input class="add-cart" type="submit" name="addToCart" value="Thêm vào giỏ hàng">

            <h3>Miễn phí giao hàng cho đơn từ 1.000.000đ</h3>

            <p>đổi size trong 30 ngày - thanh toán an toàn</p>

        </form>

    </section>

    <section class="introduction2">

        <div class="design">

            <h1>
<%--                <c:out value="${product.designTitle}"/>--%>
            </h1>

            <p>
<%--                <c:out value="${product.designDescription}"/>--%>
            </p>

        </div>

        <div class="information">

            <h3>Chi tiết sản phẩm</h3>

<%--            <ul>--%>

<%--                <c:forEach var="detail" items="${productDetails}">--%>

<%--                    <li>--%>
<%--                        <c:out value="${detail}"/>--%>
<%--                    </li>--%>

<%--                </c:forEach>--%>

<%--            </ul>--%>

        </div>

    </section>

    <c:if test="${not empty product}">
        <jsp:include page="/product-review.jsp"/>
    </c:if>

    <h2>Có thể bạn thích</h2>

    <section class="display-product">

<%--        <c:forEach var="item" items="${relatedProducts}">--%>

<%--            <c:url var="detailUrl" value="/product">--%>
<%--                <c:param name="id" value="${item.productId}"/>--%>
<%--            </c:url>--%>

<%--            <article>--%>

<%--                <a href="${detailUrl}">--%>

<%--                    <img src="<c:out value='${item.imageUrl}'/>"--%>
<%--                         alt="<c:out value='${item.productName}'/>">--%>

<%--                    <h3>--%>
<%--                        <c:out value="${item.productName}"/>--%>
<%--                    </h3>--%>

<%--                    <p>--%>
<%--                        <fmt:formatNumber value="${item.basePrice}"--%>
<%--                                          pattern="#,##0"/> đ--%>
<%--                    </p>--%>

<%--                </a>--%>

<%--            </article>--%>

<%--        </c:forEach>--%>

    </section>

</main>

<%--<c:import url="/footer.jsp" charEncoding="UTF-8"/>--%>

</body>
</html>
