<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<section id="reviews">
    <h2>Đánh giá sản phẩm</h2>

    <c:choose>
        <c:when test="${not empty requestScope.reviews}">
            <p>
                Điểm trung bình:
                <fmt:formatNumber value="${requestScope.averageRating}" maxFractionDigits="1"/> / 5
            </p>
            <p>Số đánh giá: <c:out value="${requestScope.reviews.size()}"/></p>
        </c:when>
        <c:otherwise>
            <p>Chưa có đánh giá cho sản phẩm này.</p>
        </c:otherwise>
    </c:choose>

    <h3 id="review-form">Đánh giá của bạn</h3>
    <c:choose>
        <c:when test="${empty sessionScope.userId}">
            <p>
                <a href="${pageContext.request.contextPath}/login.jsp">Đăng nhập</a>
                để đánh giá sản phẩm.
            </p>
        </c:when>
        <c:otherwise>
            <c:if test="${not empty requestScope.myReview}">
                <p>Bạn đã đánh giá sản phẩm này.</p>
                <c:if test="${not requestScope.myReview.visible}">
                    <p>Đánh giá của bạn đang được ẩn.</p>
                </c:if>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/review">
                <input type="hidden" name="action"
                       value="${empty requestScope.myReview ? 'insert' : 'update'}">
                <input type="hidden" name="productId" value="${product.productId}">
                <c:if test="${not empty requestScope.myReview}">
                    <input type="hidden" name="reviewId" value="${requestScope.myReview.reviewId}">
                </c:if>

                <fieldset>
                    <legend>Chọn số sao</legend>
                    <c:forEach var="star" begin="1" end="5">
                        <label>
                            <input type="radio" name="rating" value="${star}" required
                                   ${requestScope.myReview.rating == star ? 'checked' : ''}>
                            ${star} sao
                        </label>
                    </c:forEach>
                </fieldset>

                <p>
                    <label for="review-comment">Nội dung đánh giá</label><br>
                    <textarea id="review-comment" name="comment" rows="5" cols="50"
                              placeholder="Chia sẻ cảm nhận về sản phẩm..."><c:out value="${requestScope.myReview.comment}"/></textarea>
                </p>

                <button type="submit">
                    ${empty requestScope.myReview ? 'Gửi đánh giá' : 'Lưu thay đổi'}
                </button>
                <button type="reset">${empty requestScope.myReview ? 'Nhập lại' : 'Hủy thay đổi'}</button>
            </form>

        </c:otherwise>
    </c:choose>

    <h3>Đánh giá từ khách hàng</h3>
    <c:forEach var="review" items="${requestScope.reviews}">
        <article>
            <hr>
            <h4><c:out value="${review.user.fullName}"/></h4>
            <p>Số sao: <c:out value="${review.rating}"/> / 5</p>
            <p class="review-date">
                Ngày đánh giá:
                <c:if test="${not empty review.createdAt}">
                    <fmt:parseDate value="${fn:substring(review.createdAt, 0, 16)}"
                                   pattern="yyyy-MM-dd'T'HH:mm" var="reviewDate"/>
                    <time datetime="<c:out value='${review.createdAt}'/>"><fmt:formatDate value="${reviewDate}" pattern="dd/MM/yyyy HH:mm"/></time>
                </c:if>
            </p>
            <p class="review-comment"><c:out value="${review.comment}"/></p>
            <c:if test="${sessionScope.userId == review.user.userId}">
                <div class="review-actions">
                    <a class="review-edit" href="#review-form">Sửa</a>
                    <form method="post" action="${pageContext.request.contextPath}/review"
                          onsubmit="return confirm('Bạn có muốn xóa đánh giá này không?');">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="reviewId" value="${review.reviewId}">
                        <input type="hidden" name="productId" value="${product.productId}">
                        <button class="review-delete" type="submit">Xóa</button>
                    </form>
                </div>
            </c:if>
        </article>
    </c:forEach>
</section>
