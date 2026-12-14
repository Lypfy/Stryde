package stryde.model;

import java.util.ArrayList;
import java.util.List;

public class Cart {
    private String cartId;
    private List<LineItem> cart;

    public Cart () {
        cart = new ArrayList();
    }

    public Cart(String cartId, List cart) {
        this.cartId = cartId;
        this.cart = new ArrayList(cart);
    }

    public String getId() {
        return cartId;
    }

    public List<LineItem> getCart() {
        return cart;
    }

    public void setId(String cartId) {
        this.cartId = cartId;
    }

    public void setCart(List cart) {
        this.cart = cart;
    }


}
