<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Stryde - Sản phẩm</title>
    <link rel="stylesheet"
          href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/product.css">
</head>
<body>

<c:import url="header.jsp" charEncoding="UTF-8">
    <c:param name="activePage" value="product"/>
</c:import>

<main class="product-page">
    <div class="container">
        <!-- Breadcrumb & Tiêu đề trang -->
        <nav class="breadcrumb" aria-label="Breadcrumb">
            <a href="home.jsp">Trang chủ</a>
            <span>/</span>
            <span class="current">Sản phẩm</span>
        </nav>

        <div class="page-header">
            <h1>Tất cả sản phẩm</h1>
            <p>Tìm đôi giày phù hợp với nhịp sống của bạn.</p>
        </div>

        <!-- Thanh tìm kiếm -->
        <form action="product" method="get" class="search-bar-form">
            <input type="text" name="keyword" placeholder="Tìm theo tên hoặc mã giày" aria-label="Tìm theo tên hoặc mã giày">
            <button type="submit" class="btn-search">Tìm kiếm</button>
        </form>

        <!-- Bố cục 2 cột: Bộ lọc + Danh sách sản phẩm -->
        <div class="catalog-layout">
            <!-- Cột trái: Bộ lọc -->
            <aside class="filter-sidebar">
                <form action="product" method="get" id="filterForm">
                    <h2 class="filter-heading">Bộ lọc</h2>

                    <!-- Nhóm 1: Danh mục -->
                    <div class="filter-group">
                        <h3>Danh mục</h3>
                        <label class="filter-option">
                            <input type="radio" name="category" value="all" checked>
                            <span>Tất cả</span>
                        </label>
                        <label class="filter-option">
                            <input type="radio" name="category" value="sneaker">
                            <span>Sneaker</span>
                        </label>
                        <label class="filter-option">
                            <input type="radio" name="category" value="running">
                            <span>Chạy bộ</span>
                        </label>
                        <label class="filter-option">
                            <input type="radio" name="category" value="lifestyle">
                            <span>Lifestyle</span>
                        </label>
                    </div>

                    <!-- Nhóm 2: Thương hiệu -->
                    <div class="filter-group">
                        <h3>Thương hiệu</h3>

                        <c:forEach var="brand" items="${brands}">
                            <label class="filter-option">
                                <input type="checkbox"
                                       name="brandId"
                                       value="${brand.brandId}"
                                    ${selectedBrandIds.contains(brand.brandId) ? 'checked' : ''}>

                                <span><c:out value="${brand.name}"/></span>
                            </label>
                        </c:forEach>

                        <c:if test="${empty brands}">
                            <p>Chưa có thương hiệu.</p>
                        </c:if>
                    </div>

                    <!-- Nhóm 3: Khoảng giá -->
                    <div class="filter-group">
                        <h3>Khoảng giá</h3>
                        <label class="filter-option">
                            <input type="radio" name="price" value="all" checked>
                            <span>Tất cả mức giá</span>
                        </label>
                        <label class="filter-option">
                            <input type="radio" name="price" value="under-1m">
                            <span>Dưới 1.000.000đ</span>
                        </label>
                        <label class="filter-option">
                            <input type="radio" name="price" value="1m-2m">
                            <span>1.000.000đ - 2.000.000đ</span>
                        </label>
                        <label class="filter-option">
                            <input type="radio" name="price" value="over-2m">
                            <span>Trên 2.000.000đ</span>
                        </label>
                    </div>

                    <button type="reset" class="btn-reset-filter">Đặt lại bộ lọc</button>
                </form>
            </aside>

            <!-- Cột phải: Lưới sản phẩm -->
            <section class="product-section">
                <div class="catalog-toolbar">
                    <span class="product-count">6 sản phẩm</span>
                    <div class="sort-control">
                        <label for="sortSelect">Sắp xếp:</label>
                        <select id="sortSelect" name="sort">
                            <option value="newest" selected>Mới nhất</option>
                            <option value="price-asc">Giá: Thấp đến cao</option>
                            <option value="price-desc">Giá: Cao đến thấp</option>
                        </select>
                    </div>
                </div>

                <div class="product-grid">
                    <!-- Sản phẩm 1 -->
                    <article class="product-card">
                        <a href="#" class="product-image-wrap">
                            <img src="https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3" alt="BƯỚC Court 01">
                        </a>
                        <h3 class="product-title"><a href="#">BƯỚC Court 01</a></h3>
                        <p class="product-meta">Trắng &middot; Nam</p>
                        <p class="product-price">1.290.000đ</p>
                    </article>

                    <!-- Sản phẩm 2 -->
                    <article class="product-card">
                        <a href="#" class="product-image-wrap">
                            <img src="https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3" alt="BƯỚC Runner 02">
                        </a>
                        <h3 class="product-title"><a href="#">BƯỚC Runner 02</a></h3>
                        <p class="product-meta">Đen &middot; Nam</p>
                        <p class="product-price">1.590.000đ</p>
                    </article>

                    <!-- Sản phẩm 3 -->
                    <article class="product-card">
                        <a href="#" class="product-image-wrap">
                            <img src="https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3" alt="BƯỚC Retro 03">
                        </a>
                        <h3 class="product-title"><a href="#">BƯỚC Retro 03</a></h3>
                        <p class="product-meta">Be &middot; Unisex</p>
                        <p class="product-price">1.390.000đ</p>
                    </article>

                    <!-- Sản phẩm 4 -->
                    <article class="product-card">
                        <a href="#" class="product-image-wrap">
                            <img src="https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3" alt="BƯỚC Motion 04">
                        </a>
                        <h3 class="product-title"><a href="#">BƯỚC Motion 04</a></h3>
                        <p class="product-meta">Xám &middot; Unisex</p>
                        <p class="product-price">1.790.000đ</p>
                    </article>

                    <!-- Sản phẩm 5 -->
                    <article class="product-card">
                        <a href="#" class="product-image-wrap">
                            <img src="https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3" alt="BƯỚC Court 01">
                        </a>
                        <h3 class="product-title"><a href="#">BƯỚC Court 01</a></h3>
                        <p class="product-meta">Trắng &middot; Nữ</p>
                        <p class="product-price">1.290.000đ</p>
                    </article>

                    <!-- Sản phẩm 6 -->
                    <article class="product-card">
                        <a href="#" class="product-image-wrap">
                            <img src="https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3" alt="BƯỚC Runner 02">
                        </a>
                        <h3 class="product-title"><a href="#">BƯỚC Runner 02</a></h3>
                        <p class="product-meta">Đen &middot; Nữ</p>
                        <p class="product-price">1.590.000đ</p>
                    </article>
                </div>

                <p class="pagination-summary">Bạn đang xem 6 / 6 sản phẩm</p>
            </section>
        </div>
    </div>
</main>

<c:import url="footer.jsp" charEncoding="UTF-8"/>
</body>
</html>