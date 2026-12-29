<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<fmt:setLocale value="vi_VN"/>

<h2>Đơn hàng của tôi</h2>

<c:if test="${not empty requestScope.message}">
    <p class="order-alert" role="alert"><c:out value="${requestScope.message}"/></p>
</c:if>

<c:choose>
    <c:when test="${empty requestScope.orders}">
        <p class="order-empty">Bạn chưa có đơn hàng nào.</p>
    </c:when>

    <c:otherwise>
        <div class="order-table-wrap">
            <table class="order-table">
                <thead>
                <tr>
                    <th scope="col">Mã đơn</th>
                    <th scope="col">Tổng tiền</th>
                    <th scope="col">Thanh toán</th>
                    <th scope="col">Trạng thái</th>
                    <th scope="col">Thao tác</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="order" items="${requestScope.orders}">
                    <tr>
                        <th scope="row">#${order.orderId}</th>

                        <td class="order-amount">
                            <c:choose>
                                <c:when test="${order.payment.amount != null}">
                                    <fmt:formatNumber value="${order.payment.amount}"
                                                      type="currency" currencyCode="VND"/>
                                </c:when>
                                <c:otherwise>—</c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${order.payment.paymentMethod == 'COD'}">
                                    COD
                                </c:when>
                                <c:when test="${order.payment.paymentMethod == 'BANK_TRANSFER'}">
                                    Chuyển khoản
                                </c:when>
                                <c:otherwise>—</c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${order.status == 'PENDING'}"><span class="order-status order-status--pending">Chờ xác nhận</span></c:when>
                                <c:when test="${order.status == 'CONFIRMED'}"><span class="order-status order-status--confirmed">Đã xác nhận</span></c:when>
                                <c:when test="${order.status == 'SHIPPING'}"><span class="order-status order-status--shipping">Đang giao hàng</span></c:when>
                                <c:when test="${order.status == 'DELIVERED'}"><span class="order-status order-status--delivered">Đã giao hàng</span></c:when>
                                <c:when test="${order.status == 'CANCELLED'}"><span class="order-status order-status--cancelled">Đã hủy</span></c:when>
                                <c:otherwise><span class="order-status">Không xác định</span></c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <div class="order-actions">
                                <a class="order-link"
                                   href="${pageContext.request.contextPath}/order-detail?orderId=${order.orderId}"
                                   aria-label="Xem chi tiết đơn hàng #${order.orderId}">
                                    Xem chi tiết
                                </a>
                                <c:if test="${order.status == 'PENDING'}">
                                    <form method="post" action="${pageContext.request.contextPath}/orders">
                                        <input type="hidden" name="action" value="cancel">
                                        <input type="hidden" name="orderId" value="${order.orderId}">
                                        <button type="submit" class="btn-outline-danger">Hủy đơn</button>
                                    </form>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:otherwise>
</c:choose>