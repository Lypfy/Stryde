<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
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
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/product.css?v=2">
</head>
<body>

<c:import url="header.jsp" charEncoding="UTF-8">
    <c:param name="activePage" value="product"/>
</c:import>

<main class="product-page">
    <div class="container">
        <!-- Breadcrumb & Tiêu đề trang -->
        <nav class="breadcrumb" aria-label="Breadcrumb">
            <a href="${pageContext.request.contextPath}/home.jsp">Trang chủ</a>
            <span>/</span>
            <span class="current">Sản phẩm</span>
        </nav>

        <div class="page-header">
            <h1>Tất cả sản phẩm</h1>
            <p>Tìm đôi giày phù hợp với nhịp sống của bạn.</p>
        </div>

        <c:if test="${not empty requestScope.message}">
            <p class="product-message" role="status"><c:out value="${requestScope.message}"/></p>
        </c:if>

        <!-- Thanh tìm kiếm (giữ nguyên bộ lọc & sắp xếp hiện tại) -->
        <form action="${pageContext.request.contextPath}/product" method="get" class="search-bar-form">
            <input type="text" name="keyword" value="<c:out value='${keyword}'/>"
                   placeholder="Tìm theo tên sản phẩm" aria-label="Tìm theo tên sản phẩm">
            <c:if test="${not empty selectedCategoryId}">
                <input type="hidden" name="categoryId" value="${selectedCategoryId}">
            </c:if>
            <c:forEach var="bid" items="${selectedBrandIds}">
                <input type="hidden" name="brandId" value="${bid}">
            </c:forEach>
            <c:forEach var="cid" items="${selectedColorIds}">
                <input type="hidden" name="colorId" value="${cid}">
            </c:forEach>
            <c:if test="${not empty selectedPrice and selectedPrice ne 'all'}">
                <input type="hidden" name="price" value="<c:out value='${selectedPrice}'/>">
            </c:if>
            <c:if test="${not empty minPrice}">
                <input type="hidden" name="minPrice" value="<c:out value='${minPrice}'/>">
            </c:if>
            <c:if test="${not empty maxPrice}">
                <input type="hidden" name="maxPrice" value="<c:out value='${maxPrice}'/>">
            </c:if>
            <c:if test="${not empty selectedSort and selectedSort ne 'newest'}">
                <input type="hidden" name="sort" value="<c:out value='${selectedSort}'/>">
            </c:if>
            <button type="submit" class="btn-search">Tìm kiếm</button>
        </form>

        <!-- Bố cục 2 cột: Bộ lọc + Danh sách sản phẩm -->
        <div class="catalog-layout">
            <!-- Cột trái: Bộ lọc -->
            <aside class="filter-sidebar">
                <form action="${pageContext.request.contextPath}/product" method="get" id="filterForm">
                    <h2 class="filter-heading">Bộ lọc</h2>
                    <c:if test="${not empty keyword}">
                        <input type="hidden" name="keyword" value="<c:out value='${keyword}'/>">
                    </c:if>

                    <!-- Nhóm 1: Danh mục (dropdown radio chọn 1, từ CustomerCategoryLoader) -->
                    <c:set var="selectedCategoryLabel" value="Tất cả"/>
                    <c:forEach var="cat" items="${categories}">
                        <c:if test="${selectedCategoryId eq cat.categoryId}">
                            <c:set var="selectedCategoryLabel" value="${cat.name}"/>
                        </c:if>
                    </c:forEach>
                    <div class="filter-group">
                        <details class="filter-dropdown" <c:if test="${not empty selectedCategoryId}">open</c:if>>
                            <summary class="filter-dropdown-trigger">
                                <span>
                                    Danh mục<c:if test="${not empty selectedCategoryId}">: <c:out value="${selectedCategoryLabel}"/></c:if>
                                </span>
                                <span class="material-symbols-outlined filter-chevron" aria-hidden="true">expand_more</span>
                            </summary>
                            <div class="filter-dropdown-panel filter-scroll-list">
                                <label class="filter-option">
                                    <input type="radio" name="categoryId" value=""
                                           ${empty selectedCategoryId ? 'checked' : ''}>
                                    <span>Tất cả danh mục</span>
                                </label>
                                <c:forEach var="cat" items="${categories}">
                                    <label class="filter-option">
                                        <input type="radio" name="categoryId" value="${cat.categoryId}"
                                               ${selectedCategoryId eq cat.categoryId ? 'checked' : ''}>
                                        <span><c:out value="${cat.name}"/></span>
                                    </label>
                                </c:forEach>
                                <c:if test="${empty categories}">
                                    <p class="filter-empty-note">Chưa có danh mục.</p>
                                </c:if>
                            </div>
                        </details>
                    </div>

                    <!-- Nhóm 2: Thương hiệu (dropdown checkbox chọn nhiều) -->
                    <div class="filter-group">
                        <details class="filter-dropdown" <c:if test="${not empty selectedBrandIds}">open</c:if>>
                            <summary class="filter-dropdown-trigger">
                                <span>
                                    Thương hiệu<c:if test="${not empty selectedBrandIds}"> (${selectedBrandIds.size()})</c:if>
                                </span>
                                <span class="material-symbols-outlined filter-chevron" aria-hidden="true">expand_more</span>
                            </summary>
                            <div class="filter-dropdown-panel filter-scroll-list">
                                <c:forEach var="brand" items="${brands}">
                                    <label class="filter-option">
                                        <input type="checkbox" name="brandId" value="${brand.brandId}"
                                               ${selectedBrandIds.contains(brand.brandId) ? 'checked' : ''}>
                                        <span><c:out value="${brand.name}"/></span>
                                    </label>
                                </c:forEach>
                                <c:if test="${empty brands}">
                                    <p class="filter-empty-note">Chưa có thương hiệu.</p>
                                </c:if>
                            </div>
                        </details>
                    </div>

                    <!-- Nhóm 3: Màu sắc (dropdown checkbox chọn nhiều, mở rộng) -->
                    <div class="filter-group">
                        <details class="filter-dropdown" <c:if test="${not empty selectedColorIds}">open</c:if>>
                            <summary class="filter-dropdown-trigger">
                                <span>
                                    Màu sắc<c:if test="${not empty selectedColorIds}"> (${selectedColorIds.size()})</c:if>
                                </span>
                                <span class="material-symbols-outlined filter-chevron" aria-hidden="true">expand_more</span>
                            </summary>
                            <div class="filter-dropdown-panel filter-scroll-list">
                                <c:forEach var="color" items="${colors}">
                                    <label class="filter-option">
                                        <input type="checkbox" name="colorId" value="${color.colorId}"
                                               ${selectedColorIds.contains(color.colorId) ? 'checked' : ''}>
                                        <span class="color-filter-dot"
                                              style="background-color: <c:out value='${color.hexCode}'/>;"></span>
                                        <span><c:out value="${color.name}"/></span>
                                    </label>
                                </c:forEach>
                                <c:if test="${empty colors}">
                                    <p class="filter-empty-note">Chưa có màu sắc.</p>
                                </c:if>
                            </div>
                        </details>
                    </div>

                    <!-- Nhóm 4: Khoảng giá (chọn nhanh hoặc tự nhập min/max) -->
                    <c:set var="hasCustomPrice" value="${not empty minPrice or not empty maxPrice}"/>
                    <c:set var="selectedPriceLabel" value=""/>
                    <c:choose>
                        <c:when test="${hasCustomPrice}"><c:set var="selectedPriceLabel" value="Tùy chỉnh"/></c:when>
                        <c:when test="${selectedPrice eq 'under-1m'}"><c:set var="selectedPriceLabel" value="Dưới 1tr"/></c:when>
                        <c:when test="${selectedPrice eq '1m-2m'}"><c:set var="selectedPriceLabel" value="1tr - 2tr"/></c:when>
                        <c:when test="${selectedPrice eq 'over-2m'}"><c:set var="selectedPriceLabel" value="Trên 2tr"/></c:when>
                    </c:choose>
                    <div class="filter-group">
                        <details class="filter-dropdown" <c:if test="${not empty selectedPriceLabel}">open</c:if>>
                            <summary class="filter-dropdown-trigger">
                                <span>
                                    Khoảng giá<c:if test="${not empty selectedPriceLabel}">: ${selectedPriceLabel}</c:if>
                                </span>
                                <span class="material-symbols-outlined filter-chevron" aria-hidden="true">expand_more</span>
                            </summary>
                            <div class="filter-dropdown-panel">
                                <label class="filter-option">
                                    <input type="radio" name="price" value="all"
                                           ${not hasCustomPrice and (empty selectedPrice or selectedPrice eq 'all') ? 'checked' : ''}
                                           onchange="clearCustomPrice()">
                                    <span>Tất cả mức giá</span>
                                </label>
                                <label class="filter-option">
                                    <input type="radio" name="price" value="under-1m"
                                           ${not hasCustomPrice and selectedPrice eq 'under-1m' ? 'checked' : ''}
                                           onchange="clearCustomPrice()">
                                    <span>Dưới 1.000.000đ</span>
                                </label>
                                <label class="filter-option">
                                    <input type="radio" name="price" value="1m-2m"
                                           ${not hasCustomPrice and selectedPrice eq '1m-2m' ? 'checked' : ''}
                                           onchange="clearCustomPrice()">
                                    <span>1.000.000đ - 2.000.000đ</span>
                                </label>
                                <label class="filter-option">
                                    <input type="radio" name="price" value="over-2m"
                                           ${not hasCustomPrice and selectedPrice eq 'over-2m' ? 'checked' : ''}
                                           onchange="clearCustomPrice()">
                                    <span>Trên 2.000.000đ</span>
                                </label>

                                <div class="price-custom-range">
                                    <p class="price-custom-label">Tự nhập khoảng giá (VNĐ)</p>
                                    <div class="price-custom-inputs">
                                        <input id="minPriceInput" type="number" name="minPrice" min="0" step="10000"
                                               placeholder="Giá từ (vd: 500000)" aria-label="Giá tối thiểu"
                                               value="<c:out value='${minPrice}'/>">
                                        <input id="maxPriceInput" type="number" name="maxPrice" min="0" step="10000"
                                               placeholder="Giá đến (vd: 2000000)" aria-label="Giá tối đa"
                                               value="<c:out value='${maxPrice}'/>">
                                    </div>
                                </div>
                            </div>
                        </details>
                    </div>

                    <div class="filter-actions">
                        <button type="submit" class="btn-apply-filter">Áp dụng bộ lọc</button>
                        <a href="${pageContext.request.contextPath}/product" class="btn-reset-filter">Đặt lại bộ lọc</a>
                    </div>
                </form>
            </aside>

            <!-- Cột phải: Lưới sản phẩm -->
            <section class="product-section">
                <div class="catalog-toolbar">
                    <span class="product-count">${totalItems} sản phẩm</span>
                    <div class="sort-control">
                        <label for="sortSelect">Sắp xếp:</label>
                        <select id="sortSelect" name="sort" form="filterForm" onchange="this.form.submit()">
                            <option value="newest" ${empty selectedSort or selectedSort eq 'newest' ? 'selected' : ''}>Mới nhất</option>
                            <option value="price-asc" ${selectedSort eq 'price-asc' ? 'selected' : ''}>Giá: Thấp đến cao</option>
                            <option value="price-desc" ${selectedSort eq 'price-desc' ? 'selected' : ''}>Giá: Cao đến thấp</option>
                        </select>
                    </div>
                </div>

                <c:if test="${productLoadFailed}">
                    <p class="product-message" role="alert">Không thể tải danh sách sản phẩm. Vui lòng thử lại.</p>
                </c:if>

                <div class="product-grid">
                    <c:forEach var="p" items="${products}">
                        <c:url var="detailUrl" value="/product-detail">
                            <c:param name="productId" value="${p.productId}"/>
                        </c:url>
                        <c:set var="thumbUrl" value="${productThumbnails[p.productId]}"/>
                        <c:if test="${empty thumbUrl}">
                            <c:set var="thumbUrl" value="${pageContext.request.contextPath}/assets/images/samba-adidas.webp"/>
                        </c:if>
                        <article class="product-card">
                            <a href="<c:out value='${detailUrl}'/>" class="product-image-wrap">
                                <img src="<c:out value='${thumbUrl}'/>" alt="<c:out value='${p.name}'/>" loading="lazy">
                            </a>
                            <h3 class="product-title">
                                <a href="<c:out value='${detailUrl}'/>"><c:out value="${p.name}"/></a>
                            </h3>
                            <p class="product-meta"><c:out value="${p.brand != null ? p.brand.name : 'Stryde'}"/></p>
                            <p class="product-price"><fmt:formatNumber value="${p.basePrice}" pattern="#,##0"/>đ</p>
                        </article>
                    </c:forEach>
                </div>

                <c:if test="${empty products and not productLoadFailed}">
                    <p class="product-empty">Không tìm thấy sản phẩm phù hợp.</p>
                </c:if>

                <p class="pagination-summary">
                    Bạn đang xem ${products.size()} / ${totalItems} sản phẩm (Trang ${currentPage} / ${totalPages})
                </p>

                <c:if test="${totalPages > 1}">
                    <nav class="pagination-nav" aria-label="Phân trang sản phẩm">
                        <c:if test="${currentPage > 1}">
                            <c:url var="prevUrl" value="/product">
                                <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                                <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}"/></c:if>
                                <c:forEach var="bid" items="${selectedBrandIds}"><c:param name="brandId" value="${bid}"/></c:forEach>
                                <c:forEach var="cid" items="${selectedColorIds}"><c:param name="colorId" value="${cid}"/></c:forEach>
                                <c:if test="${selectedPrice ne 'all'}"><c:param name="price" value="${selectedPrice}"/></c:if>
                                <c:if test="${not empty minPrice}"><c:param name="minPrice" value="${minPrice}"/></c:if>
                                <c:if test="${not empty maxPrice}"><c:param name="maxPrice" value="${maxPrice}"/></c:if>
                                <c:if test="${selectedSort ne 'newest'}"><c:param name="sort" value="${selectedSort}"/></c:if>
                                <c:param name="page" value="${currentPage - 1}"/>
                            </c:url>
                            <a href="<c:out value='${prevUrl}'/>" class="page-link">&laquo; Trước</a>
                        </c:if>

                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <c:url var="pageUrl" value="/product">
                                <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                                <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}"/></c:if>
                                <c:forEach var="bid" items="${selectedBrandIds}"><c:param name="brandId" value="${bid}"/></c:forEach>
                                <c:forEach var="cid" items="${selectedColorIds}"><c:param name="colorId" value="${cid}"/></c:forEach>
                                <c:if test="${selectedPrice ne 'all'}"><c:param name="price" value="${selectedPrice}"/></c:if>
                                <c:if test="${not empty minPrice}"><c:param name="minPrice" value="${minPrice}"/></c:if>
                                <c:if test="${not empty maxPrice}"><c:param name="maxPrice" value="${maxPrice}"/></c:if>
                                <c:if test="${selectedSort ne 'newest'}"><c:param name="sort" value="${selectedSort}"/></c:if>
                                <c:param name="page" value="${i}"/>
                            </c:url>
                            <a href="<c:out value='${pageUrl}'/>"
                               class="${i eq currentPage ? 'page-link active' : 'page-link'}"
                               <c:if test="${i eq currentPage}">aria-current="page"</c:if>>${i}</a>
                        </c:forEach>

                        <c:if test="${currentPage < totalPages}">
                            <c:url var="nextUrl" value="/product">
                                <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                                <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}"/></c:if>
                                <c:forEach var="bid" items="${selectedBrandIds}"><c:param name="brandId" value="${bid}"/></c:forEach>
                                <c:forEach var="cid" items="${selectedColorIds}"><c:param name="colorId" value="${cid}"/></c:forEach>
                                <c:if test="${selectedPrice ne 'all'}"><c:param name="price" value="${selectedPrice}"/></c:if>
                                <c:if test="${not empty minPrice}"><c:param name="minPrice" value="${minPrice}"/></c:if>
                                <c:if test="${not empty maxPrice}"><c:param name="maxPrice" value="${maxPrice}"/></c:if>
                                <c:if test="${selectedSort ne 'newest'}"><c:param name="sort" value="${selectedSort}"/></c:if>
                                <c:param name="page" value="${currentPage + 1}"/>
                            </c:url>
                            <a href="<c:out value='${nextUrl}'/>" class="page-link">Sau &raquo;</a>
                        </c:if>
                    </nav>
                </c:if>
            </section>
        </div>
    </div>
</main>

<c:import url="footer.jsp" charEncoding="UTF-8"/>
<script>
    function clearCustomPrice() {
        const minInput = document.getElementById('minPriceInput');
        const maxInput = document.getElementById('maxPriceInput');
        if (minInput) minInput.value = '';
        if (maxInput) maxInput.value = '';
    }
</script>
</body>
</html>
