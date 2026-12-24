<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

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

                <button type="submit" ${not empty requestScope.myReview ? 'disabled' : ''}>
                    ${empty requestScope.myReview ? 'Gửi đánh giá' : 'Lưu thay đổi'}
                </button>
                <button type="reset">${empty requestScope.myReview ? 'Nhập lại' : 'Hủy thay đổi'}</button>
            </form>

            <c:if test="${not empty requestScope.myReview}">
                <details>
                    <summary>Xóa đánh giá của tôi</summary>
                    <p>Bạn có muốn xóa đánh giá này không?</p>
                    <form method="post" action="${pageContext.request.contextPath}/review">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="reviewId" value="${requestScope.myReview.reviewId}">
                        <input type="hidden" name="productId" value="${product.productId}">
                        <button type="submit" disabled>Xác nhận xóa</button>
                    </form>
                </details>
            </c:if>
        </c:otherwise>
    </c:choose>

    <h3>Đánh giá từ khách hàng</h3>
    <c:forEach var="review" items="${requestScope.reviews}">
        <article>
            <hr>
            <h4><c:out value="${review.user.fullName}"/></h4>
            <p>Số sao: <c:out value="${review.rating}"/> / 5</p>
            <p>Ngày đánh giá: <c:out value="${review.createdAt}"/></p>
            <p><c:out value="${review.comment}"/></p>
            <c:if test="${sessionScope.userId == review.user.userId}">
                <p>Đánh giá của bạn — <a href="#review-form">Sửa / Xóa</a></p>
            </c:if>
        </article>
    </c:forEach>
</section>
