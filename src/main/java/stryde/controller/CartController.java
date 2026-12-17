package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.model.LineItem;
import stryde.service.CartService;
import stryde.service.LineItemService;

import java.io.IOException;
import java.util.List;

@WebServlet("/cart")
public class CartController extends HttpServlet {
    private final CartService cartService = new CartService();
    private final LineItemService lineItemService = new LineItemService();

    @Override
    public void doPost(HttpServletRequest request , HttpServletResponse response)
            throws IOException, ServletException{

        String action = request.getParameter("action");
        String url = "/cart.jsp";

        if( action == null ){
            action = "joinCart";
        }
        String message = null;
        Long lineItemId = Long.parseLong(request.getParameter("lineItemId"));
        if(!lineItemService.lineItemIdExists(lineItemId)){
            message = "Line item not exists";
        }

        HttpSession session = request.getSession();
        Long userId = (Long) session.getAttribute("userId");
        List<LineItem> lineItemList = cartService.getListLineItem(userId);


        if(action.equals("joinCart")){
            url =  "/cart.jsp";
        }else if(action.equals("down")){
            lineItemService.down(lineItemId);
            url = "/cart.jsp";
        }else if (action.equals("up")){
            lineItemService.up(lineItemId);
            url = "/cart.jsp";
        }else if (action.equals("update")){
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            if( quantity <= 0){
                message = "The quantity must be greater than zero" ;
            }

            lineItemService.updateQuantity(lineItemId, quantity);
            url = "/cart.jsp";
        }

        request.setAttribute("message", message);
        request.setAttribute("lineItemList", lineItemList);

        getServletContext().getRequestDispatcher(url).forward(request, response);

    }

}
