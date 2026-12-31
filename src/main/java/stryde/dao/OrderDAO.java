package stryde.dao;

import jakarta.persistence.*;
import stryde.enums.CouponDiscountType;
import stryde.enums.CouponStatus;
import stryde.enums.OrderStatus;
import stryde.enums.PaymentMethod;
import stryde.model.*;
import stryde.util.DBUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class OrderDAO {
    //    User xem danh sách đơn hàng
    public List<Order> findByUserId(Long userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT o FROM Order o WHERE o.user.userId = :userId ORDER BY o.orderId DESC", Order.class)
                    .setParameter("userId", userId).getResultList();
        } finally {
            em.close();
        }
    }

    //    Xem chi tiết đơn hàng
    public Order findById(Long orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String sql = """
                SELECT DISTINCT o
                FROM Order o
                LEFT JOIN FETCH o.lineItems
                WHERE o.orderId = :orderId
                """;
        try {
            TypedQuery<Order> query = em.createQuery(sql, Order.class);
            query.setParameter("orderId", orderId);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    //    Cập nhật trạng thái đơn hàng
    public boolean updateOrderStatus(Long orderId, OrderStatus currentOrderStatus, OrderStatus newOrderStatus) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        String squery = "UPDATE Order o SET o.status = :newOrderStatus WHERE o.orderId = :orderId and o.status = :currentOrderStatus";
        try {
            trans.begin();
            Query query = em.createQuery(squery);
            query.setParameter("orderId", orderId);
            query.setParameter("currentOrderStatus", currentOrderStatus);
            query.setParameter("newOrderStatus", newOrderStatus);
            int res = query.executeUpdate();
            trans.commit();
            return res > 0;
        } catch (Exception e) {
            System.out.print(e);
            if (trans.isActive()) trans.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    //  Hủy đơn hàng (chỉ user sở hữu khi đơn đang PENDING) và hoàn tồn kho trong cùng 1 transaction
    public boolean cancelOrder(Long orderId, Long userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Order order = em.find(Order.class, orderId, LockModeType.PESSIMISTIC_WRITE);
            if (order == null) {
                trans.rollback();
                return false;
            }
            em.refresh(order, LockModeType.PESSIMISTIC_WRITE);
            if (order.getUser() == null || !userId.equals(order.getUser().getUserId())
                    || order.getStatus() != OrderStatus.PENDING) {
                trans.rollback();
                return false;
            }
            Map<Long, Integer> qtyByVariantId = new TreeMap<>();
            for (LineItem lineItem : order.getLineItems()) {
                qtyByVariantId.merge(lineItem.getProductVariant().getVariantId(), lineItem.getQuantity(), Math::addExact);
            }
            for (Map.Entry<Long, Integer> entry : qtyByVariantId.entrySet()) {
                ProductVariant variant = em.find(ProductVariant.class, entry.getKey(), LockModeType.PESSIMISTIC_WRITE);
                em.refresh(variant, LockModeType.PESSIMISTIC_WRITE);
                variant.setStockQuantity(variant.getStockQuantity() + entry.getValue());
            }
            order.setStatus(OrderStatus.CANCELLED);
            trans.commit();
            return true;
        } catch (Exception e) {
            System.out.print(e);
            if (trans.isActive()) trans.rollback();
            return false;
        } finally {
            em.close();
        }
    }

    //    Đặt hàng
    public Order createOrder(Long userId, List<Long> itemIds, Long addressId, Long couponId, PaymentMethod paymentMethod, String note) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        String sQuery = "SELECT li FROM LineItem li WHERE li.lineItemId IN :itemIds\n" +
                "          AND li.cart.user.userId = :userId AND li.order IS NULL";
        TypedQuery<LineItem> query = em.createQuery(sQuery, LineItem.class);
        query.setParameter("itemIds", itemIds);
        query.setParameter("userId", userId);
        try {
            trans.begin();
            User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
            if (user == null) {
                trans.rollback();
                return null;
            }
            List<LineItem> lineItems = query.getResultList();
            if (lineItems.size() != itemIds.size()) {
                trans.rollback();
                return null;
            }
            Address address = em.find(Address.class, addressId);
            if (address == null || !userId.equals(address.getUser().getUserId())) {
                trans.rollback();
                return null;
            }
            String shippingAddress = String.join(",", address.getStreet(), address.getDistrict(), address.getCity());
//          Gom số lượng theo variantId (TreeMap tự sắp xếp id tăng dần để tránh deadlock khi khóa)
            Map<Long, Integer> qtyByVariantId = new TreeMap<>();
            for (LineItem lineItem : lineItems) {
                if (lineItem.getQuantity() <= 0 || lineItem.getProductVariant() == null
                        || lineItem.getProductVariant().getVariantId() == null) {
                    trans.rollback();
                    return null;
                }
                Long variantId = lineItem.getProductVariant().getVariantId();
                qtyByVariantId.merge(variantId, lineItem.getQuantity(), Math::addExact);
            }
//          Khóa từng variant theo thứ tự id tăng dần, refresh để đọc tồn kho mới nhất rồi trừ kho
            for (Map.Entry<Long, Integer> entry : qtyByVariantId.entrySet()) {
                Long variantId = entry.getKey();
                int qtyToBuy = entry.getValue();
                ProductVariant productVariant = em.find(ProductVariant.class, variantId, LockModeType.PESSIMISTIC_WRITE);
                if (productVariant == null) {
                    trans.rollback();
                    return null;
                }
                em.refresh(productVariant, LockModeType.PESSIMISTIC_WRITE);
                if (productVariant.getStockQuantity() < qtyToBuy) {
                    trans.rollback();
                    return null;
                }
                productVariant.setStockQuantity(productVariant.getStockQuantity() - qtyToBuy);
            }
//          Lấy danh sách item và tính tổng tiền
            BigDecimal subTotal = BigDecimal.ZERO;
            for (LineItem item : lineItems) {
                ProductVariant variant = item.getProductVariant();
                BigDecimal priceAdjustment = variant.getPriceAdjustment() == null ? BigDecimal.ZERO : variant.getPriceAdjustment();
                BigDecimal price = variant.getProduct().getBasePrice().add(priceAdjustment);
                BigDecimal totalLine = price.multiply(BigDecimal.valueOf(item.getQuantity()));
                subTotal = subTotal.add(totalLine);
            }
            BigDecimal finalAmount = subTotal;
            CouponOfUser appliedCoupon = null;
//            Kiểm tra coupon hợp lệ
            if (couponId != null) {
                Coupon coupon = em.find(Coupon.class, couponId, LockModeType.PESSIMISTIC_WRITE);
                if (coupon == null || coupon.getQuantity() <= 0) {
                    trans.rollback();
                    return null;
                } else {
                    String couponQuery = "SELECT c FROM CouponOfUser c " +
                            "WHERE c.users.userId = :userId " +
                            "AND c.coupon.couponId = :couponId " +
                            "AND c.couponStatus = :status " +
                            "AND c.expirationDate > :now ";
                    TypedQuery<CouponOfUser> cQuery = em.createQuery(couponQuery, CouponOfUser.class);
                    cQuery.setParameter("userId", userId);
                    cQuery.setParameter("couponId", couponId);
                    cQuery.setParameter("status", CouponStatus.AVAILABLE);
                    cQuery.setParameter("now", LocalDateTime.now());
                    List<CouponOfUser> coupons = cQuery.setMaxResults(1).getResultList();
                    if (coupons.isEmpty()) {
                        trans.rollback();
                        return null;
                    }
                    appliedCoupon = coupons.get(0);
                    BigDecimal discount = BigDecimal.ZERO;
                    BigDecimal discountValue = coupon.getDiscountValue() == null ? BigDecimal.ZERO : coupon.getDiscountValue();
                    if (coupon.getCouponDiscountType() == CouponDiscountType.FIXED_AMOUNT) {
                        discount = discountValue;
                    } else {
                        discount = subTotal.multiply(discountValue).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    }
                    finalAmount = finalAmount.subtract(discount).max(BigDecimal.ZERO);
                    appliedCoupon.setCouponStatus(CouponStatus.USED);
                    coupon.setQuantity(coupon.getQuantity() - 1);
                }
            }
//          Tạo Payment
            Payment payment = new Payment();
            payment.setPaymentMethod(paymentMethod);
            payment.setAmount(finalAmount);
            em.persist(payment);
//            Tạo order
            Order order = new Order();
            order.setUser(user);
            order.setStatus(OrderStatus.PENDING);
            order.setOrderDate(LocalDateTime.now());
            order.setShippingAddress(shippingAddress);
            order.setNote(note);
            order.setPayment(payment);
            order.setCouponOfUser(appliedCoupon);
            em.persist(order);
//            Set Lineitem
            for (LineItem item : lineItems) {
                if (item.getCart() != null && item.getCart().getLineItems() != null) {
                    item.getCart().getLineItems().remove(item);
                }
                item.setCart(null);
                item.setOrder(order);
            }
            order.setLineItems(lineItems);
            trans.commit();
            return order;
        } catch (Exception e) {
            System.out.print(e);
            if (trans.isActive()) trans.rollback();
        } finally {
            em.close();
        }
        return null;
    }

    //    Tìm đơn
    public List<Order> findWithFilter(Long orderId, String phone, OrderStatus status,
                                      PaymentMethod paymentMethod, String paymentStatus) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String sql = "SELECT o FROM Order o LEFT JOIN o.user u LEFT JOIN o.payment p WHERE 1=1";
        if (orderId != null) {
            sql += " AND (o.orderId = :orderId) ";
        } else if (phone != null) {
            sql += " AND u.phone LIKE :phone ";
        }
        if (status != null) {
            sql += " AND o.status = :status ";
        }
        if (paymentMethod != null) {
            sql += " AND p.paymentMethod = :paymentMethod ";
        }
        if ("PAID".equals(paymentStatus)) {
            sql += " AND p.paymentDate IS NOT NULL";
        } else if ("UNPAID".equals(paymentStatus)) {
            sql += " AND p.paymentDate IS NULL";
        }
        sql += " ORDER BY o.orderId DESC";
        try {
            TypedQuery<Order> query = em.createQuery(sql, Order.class);
            if (orderId != null) {
                query.setParameter("orderId", orderId);
            } else if (phone != null) {
                query.setParameter("phone", phone + "%");
            }
            if (status != null) {
                query.setParameter("status", status);
            }
            if (paymentMethod != null) {
                query.setParameter("paymentMethod", paymentMethod);
            }
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public BigDecimal totalPrice (Long variantId, int quantity) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT pv.product.basePrice + COALESCE(pv.priceAdjustment, 0)" +
                "FROM ProductVariant pv WHERE pv.variantId = :variantId";
        TypedQuery<BigDecimal> query = em.createQuery(Squery, BigDecimal.class);
        query.setParameter("variantId", variantId);

        BigDecimal totalPrice = BigDecimal.ZERO;

        try {
            totalPrice = (BigDecimal) query.getSingleResult();

            return totalPrice.multiply(BigDecimal.valueOf(quantity));

        } catch (NoResultException e) {
            return BigDecimal.ZERO;
        } finally {
            em.close();
        }
    }
}
