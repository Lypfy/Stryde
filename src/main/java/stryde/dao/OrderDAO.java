package stryde.dao;

import jakarta.persistence.*;
import stryde.enums.OrderStatus;
import stryde.model.Order;
import stryde.util.DBUtil;

import java.util.List;

public class OrderDAO {
//    Admin xem danh sách đơn hàng
    public List<Order> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT o FROM Order o ORDER BY o.orderId DESC",  Order.class)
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
        EntityTransaction trans  = em.getTransaction();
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
}
