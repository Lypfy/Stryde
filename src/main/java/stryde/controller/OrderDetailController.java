package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.PaymentMethod;
import stryde.model.Order;
import stryde.service.OrderService;
import stryde.util.BankTransferUtil;

import java.io.IOException;
@WebServlet("/order-detail")
public class OrderDetailController extends HttpServlet {
    private final OrderService orderService = new OrderService();
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        String message = "Không tìm thấy đơn hàng!";
        Long orderId = null;
        try {
            orderId = Long.parseLong(request.getParameter("orderId"));
        } catch (NumberFormatException e) {
            message = "Mã đơn hàng không hợp lệ!";
        }
        Order order = orderService.getOrderByIdAndUserId(orderId, userId);
        if (order == null) {
            request.setAttribute("message", message);
            request.setAttribute("orders", orderService.getOrdersByUserId(userId));
            request.setAttribute("tab", "orders");
            request.getRequestDispatcher("/user.jsp").forward(request, response);
            return;
        }
        if (order.getPayment() != null
                && order.getPayment().getPaymentMethod() == PaymentMethod.BANK_TRANSFER) {
            request.setAttribute("bankName", BankTransferUtil.getBankName());
            request.setAttribute("bankAccountNo", BankTransferUtil.getAccountNo());
            request.setAttribute("bankAccountName", BankTransferUtil.getAccountName());
            request.setAttribute("transferContent", BankTransferUtil.buildTransferContent(order.getOrderId()));
            request.setAttribute("vietQrUrl", BankTransferUtil.buildQrUrl(order.getPayment().getAmount(), order.getOrderId()));
        }
        request.setAttribute("order", order);
        request.getRequestDispatcher("/order-detail.jsp").forward(request, response);
    }
}
