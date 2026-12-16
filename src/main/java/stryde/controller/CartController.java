//package stryde.controller;
//
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import stryde.service.CartService;
//
//import java.io.IOException;
//
//@WebServlet("/cart")
//public class CartController extends HttpServlet {
//    CartService cartService = new CartService();
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//        throws  IOException {
//
//        String action = request.getParameter("action");
//        String url = "/cart.jsp";
//        if(action == null){
//            action = "join";
//        }
//
//        if(action.equals("join")){
//            url = "/cart.jsp";
//        }else if(action.equals("remove")){
//            String itemId = request.getParameter("itemId");
//            cartService.remove(itemId);
//            url = "/cart.jsp";
//        }else if(action.equals("down")){
//            String  itemId = request.getParameter("itemId");
//            int quantity = Integer.parseInt(request.getParameter("quantity"));
//            cartService.downQuantity(itemId);
//            url = "/cart.jsp";
//        }else if(action.equals("up")){
//            String  itemId = request.getParameter("itemId");
//            int quantity = Integer.parseInt(request.getParameter("quantity"));
//            cartService.downQuantity(itemId);
//            url = "/cart.jsp";
//        }
//    }
//
//}
