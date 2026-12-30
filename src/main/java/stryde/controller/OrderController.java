package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.dao.CouponDao;
import stryde.enums.PaymentMethod;
import stryde.model.Address;
import stryde.model.Coupon;
import stryde.model.LineItem;
import stryde.model.Order;
import stryde.service.AddressService;
import stryde.service.CartService;
import stryde.service.OrderService;
import stryde.util.BankTransferUtil;
import stryde.util.MailUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@WebServlet({"/orders", "/order-detail", "/checkout"})
public class OrderController extends HttpServlet {
    private final OrderService orderService = new OrderService();
    private final CouponDao couponDao = new CouponDao();
    private final AddressService addressService = new AddressService();
    private final CartService cartService = new CartService();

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
            Order order = orderService.getOrderByIdAndUserId(orderId, userId);
            if (order == null) {
                message = "Không tìm thấy đơn hàng!";
            } else {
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
                return;
            }
        }
        if ("/checkout".equals(request.getServletPath())) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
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
        if ("/checkout".equals(request.getServletPath())) {
//            Lấy danh sách Item
            Set<Long> uniqueIds = new LinkedHashSet<>();
            String[] rawItemIds = request.getParameterValues("selectedItems");
            if (rawItemIds != null) {
                for (String item : rawItemIds) {
                    try {
                        long id = Long.parseLong(item);
                        if (id > 0) uniqueIds.add(id);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            if ("buyNow".equals(action)) {
                try {
                    long variantId = Long.parseLong(request.getParameter("variantId"));
                    int quantity = Integer.parseInt(request.getParameter("quantity"));
                    if (cartService.addToCart(userId, variantId, quantity)) {
                        for (LineItem li : cartService.getListLineItem(userId)) {
                            if (li.getProductVariant().getVariantId().equals(variantId)) {
                                uniqueIds.add(li.getLineItemId());
                                break;
                            }
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            if (uniqueIds.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }
            List<Long> itemIds = new ArrayList<>(uniqueIds);
//            Đọc Coupon
            String couponCode = request.getParameter("couponCode");
            couponCode = (couponCode == null || couponCode.isBlank()) ? null : couponCode.trim();
            Coupon coupon = couponCode != null ? couponDao.findById(couponCode) : null;
            Long couponId = coupon != null ? coupon.getCouponId() : null;
//            Đặt đơn
            if ("createOrder".equals(action)) {
                Long addressId = null;
                PaymentMethod paymentMethod = null;
                try {
                    addressId = Long.parseLong(request.getParameter("addressId"));
                    paymentMethod = PaymentMethod.valueOf(request.getParameter("paymentMethod"));
                } catch (Exception ignored) {
                }
                String note = request.getParameter("note");
                if (couponCode != null && coupon == null) {
                    message = "Mã giảm giá không hợp lệ!";
                } else {
                    Order order = orderService.createOrder(userId, itemIds, addressId, couponId, paymentMethod, note);
                    if (order != null) {
                        try {
                            new MailUtil().sendOrderConfirm(order);
                        } catch (Exception e) {
                            System.out.print(e);
                        }
                        response.sendRedirect(request.getContextPath() + "/order-detail?orderId=" + order.getOrderId());
                        return;
                    }
                    message = "Đặt hàng không thành công!";
                }
            }
//            Hiện thị dữ liêu trang Checkout
            List<LineItem> items = new ArrayList<LineItem>();
            for (LineItem item : cartService.getListLineItem(userId)) {
                if (uniqueIds.contains(item.getLineItemId())) {
                    items.add(item);
                }
            }
            if (items.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }
            List<Address> addresses = addressService.getListAddresses(userId);
            BigDecimal subTotal = cartService.totalPrice(itemIds, userId, null);
            BigDecimal total = subTotal;
            if (couponCode != null && coupon == null) {
                message = "Mã giảm giá không hợp lệ!";
            } else if (couponId != null) {
                try {
                    total = cartService.totalPrice(itemIds, userId, couponId);
                } catch (Exception e) {
                    System.out.print(e);
                    message = "Mã giảm giá không hợp lệ!";
                }
            }
            request.setAttribute("items", items);
            request.setAttribute("addresses", addresses);
            request.setAttribute("subTotal", subTotal);
            request.setAttribute("couponCode", couponCode);
            request.setAttribute("total", total);
            request.setAttribute("selectedItems", itemIds);
            request.setAttribute("message", message);
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
            return;
        }
        //        Huỷ đơn
        if ("cancel".equals(action)) {
            Long orderId = null;
            try {
                orderId = Long.parseLong(request.getParameter("orderId"));
            } catch (Exception e) {
                System.out.print(e);
            }
            if (orderService.cancelOrder(orderId, userId)) {
                response.sendRedirect(request.getContextPath() + "/orders");
                return;
            }
            message = "Không thể huỷ đơn!";
        }
        List<Order> orders = orderService.getOrdersByUserId(userId);
        request.setAttribute("message", message);
        request.setAttribute("orders", orders);
        request.setAttribute("tab", "orders");
        request.getRequestDispatcher("/user.jsp").forward(request, response);
    }
}
