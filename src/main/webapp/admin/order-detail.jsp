<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Stryde - Chi tiết đơn hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>

<header>
    <a href="${pageContext.request.contextPath}/admin.jsp">
        STRYDE <small>ADMIN</small>
    </a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
</header>

<div>
    <admin:adminSidebar activePage="orders" />

    <main>
        <h1>Chi tiết đơn hàng #${order.orderId}</h1>

        <a class="order-back-link" href="${pageContext.request.contextPath}/admin/orders">
            ← Quay lại danh sách đơn hàng
        </a>

        <fmt:setLocale value="vi_VN"/>

        <%-- Hiển thị thông báo lỗi từ Controller --%>
        <c:if test="${not empty error}">
            <p role="alert">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <div class="order-admin-grid">
            <section class="order-admin-card">
                <h2>Thông tin khách hàng</h2>
                <dl class="order-admin-details">
                    <div>
                        <dt>Họ tên</dt>
                        <dd><c:out value="${order.user.fullName}" default="—"/></dd>
                    </div>
                    <div>
                        <dt>Số điện thoại</dt>
                        <dd><c:out value="${order.user.phone}" default="—"/></dd>
                    </div>
                    <div>
                        <dt>Email</dt>
                        <dd><c:out value="${order.user.email}" default="—"/></dd>
                    </div>
                    <div>
                        <dt>Địa chỉ giao hàng</dt>
                        <dd><c:out value="${order.shippingAddress}" default="—"/></dd>
                    </div>
                    <div>
                        <dt>Ghi chú</dt>
                        <dd><c:out value="${order.note}" default="Không có"/></dd>
                    </div>
                </dl>
            </section>

            <section class="order-admin-card">
                <h2>Thông tin thanh toán</h2>
                <dl class="order-admin-details">
                    <div>
                        <dt>Phương thức thanh toán</dt>
                        <dd>
                            <c:choose>
                                <c:when test="${order.payment.paymentMethod == 'COD'}">
                                    Thanh toán khi nhận hàng
                                </c:when>
                                <c:when test="${order.payment.paymentMethod == 'BANK_TRANSFER'}">
                                    Chuyển khoản ngân hàng
                                </c:when>
                                <c:otherwise>Chưa xác định</c:otherwise>
                            </c:choose>
                        </dd>
                    </div>
                    <c:if test="${order.payment != null && order.payment.paymentMethod == 'BANK_TRANSFER'}">
                        <div>
                            <dt>Nội dung chuyển khoản</dt>
                            <dd><strong>STRYDE${order.orderId}</strong></dd>
                        </div>
                    </c:if>
                    <div>
                        <dt>Số tiền thanh toán</dt>
                        <dd>
                            <strong>
                                <c:choose>
                                    <c:when test="${order.payment.amount != null}">
                                        <fmt:formatNumber value="${order.payment.amount}"
                                                          type="currency"
                                                          currencyCode="VND"/>
                                    </c:when>
                                    <c:otherwise>Chưa có thông tin</c:otherwise>
                                </c:choose>
                            </strong>
                        </dd>
                    </div>
                    <div>
                        <dt>Trạng thái thanh toán</dt>
                        <dd>
                            <c:choose>
                                <c:when test="${order.payment.paymentDate != null}"><span class="order-status order-status--delivered">Đã thanh toán</span></c:when>
                                <c:otherwise><span class="order-status order-status--pending">Chưa thanh toán</span></c:otherwise>
                            </c:choose>
                        </dd>
                    </div>
                </dl>

                <c:if test="${order.payment != null
                    && order.payment.paymentDate == null
                    && order.status != 'CANCELLED'}">
                    <form class="order-admin-action-form" method="post" action="${pageContext.request.contextPath}/admin/orders">
                        <input type="hidden" name="action" value="confirmPayment">
                        <input type="hidden" name="orderId" value="${order.orderId}">
                        <button type="submit">Xác nhận đã thanh toán</button>
                    </form>
                </c:if>
            </section>
        </div>

        <section class="order-admin-card">
            <h2>Danh sách sản phẩm</h2>

            <div role="region" aria-label="Sản phẩm trong đơn" tabindex="0">
                <table>
                    <thead>
                    <tr>
                        <th>STT</th>
                        <th>Tên sản phẩm</th>
                        <th>Màu sắc</th>
                        <th>Kích cỡ</th>
                        <th>Số lượng</th>
                    </tr>
                    </thead>

                    <tbody>
                    <c:forEach var="item" items="${order.lineItems}" varStatus="st">
                        <tr>
                            <td>${st.count}</td>

                            <td>
                                <c:out value="${item.productVariant.product.name}"/>
                            </td>

                            <td>
                                <c:out value="${item.productVariant.color.name}"/>
                            </td>

                            <td>
                                <c:out value="${item.productVariant.size.sizeValue}"/>
                            </td>

                            <td>${item.quantity}</td>
                        </tr>
                    </c:forEach>

                    <c:if test="${empty order.lineItems}">
                        <tr>
                            <td colspan="5">Chưa có sản phẩm trong đơn hàng.</td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </section>

        <section class="order-admin-card">
            <h2>Trạng thái đơn hàng</h2>

            <dl class="order-admin-details">
                <div>
                    <dt>Trạng thái hiện tại</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${order.status == 'PENDING'}"><span class="order-status order-status--pending">Chờ xác nhận</span></c:when>
                            <c:when test="${order.status == 'CONFIRMED'}"><span class="order-status order-status--confirmed">Đã xác nhận</span></c:when>
                            <c:when test="${order.status == 'SHIPPING'}"><span class="order-status order-status--shipping">Đang giao hàng</span></c:when>
                            <c:when test="${order.status == 'DELIVERED'}"><span class="order-status order-status--delivered">Đã giao hàng</span></c:when>
                            <c:when test="${order.status == 'CANCELLED'}"><span class="order-status order-status--cancelled">Đã hủy</span></c:when>
                            <c:otherwise><span class="order-status">Không xác định</span></c:otherwise>
                        </c:choose>
                    </dd>
                </div>
            </dl>

            <%-- Chỉ hiển thị thao tác phù hợp với trạng thái hiện tại --%>
            <c:if test="${order.status == 'PENDING'
                        || order.status == 'CONFIRMED'
                        || order.status == 'SHIPPING'}">

                <c:choose>
                    <c:when test="${order.status == 'PENDING'
                                    && order.payment != null
                                    && order.payment.paymentMethod == 'BANK_TRANSFER'
                                    && order.payment.paymentDate == null}">
                        <p class="order-admin-notice">Vui lòng xác nhận đã thanh toán trước khi xác nhận đơn hàng.</p>
                    </c:when>
                    <c:otherwise>
                        <form class="order-admin-action-form"
                              method="post"
                              action="${pageContext.request.contextPath}/admin/orders">

                            <input type="hidden" name="action" value="updateStatus">
                            <input type="hidden" name="orderId" value="${order.orderId}">

                            <c:choose>
                                <c:when test="${order.status == 'PENDING'}">
                                    <button type="submit" name="status" value="CONFIRMED">
                                        Xác nhận đơn hàng
                                    </button>
                                </c:when>

                                <c:when test="${order.status == 'CONFIRMED'}">
                                    <button type="submit" name="status" value="SHIPPING">
                                        Bắt đầu giao hàng
                                    </button>
                                </c:when>

                                <c:when test="${order.status == 'SHIPPING'}">
                                    <button type="submit" name="status" value="DELIVERED">
                                        Xác nhận đã giao hàng
                                    </button>
                                </c:when>
                            </c:choose>

                        </form>
                    </c:otherwise>
                </c:choose>
            </c:if>
        </section>
    </main>
</div>

<footer>STRYDE ADMIN · Chi tiết đơn hàng</footer>

</body>
</html>