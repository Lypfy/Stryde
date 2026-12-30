package stryde.dao;

import jakarta.persistence.*;
import stryde.model.Cart;
import stryde.model.LineItem;
import stryde.model.ProductVariant;
import stryde.model.User;
import stryde.util.DBUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    public boolean addToCart(Long userId, Long variantId, int quantity) {
        if (quantity <= 0 || variantId == null || variantId <= 0) {
            return false;
        }

        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();
            try {
                transaction.begin();
                User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
                ProductVariant variant = em.find(ProductVariant.class, variantId, LockModeType.PESSIMISTIC_WRITE);
                if (user == null || variant == null
                                 || !variant.isActive()
                                 || !variant.getProduct().isActive()
                                 || !variant.getColor().isActive()
                                 || !variant.getSize().isActive()
                                 || variant.getStockQuantity() <= 0) {
                    transaction.rollback();
                    return false;
                }

                Cart cart = em.createQuery("SELECT c FROM Cart c WHERE c.user.userId = :userId", Cart.class)
                        .setParameter("userId", userId)
                        .getResultStream().findFirst().orElse(null);
                LineItem item = null;
                if (cart == null) {
                    cart = new Cart();
                    cart.setUser(user);
                    cart.setLineItems(new ArrayList<>());
                    em.persist(cart);
                } else {
                    // Query DB directly with refresh hint to avoid stale L2 cache after bulk JPQL delete/update in LineItemDAO
                    item = em.createQuery(
                                    "SELECT li FROM LineItem li WHERE li.cart.cartId = :cartId AND li.productVariant.variantId = :variantId",
                                    LineItem.class)
                            .setParameter("cartId", cart.getCartId())
                            .setParameter("variantId", variant.getVariantId())
                            .setHint("eclipselink.refresh", "true")
                            .getResultStream().findFirst().orElse(null);
                }

                int newQuantity = (item == null) ? quantity : Math.addExact(item.getQuantity(), quantity);
                if (newQuantity > variant.getStockQuantity()) {
                    transaction.rollback();
                    return false;
                }
                if (item == null) {
                    item = new LineItem();
                    item.setProductVariant(variant);
                    item.setQuantity(newQuantity);
                    item.setCart(cart);
                    em.persist(item);
                } else {
                    item.setQuantity(newQuantity);
                }
                transaction.commit();
                return true;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                return false;
            }
        }
    }

    public List<LineItem> getListLineItems(Long userId) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.createQuery("""
                    SELECT li FROM LineItem li
                    WHERE li.cart.user.userId = :userId
                    ORDER BY li.lineItemId ASC
                    """, LineItem.class)
                    .setParameter("userId", userId)
                    .getResultList();
        }
    }

    public BigDecimal totalPrice(List<Long> itemID, Long userId) {
        if (itemID == null || itemID.isEmpty() || userId == null) {
            return BigDecimal.ZERO;
        }

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT SUM((li.productVariant.product.basePrice + li.productVariant.priceAdjustment) * li.quantity ) " +
                "FROM LineItem li " +
                "WHERE li.lineItemId in :itemId" +
                " AND li.cart.user.userId = :userId";
        TypedQuery<BigDecimal> query = em.createQuery(Squery, BigDecimal.class);
        query.setParameter("itemId", itemID);
        query.setParameter("userId", userId);
        try{
            BigDecimal result = query.getSingleResult();

            return result != null ? result : BigDecimal.ZERO;

        }catch (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return BigDecimal.ZERO;
    }
}
