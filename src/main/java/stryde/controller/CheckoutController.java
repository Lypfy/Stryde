package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.dao.CouponDao;
import stryde.dao.CouponOfUserDao;
import stryde.enums.PaymentMethod;
import stryde.model.*;
import stryde.service.*;
import stryde.util.MailUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@WebServlet("/checkout")
public class CheckoutController extends HttpServlet {
    private final OrderService orderService =  new OrderService();
    private final CouponDao couponDao = new CouponDao();
    private final AddressService addressService = new AddressService();
    private final CartService cartService = new CartService();
    private final CouponService couponService = new CouponService();
    private final ProductVariantService productVariantService = new ProductVariantService();
    @Override
    public void doGet (HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
//        Ktra Customer
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/cart");
    }
    @Override
    public void doPost (HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        //        Ktra Customer
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        String message = "";
        String action = request.getParameter("action");
//        Lấy ds Item
        Set<Long> uniqueIds = new LinkedHashSet<>();
        String[] rawItemIds =  request.getParameterValues("selectedItems");
        if (rawItemIds != null) {
            for (String itemId : rawItemIds) {
                try {
                    Long id = Long.parseLong(itemId);
                    if (id > 0) uniqueIds.add(id);
                } catch (NumberFormatException ignored) {}
            }
        }
        if ("buyNow".equals(action)) {
            try {
                long variantId = Long.parseLong(request.getParameter("variantId"));
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                if (cartService.addToCart(userId, variantId, quantity)) {
                    for (LineItem lineItem : cartService.getListLineItem(userId)) {
                        if (lineItem.getProductVariant().getVariantId().equals(variantId)) {
                            uniqueIds.add(lineItem.getLineItemId());
                            break;
                        }
                    }
                }
            } catch (NumberFormatException ignored) {}
        }else if(action.equals("viewCoupons")){
            List<CouponOfUser> coupons = couponService.listCoupon(userId);

            if (coupons == null) {
                coupons = List.of();
            }

            request.setAttribute("coupons", coupons);
            request.setAttribute("showCoupons", true);

            if (coupons.isEmpty()) {
                message = "Bạn chưa có mã giảm giá";
            }

        }

        if (uniqueIds.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }
        String couponCode = "chooseCoupon".equals(action)
                ? request.getParameter("chosenCouponCode")
                : request.getParameter("couponCode");
        List<Long> itemIds = new ArrayList<>(uniqueIds);
        couponCode = (couponCode == null || couponCode.isBlank()) ? null : couponCode.trim();
        Coupon coupon = couponCode != null ? couponDao.findById(couponCode) : null;
        Long couponId = null;
        boolean invalidCoupon = couponCode != null && coupon == null;
        if (invalidCoupon) {
            message = "Mã giảm giá không hợp lệ!";
        } else if (coupon != null){
            couponId = coupon.getCouponId();
        }
        if ("createOrder".equals(action)) {
            Long addressId = null;
            PaymentMethod paymentMethod = null;
            try {
                addressId = Long.parseLong(request.getParameter("addressId"));
                paymentMethod = PaymentMethod.valueOf(request.getParameter("paymentMethod"));
            } catch (IllegalArgumentException | NullPointerException e) {
                message = "Địa chỉ hoặc phương thức thanh toán không hợp lệ!";
            }
            String note = request.getParameter("note");
            if (!invalidCoupon && addressId != null && paymentMethod != null) {
                Order order = orderService.createOrder(userId, itemIds, addressId, couponId, paymentMethod, note);
                if (order != null) {
                    try {
                        new MailUtil().sendOrderConfirm(order);
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                    response.sendRedirect(request.getContextPath() + "/order-detail?orderId=" + order.getOrderId());
                    return;
                }
                message = "Đặt hàng không thành công!";
            }
        }
//        hiển thị dữ liêu trang check out
        List<LineItem> items = new  ArrayList<LineItem>();
        for (LineItem item :  cartService.getListLineItem(userId)) {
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
        if (!invalidCoupon && couponId != null) {
            try {
                total = cartService.totalPrice(itemIds, userId, couponId);
            } catch (Exception e) {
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
    }
}
