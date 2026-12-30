<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Stryde - Trang chủ</title>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/home.css">
  </head>
  <body>
  <c:import url="header.jsp" charEncoding="UTF-8">
    <c:param name="activePage" value="home"/>
  </c:import>
    <main class="home-page">
      <c:if test="${not empty requestScope.message}">
        <p class="home-message" role="status"><c:out value="${requestScope.message}" /></p>
      </c:if>
      <section class="home-hero">
        <div class="hero-content">
          <span class="eyebrow">STRYDE ESSENTIALS / 2025</span>
          <h1>Nhẹ từng bước.<br />Chất mỗi ngày.</h1>
          <p class="hero-desc">
            Những đôi giày tối giản, êm nhẹ cho mọi hành trình hằng ngày.
          </p>
          <a href="#featured" class="btn-primary">Khám phá bộ sưu tập</a>
        </div>
        <div class="hero-media">
          <img
            src="assets/images/samba-adidas.webp"
            alt="Giày sneaker tối giản BƯỚC Essentials 2025"
          />
        </div>
      </section>

      <section class="home-categories">
        <div class="container">
          <h2 class="section-title">Đôi giày cho nhịp sống của bạn</h2>

          <div class="category-grid">
            <c:forEach var="cat" items="${homeCategories}">
              <c:url var="catUrl" value="/product">
                <c:param name="categoryId" value="${cat.categoryId}"/>
              </c:url>
              <a href="<c:out value='${catUrl}'/>" class="category-card">
                <div class="category-thumb">
                  <img
                    src="${pageContext.request.contextPath}/assets/images/samba-adidas.webp"
                    alt="<c:out value='${cat.name}'/>"
                    loading="lazy"
                  />
                </div>
                <h3 class="category-name"><c:out value="${cat.name}"/></h3>
                <p class="category-desc">
                  <c:out value="${not empty cat.description ? cat.description : 'Khám phá ngay'}"/>
                </p>
              </a>
            </c:forEach>
          </div>
        </div>
      </section>

      <section class="home-featured" id="featured">
        <div class="container">
          <div class="section-header">
            <h2 class="section-title">Được yêu thích nhất</h2>
            <a href="${pageContext.request.contextPath}/product" class="view-all-link">Xem tất cả sản phẩm &rarr;</a>
          </div>

          <div class="featured-grid">
            <c:forEach var="p" items="${featuredProducts}">
              <c:url var="detailUrl" value="/product-detail">
                <c:param name="productId" value="${p.productId}"/>
              </c:url>
              <c:set var="thumbUrl" value="${productThumbnails[p.productId]}"/>
              <c:if test="${empty thumbUrl}">
                <c:set var="thumbUrl" value="${pageContext.request.contextPath}/assets/images/samba-adidas.webp"/>
              </c:if>
              <article class="home-product-card">
                <a href="<c:out value='${detailUrl}'/>" class="home-product-link">
                  <div class="home-product-thumb">
                    <img
                      src="<c:out value='${thumbUrl}'/>"
                      alt="<c:out value='${p.name}'/>"
                      loading="lazy"
                    />
                  </div>
                  <h3 class="home-product-name"><c:out value="${p.name}"/></h3>
                  <p class="home-product-meta"><c:out value="${p.brand != null ? p.brand.name : 'Stryde'}"/></p>
                  <p class="home-product-price"><fmt:formatNumber value="${p.basePrice}" pattern="#,##0"/>đ</p>
                </a>
              </article>
            </c:forEach>
            <c:if test="${empty featuredProducts}">
              <p>Chưa có sản phẩm nào.</p>
            </c:if>
          </div>
        </div>
      </section>

      <section class="home-story">
        <div class="story-content">
          <span class="eyebrow">TỐI GIẢN ĐỂ BỀN LÂU</span>
          <h2>Đơn giản để<br />đi cùng bạn lâu hơn.</h2>
          <p class="story-desc">
            Thiết kế bền dáng, chất liệu chọn lọc. Một đôi giày, dễ dàng phối
            theo nhiều cách.
          </p>
          <a href="#" class="text-link">Tìm hiểu về Stryde &rarr;</a>
        </div>
        <div class="story-media">
          <img
            src="assets/images/samba-adidas.webp"
            alt="Thiết kế giày tối giản BƯỚC"
          />
        </div>
      </section>

      <section class="home-benefits">
        <div class="container">
          <div class="benefits-grid">
            <div class="benefit-item">
              <h3 class="benefit-title">Giao hàng miễn phí</h3>
              <p class="benefit-desc">Cho đơn hàng từ 1.000.000đ</p>
            </div>
            <div class="benefit-item">
              <h3 class="benefit-title">Đổi size trong 30 ngày</h3>
              <p class="benefit-desc">Dễ dàng tìm đôi giày vừa vặn</p>
            </div>
            <div class="benefit-item">
              <h3 class="benefit-title">Chất lượng đảm bảo</h3>
              <p class="benefit-desc">Chỉn chu trong từng chi tiết</p>
            </div>
          </div>
        </div>
      </section>
    </main>
  <c:import url="footer.jsp" charEncoding="UTF-8"/>
  </body>
</html>
