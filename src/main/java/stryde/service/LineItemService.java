package stryde.service;

import stryde.dao.LineItemDAO;
import stryde.model.LineItem;

public class LineItemService {
    private final LineItemDAO lineItemDAO = new LineItemDAO();

    public boolean lineItemIdExists(Long lineItem){
        return lineItemDAO.lineItemIdExist(lineItem);
    }

    public void down(Long lineItemsId){
        if(lineItemsId == null || !lineItemDAO.lineItemIdExist(lineItemsId)){
            return ;
        }

        lineItemDAO.down(lineItemsId);
    }

    public void up(Long lineItemsId){
        if(lineItemsId == null || !lineItemDAO.lineItemIdExist(lineItemsId)){
            return ;
        }

        lineItemDAO.up(lineItemsId);
    }

    public void updateQuantity(Long lineItemsId, int quantity){
        if(lineItemsId == null || !lineItemDAO.lineItemIdExist(lineItemsId)){
            return ;
        }

        lineItemDAO.updateQuantity(lineItemsId,  quantity);
    }

    public boolean deleteLineItem(Long lineItemId){
        if(lineItemId == null || !lineItemDAO.lineItemIdExist(lineItemId)){
            return false;
        }
        return lineItemDAO.deleteLineItem(lineItemId) ;
    }

}
