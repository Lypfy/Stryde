package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.dao.CouponDao;
import stryde.dao.CouponOfUserDao;
import stryde.dao.ProductDao;
import stryde.model.*;
import stryde.service.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/cart")
public class CartController extends HttpServlet {
    private final CartService cartService = new CartService();
    private final LineItemService lineItemService = new LineItemService();
    private final CouponService couponService = new CouponService();
    private final UserService userService = new UserService();
    private final ProductService productService = new ProductService();

    @Override
    public void doPost(HttpServletRequest request , HttpServletResponse response)
            throws IOException, ServletException{

        String action = request.getParameter("action");
        String url = "/cart.jsp";

        if( action == null ){
            action = "joinCart";
        }

        String message = null;

        HttpSession session = request.getSession(false);

       if (session == null || session.getAttribute("userId") == null) {
           response.sendRedirect(request.getContextPath() + "/login.jsp");
           return;
       }

        Long userId = (Long) session.getAttribute("userId");

        String[] selectedItems = request.getParameterValues("selectedItems");

        List<Long> itemId = new ArrayList<>();

        if (selectedItems != null) {
            for (String id : selectedItems) {
                itemId.add(Long.parseLong(id));
            }
        }

        if(action.equals("joinCart")){
            url =  "/cart.jsp";
        } else if (action.equals("addToCart")){
            try {
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                Long variantId = Long.parseLong(request.getParameter("variantId"));

                if (quantity <= 0) {
                    message = "The quantity must be greater than zero";
                } else {
                    if (!cartService.addToCart(userId, variantId, quantity)) {
                        message = "Add to cart failed, this product stopped selling or quantity exceeded available stock.";
                    }
                }
            } catch (NumberFormatException e) {
                message = "Invalid product data or invalid quantity";
            }
        } else if (action.equals("down")) {
            Long lineItemId = Long.parseLong(
                    request.getParameter("lineItemId"));

            if (lineItemService.lineItemIdExists(lineItemId)) {
                lineItemService.down(lineItemId);
            } else {
                message = "Line item not exists";
            }

        } else if (action.equals("up")) {
            Long lineItemId = Long.parseLong(
                    request.getParameter("lineItemId"));

            if (lineItemService.lineItemIdExists(lineItemId)) {
                lineItemService.up(lineItemId);
            } else {
                message = "Line item not exists";
            }

        }else if (action.equals("update")){
            Long lineItemId = Long.parseLong(request.getParameter("lineItemId"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            if( quantity <= 0){
                message = "The quantity must be greater than zero" ;
            }else if (!lineItemService.lineItemIdExists(lineItemId)){
                message = "Line item not exists";
            }else {
                lineItemService.updateQuantity(lineItemId, quantity);
            }
            url = "/cart.jsp";
        }else if(action.equals("remove")){
            Long lineItemId = Long.parseLong(request.getParameter("lineItemId"));
            if(!lineItemService.lineItemIdExists(lineItemId)){
                message = "Line item not exists";
            }else {
                lineItemService.deleteLineItem(lineItemId);
            }
        } else if(action.equals("viewCoupons")){
            List<CouponOfUser> coupons = couponService.listCoupon(userId);

            request.setAttribute("coupons", coupons);
            request.setAttribute("showCoupons", true);

            if (coupons.isEmpty()) {
                request.setAttribute("message", "Bạn chưa có mã giảm giá");
            }

        }else if(action.equals("chooseCoupon")){
            String couponCode = request.getParameter("chosenCouponCode");
            request.setAttribute("couponCode", couponCode);

        }else if(action.equals("applyCoupon")){
            CouponDao couponDao = new CouponDao();
            CouponOfUserDao couponOfUserDao = new CouponOfUserDao();
            String couponCode  = request.getParameter("couponCode");
            Coupon coupon = couponDao.findById(couponCode) ;

            BigDecimal total = BigDecimal.ZERO;
            if (coupon == null) {

                message = "This Coupon does not exist.";
                total = cartService.totalPrice(itemId, userId, null);

            } else {

                try {
                    total = cartService.totalPrice(itemId, userId, coupon.getCouponId());

                    request.setAttribute("couponCode", couponCode);

                } catch (IllegalArgumentException e) {

                    message = e.getMessage();
                    total = cartService.totalPrice(itemId, userId, null);
                }
            }

            request.setAttribute("total", total);

        }

        List<LineItem> lineItems = cartService.getListLineItem(userId);

        request.setAttribute("message", message);
        request.setAttribute("lineItems", lineItems);
        request.setAttribute("selectedItemIds", itemId);
        request.setAttribute("subtotal", cartService.totalPrice(itemId, userId, null));

        getServletContext().getRequestDispatcher(url).forward(request, response);


    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
           response.sendRedirect(request.getContextPath() + "/login.jsp");
           return;
        }

        Long userId = (Long) session.getAttribute("userId");

        List<LineItem> lineItems =
                cartService.getListLineItem(userId);

        request.setAttribute("lineItems", lineItems);

        request.getRequestDispatcher("/cart.jsp")
                .forward(request, response);

    }


}
