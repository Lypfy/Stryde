package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.OrderStatus;
import stryde.enums.PaymentMethod;
import stryde.model.Order;
import stryde.service.OrderService;
import stryde.service.PaymentService;
import stryde.service.UserService;

import java.io.IOException;

@WebServlet("/admin/orders")
public class AdminOrderController extends HttpServlet {
    private final OrderService orderService = new OrderService();
    private final UserService userService = new UserService();
    private final PaymentService paymentService = new PaymentService();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (!userService.isAdmin(userId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String message = "Thao tác không hợp lệ.";
        if ("updateStatus".equals(request.getParameter("action"))) {
            Long orderId = null;
            OrderStatus status = null;
            try {
                orderId = Long.parseLong(request.getParameter("orderId"));
                status = OrderStatus.valueOf(request.getParameter("status"));
            } catch (Exception e) {
                System.out.print(e);
            }
            if (orderService.updateOrderStatus(orderId, status)) {
                response.sendRedirect(request.getContextPath() + "/admin/orders");
                return;
            } else {
                message = "Không thể cập nhật trạng thái đơn hàng.";
            }
        } else if ("confirmPayment".equals(request.getParameter("action"))) {
            Long orderId = null;
            try {
                orderId = Long.parseLong(request.getParameter("orderId"));
            } catch (Exception e) {
                System.out.print(e);
            }
            if (paymentService.confirmPaymentByOrderId(orderId)) {
                response.sendRedirect(request.getContextPath() + "/admin/orders?action=detail&orderId=" + orderId);
                return;
            }else {
                message = "Không thể xác nhận thanh toán!";
            }
        }
        request.setAttribute("error", message);
        request.setAttribute("orders", orderService.getFilteredOrder(null, null, null, null));
        request.getRequestDispatcher("/admin/order-manage.jsp").forward(request, response);
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (!userService.isAdmin(userId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String message = null;
        String action = request.getParameter("action");
        if ("detail".equals(action)) {
            Long orderId = null;
            try {
                orderId = Long.parseLong(request.getParameter("orderId"));
            } catch (Exception e) {
                System.out.print(e);
            }
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                message = "Không tìm thấy đơn hàng.";
            } else {
                request.setAttribute("order", order);
                request.getRequestDispatcher("/admin/order-detail.jsp").forward(request, response);
                return;
            }
        } else if (action != null && !action.isBlank()) {
            message = "Thao tác không hợp lệ.";
        }
        String keyword = request.getParameter("keyword");
        String statusParam = request.getParameter("status");
        String paymentMethodParam = request.getParameter("paymentMethod");
        String paymentStatusParam = request.getParameter("paymentStatus");
        OrderStatus status = null;
        if (statusParam != null && !statusParam.isBlank()) {
            try {
                status = OrderStatus.valueOf(statusParam.trim().toUpperCase());
            } catch (Exception e) {
                System.out.print(e);
            }
        }
        PaymentMethod paymentMethod = null;
        if (paymentMethodParam != null && !paymentMethodParam.isBlank()) {
            try {
                paymentMethod = PaymentMethod.valueOf(paymentMethodParam.trim().toUpperCase());
            }  catch (Exception e) {
                System.out.print(e);
            }
        }
        String paymentStatus = null;
        if (paymentStatusParam != null) {
            String upper =  paymentStatusParam.trim().toUpperCase();
            if ("PAID".equals(upper) || "UNPAID".equals(upper)) {
                paymentStatus = upper;
            }
        }
        boolean hasFilter = (keyword != null && !keyword.isBlank())
                || status != null
                || paymentMethod != null
                || paymentStatus != null;

        request.setAttribute("error", message);
        request.setAttribute("orders", orderService.getFilteredOrder(keyword, status, paymentMethod, paymentStatus));
        request.setAttribute("keyword", keyword == null ? "" : keyword.trim());
        request.setAttribute("selectedStatus", status == null ? "" : status.name());
        request.setAttribute("selectedPaymentMethod", paymentMethod == null ? "" : paymentMethod.name());
        request.setAttribute("selectedPaymentStatus", paymentStatus == null ? "" : paymentStatus);
        request.setAttribute("hasFilter", hasFilter);
        request.getRequestDispatcher("/admin/order-manage.jsp").forward(request, response);
    }
}
