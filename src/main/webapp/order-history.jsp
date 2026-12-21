<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<fmt:setLocale value="vi_VN"/>

<h2>Đơn hàng của tôi</h2>

<c:choose>
    <c:when test="${empty orders}">
        <p>Bạn chưa có đơn hàng nào.</p>
    </c:when>

    <c:otherwise>
        <table class="order-table">
            <thead>
            <tr>
                <th scope="col">Mã đơn</th>
                <th scope="col">Tổng tiền</th>
                <th scope="col">Thanh toán</th>
                <th scope="col">Trạng thái</th>
            </tr>
            </thead>

            <tbody>
            <c:forEach var="order" items="${orders}">
                <tr>
                    <td>#${order.orderId}</td>

                    <td>
                        <c:choose>
                            <c:when test="${order.payment.amount != null}">
                                <fmt:formatNumber value="${order.payment.amount}"
                                                  type="currency"
                                                  currencyCode="VND"/>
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
                            <c:when test="${order.status == 'PENDING'}">
                                Chờ xác nhận
                            </c:when>
                            <c:when test="${order.status == 'CONFIRMED'}">
                                Đã xác nhận
                            </c:when>
                            <c:when test="${order.status == 'SHIPPING'}">
                                Đang giao hàng
                            </c:when>
                            <c:when test="${order.status == 'DELIVERED'}">
                                Đã giao hàng
                            </c:when>
                            <c:when test="${order.status == 'CANCELLED'}">
                                Đã hủy
                            </c:when>
                            <c:otherwise>Không xác định</c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>