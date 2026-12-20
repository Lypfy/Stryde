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
        if (quantity <= 0 || variantId <= 0 || variantId > Integer.MAX_VALUE) {
            return false;
        }

        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();
            try {
                transaction.begin();
                User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
                ProductVariant variant = em.find(ProductVariant.class, variantId.intValue());
                if (user == null || variant == null) {
                    transaction.rollback();
                    return false;
                }

                Cart cart = em.createQuery("SELECT c FROM Cart c WHERE c.user.userId = :userId", Cart.class)
                        .setParameter("userId", userId)
                        .getResultStream().findFirst().orElse(null);
                if (cart == null) {
                    cart = new Cart();
                    cart.setUser(user);
                    cart.setLineItems(new ArrayList<>());
                    em.persist(cart);
                }

                LineItem item = cart.getLineItems().stream()
                        .filter(line -> line.getProductVariant().getVariantId().equals(variant.getVariantId()))
                        .findFirst().orElse(null);
                if (item == null) {
                    item = new LineItem();
                    item.setProductVariant(variant);
                    item.setQuantity(quantity);
                    item.setCart(cart);
                    cart.getLineItems().add(item);
                    em.persist(item);
                } else {
                    item.setQuantity(Math.addExact(item.getQuantity(), quantity));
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
