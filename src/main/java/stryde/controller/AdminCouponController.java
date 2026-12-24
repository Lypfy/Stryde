package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import stryde.enums.CouponDiscountType;
import stryde.model.Coupon;
import stryde.service.CouponService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@WebServlet("/admin/coupons")
public class AdminCouponController extends HttpServlet {
    CouponService couponService = new CouponService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException, ServletException {

        String action = request.getParameter("action");
        String url = "/admin/coupon-manage.jsp";

        if (action == null) {
            action = "join";
        }

        String message = null;

        if (action.equals("join")) {

            url = "/admin/coupon-manage.jsp";

        } else if (action.equals("add")) {

            try {
                String couponCode = request.getParameter("couponCode");

                CouponDiscountType couponDiscountType =
                        CouponDiscountType.valueOf(
                                request.getParameter("couponDiscountType")
                        );

                BigDecimal discountValue =
                        new BigDecimal(request.getParameter("discountValue"));

                int quantity =
                        Integer.parseInt(request.getParameter("quantity"));

                if (couponCode == null || couponCode.isBlank()) {

                    message = "Coupon code cannot be empty.";

                } else if (discountValue.compareTo(BigDecimal.ZERO) <= 0) {

                    message = "Discount value must be greater than 0.";

                } else if (quantity <= 0) {

                    message = "Quantity must be greater than 0.";

                } else {

                    Coupon coupon = new Coupon(
                            null,
                            couponCode.trim(),
                            couponDiscountType,
                            discountValue,
                            quantity
                    );

                    if (couponService.addCoupon(coupon)) {
                        message = "Coupon added successfully.";
                    } else {
                        message = "Failed to add coupon.";
                    }
                }

            } catch (IllegalArgumentException | NullPointerException e) {
                message = "Invalid coupon information.";
            }
        }else if (action.equals("update")) {
            long couponId = Long.parseLong(request.getParameter("couponId"));


            String couponCode = request.getParameter("couponCode");

            CouponDiscountType couponDiscountType =
                    CouponDiscountType.valueOf(
                            request.getParameter("couponDiscountType")
                    );

            BigDecimal discountValue =
                    new BigDecimal(request.getParameter("discountValue"));

            int quantity =
                    Integer.parseInt(request.getParameter("quantity"));
            if (couponCode == null || couponCode.isBlank()) {

                message = "Coupon code cannot be empty.";

            } else if (discountValue.compareTo(BigDecimal.ZERO) <= 0) {

                message = "Discount value must be greater than 0.";

            } else if (quantity <= 0) {

                message = "Quantity must be greater than 0.";

            } else {

                Coupon coupon = new Coupon(
                        couponId, couponCode.trim(), couponDiscountType, discountValue, quantity
                );

                if (couponService.updateCoupon(coupon)) {
                    message = "Coupon update successfully.";
                } else {
                    message = "Failed to update coupon.";
                }
            }

        }else if (action.equals("delete")) {
            String couponCode = request.getParameter("couponCode");
            Long couponId = Long.parseLong(request.getParameter("couponId"));
            if (couponService.deleteCoupon(couponId)) {
                message = "Coupon deleted successfully.";
            }else {
                message = "Failed to delete coupon.";
            }
        }

        request.setAttribute("message", message);
        request.setAttribute("coupons", couponService.listAllCoupon());
        request.getRequestDispatcher(url).forward(request, response);

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String action = request.getParameter("action");
        List<Coupon> coupons = couponService.listAllCoupon();

        if ("edit".equals(action)) {
            String couponId = request.getParameter("couponId");

            Coupon editCoupon = coupons.stream()
                    .filter(coupon -> coupon.getCouponId().toString().equals(couponId))
                    .findFirst()
                    .orElse(null);

            if (editCoupon == null) {
                request.setAttribute("message", "Không tìm thấy mã giảm giá.");
            } else {
                request.setAttribute("editCoupon", editCoupon);
            }
        } else if ("search".equals(action)) {
            String keyword = request.getParameter("keyword");

            if (keyword != null && !keyword.isBlank()) {
                String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);
                coupons = coupons.stream()
                        .filter(coupon -> coupon.getCouponCode()
                                .toLowerCase(Locale.ROOT).contains(normalizedKeyword))
                        .toList();
            }

            request.setAttribute("keyword", keyword);
        }

        request.setAttribute("coupons", coupons);
        request.getRequestDispatcher("/admin/coupon-manage.jsp")
                .forward(request, response);
    }

}
