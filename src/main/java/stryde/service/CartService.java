package stryde.service;

import stryde.dao.CartDAO;
import stryde.dao.LineItemDAO;
import stryde.model.LineItem;

import java.util.List;

public class CartService {
    private final CartDAO cartDAO = new CartDAO();
    private final LineItemDAO lineItemDAO = new LineItemDAO();
    public boolean remove(Long lineItemId){

        if (lineItemId == null || lineItemDAO.lineItemIdExist(lineItemId)) {
            return false;
        }
        return cartDAO.remove(lineItemId);
    }

    public List<LineItem> getListLineItem (Long userId){
        List<LineItem> lineItemList = cartDAO.getListLineItems(userId);
        return lineItemList;
    }
}
