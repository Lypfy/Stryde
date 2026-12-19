package stryde.service;

import stryde.dao.CartDAO;
import stryde.dao.CouponDao;
import stryde.dao.CouponOfUserDao;
import stryde.dao.LineItemDAO;
import stryde.enums.CouponDiscountType;
import stryde.model.Coupon;
import stryde.model.LineItem;

import java.math.BigDecimal;
import java.util.List;

public class CartService {
    private final CartDAO cartDAO = new CartDAO();
    private final LineItemDAO lineItemDAO = new LineItemDAO();
    private final CouponDao couponDAO = new CouponDao();
    private final CouponOfUserDao couponOfUserDao = new CouponOfUserDao();
    public boolean remove(Long lineItemId){

        if (lineItemId == null || lineItemDAO.lineItemIdExist(lineItemId)) {
            return false;
        }
        return lineItemDAO.deleteLineItem(lineItemId);
    }

    public List<LineItem> getListLineItem (Long userId){
        List<LineItem> lineItemList = cartDAO.getListLineItems(userId);
        return lineItemList;
    }

    public boolean addToCart(Long userId, Long variantId, int quantity){
        if(userId == null || variantId == null || quantity <= 0){
            return false;
        }
        return cartDAO.addToCart(userId, variantId, quantity);
    }

    public BigDecimal totalPrice(List<Long> itemId, Long userId, Long couponId ){
        BigDecimal total = cartDAO.totalPrice(itemId, userId);

        if(couponId == null){
            return total;
        }

        if(!couponDAO.checkCouponValid(couponId) || !couponOfUserDao.ckeckCouponValid(userId, couponId)){
            throw new IllegalArgumentException(
                    "Mã giảm giá không tồn tại");
        }

        Coupon coupon = couponDAO.findById(couponId) ;

        BigDecimal discount = BigDecimal.ZERO;

        if(coupon.getCouponDiscountType() == CouponDiscountType.PERCENTAGE){
            discount = total.multiply(coupon.getDiscountValue());
            discount = discount.divide(BigDecimal.valueOf(100));
        }else {
            discount = coupon.getDiscountValue();
        }

        BigDecimal result = total.subtract(discount);

        if (result.compareTo(BigDecimal.ZERO) < 0) {
            result = BigDecimal.ZERO;
        }

        return result;
    }

}
