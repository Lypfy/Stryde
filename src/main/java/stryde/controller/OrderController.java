package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.model.Order;
import stryde.service.OrderService;

import java.io.IOException;
import java.util.List;

@WebServlet({"/orders", "/order-detail"})
public class OrderController extends HttpServlet {
    private final OrderService orderService = new OrderService();

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
//        Kiểm tra Customer
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
//        Lấy chi tiết đơn hàng
        String message = "";
        if ("/order-detail".equals(request.getServletPath())) {
            Long orderId = null;
            try {
                orderId = Long.parseLong(request.getParameter("orderId"));
            } catch (Exception e) {
                System.out.print(e);
            }
            if (orderId == null || orderId <= 0) {
                message = "Mã đơn hàng không hợp lệ!";
            } else {
                Order order = orderService.getOrderByIdAndUserId(orderId, userId);
                if (order == null) {
                    message = "Không tìm thấy đơn hàng!";
                } else {
                    request.setAttribute("order", order);
                    request.getRequestDispatcher("/order-detail.jsp").forward(request, response);
                    return;
                }
            }
        }
//        Lấy danh sách đơn hàng
        List<Order> orders = orderService.getOrdersByUserId(userId);
        request.setAttribute("message", message);
        request.setAttribute("orders", orders);
        request.setAttribute("tab", "orders");
        request.getRequestDispatcher("/user.jsp").forward(request, response);
    }
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        String message = "";
        String action = request.getParameter("action");
//        Huỷ đơn
        if ("cancel".equals(action)) {
            Long orderId = null;
            try {
                orderId = Long.parseLong(request.getParameter("orderId"));
            } catch (Exception e) {
                System.out.print(e);
            }
            if (orderId == null || orderId <= 0) {
                message = "Mã đơn hàng không hợp lệ!";
            } else if (orderService.cancelOrder(orderId, userId)) {
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            } else {
                message = "Không thể huỷ đơn!";
            }
        }
        List<Order> orders = orderService.getOrdersByUserId(userId);
        request.setAttribute("message", message);
        request.setAttribute("orders", orders);
        request.setAttribute("tab", "orders");
        request.getRequestDispatcher("/user.jsp").forward(request, response);
    }
}
