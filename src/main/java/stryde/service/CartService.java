//package stryde.service;
//
//import stryde.model.Cart;
//import stryde.model.User;
//
//public class CartService {
//    User user;
//    Cart cart =  new Cart();
//
//    public void remove(String itemId) {
//        if (cart == null || cart.getCart() == null) {
//            return;
//        }
//
//        cart.getCart().removeIf(
//                item -> item.getId().equals(itemId)
//        );
//    }
//
//    public void downQuantity(String itemId) {
//        if (cart == null || cart.getCart() == null) {
//        return;
//        }
//
//        for( int i = 0; i < cart.getCart().size(); i++ ) {
//            if(cart.getCart().get(i).getId().equals(itemId)) {
//                if(cart.getCart().get(i).getQuantity() > 0){
//                    cart.getCart().get(i).setQuantity(cart.getCart().get(i).getQuantity() - 1);
//                }
//            }
//        }
//    }
//
//    public void upQuantity(String itemId) {
//        if (cart == null || cart.getCart() == null) {
//            return;
//        }
//
//        for( int i = 0; i < cart.getCart().size(); i++ ) {
//            if(cart.getCart().get(i).getId().equals(itemId)) {
//                if(cart.getCart().get(i).getQuantity() > 0){
//                    cart.getCart().get(i).setQuantity(cart.getCart().get(i).getQuantity() + 1);
//                }
//            }
//        }
//    }
//
//    public Boolean applyCoupon (String couponId ){
//        if( couponId == null || couponId.isEmpty() ){
//            return false;
//        }
//
//        for( int i = 0; i < Coupon.size(); i++ ) {
//            if(Coupon.get(i).getId().equals(couponId)){
//                return true;
//            }
//        }
//        return false;
//    }
//
//    public Double getTotal(){
//        Double total = 0.0;
//        return 0.0;
//    }
//
//
//
//
//
//
//
//
//
//}
