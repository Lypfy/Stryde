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

public class OrderDAO {
    //    Admin xem danh sách đơn hàng
    public List<Order> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT o FROM Order o ORDER BY o.orderId DESC", Order.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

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
            }
            else if (phone != null) {
                query.setParameter("phone",  phone + "%");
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
}
