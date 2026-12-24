package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.OrderStatus;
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
            Order order = orderService.getOrderById(orderId);
            if (order != null && order.getStatus() != OrderStatus.CANCELLED
                    && order.getPayment() != null &&
                    order.getPayment().getPaymentDate() == null && paymentService.confirmPayment(order.getPayment().getPaymentId())) {
                response.sendRedirect(request.getContextPath() + "/admin/orders?action=detail&orderId=" + orderId);
                return;
            } else {
                message = "Không thể xác nhận thanh toán!";
            }
        }
        request.setAttribute("error", message);
        request.setAttribute("orders", orderService.getAllOrders());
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
        request.setAttribute("error", message);
        request.setAttribute("orders", orderService.getAllOrders());
        request.getRequestDispatcher("/admin/order-manage.jsp").forward(request, response);
    }
}
