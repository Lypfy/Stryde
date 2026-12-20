package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.OrderStatus;
import stryde.enums.UserRole;
import stryde.model.Order;
import stryde.model.User;
import stryde.service.OrderService;
import stryde.service.UserService;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/orders")
public class AdminOrderController extends HttpServlet {
    private final OrderService orderService =  new OrderService();
    private final UserService userService =  new UserService();
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (!userService.isAdmin(userId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = request.getParameter("action");
        if ("updateStatus".equals(action)) {
            updateOrderStatus(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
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
        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            showOrderList(request, response);
        } else if (action.equals("detail")) {
            showOrderDetail(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
    // Kiểm tra Admin
//    private boolean isAdmin(HttpServletRequest request) {
//        HttpSession session = request.getSession(false);
//        if (session == null || session.getAttribute("userId") == null) {
//            return false;
//        }
//        Long userId = (Long) session.getAttribute("userId");
//        User user = userService.getUserById(userId);
//        return user != null
//                && user.isActive()
//                && user.getRole() == UserRole.ADMIN;
//    }
    // Hiển thị danh sách Order
    private void showOrderList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Order> orders = orderService.getAllOrders();
        request.setAttribute("orders", orders);
        request.getRequestDispatcher("/admin/order-manage.jsp").forward(request, response);
    }
//    Hiện thị chi tiết Order
    private void showOrderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Long orderId = Long.parseLong(request.getParameter("orderId"));
            if (orderId <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            Order order = orderService.getOrderById(orderId);
            HttpSession session = request.getSession(false);
            String error = (String) session.getAttribute("orderError");
            if (error != null) {
                request.setAttribute("error", error);
                session.removeAttribute("orderError");
            }
            request.setAttribute("order", order);
            request.getRequestDispatcher("/admin/order-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
//    Cập nhật trang thái đơn hàng
    private void updateOrderStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long orderId = null;
        try {
            orderId = Long.parseLong(request.getParameter("orderId"));
            String status = request.getParameter("status");
            if (orderId <= 0 || status == null || status.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            OrderStatus newStatus = OrderStatus.valueOf(status);
            orderService.updateOrderStatus(orderId, newStatus);
        } catch (IllegalStateException e) {
            request.getSession().setAttribute("orderError", e.getMessage());

        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        response.sendRedirect(request.getContextPath()
                + "/admin/orders?action=detail&orderId=" + orderId);
    }
}
