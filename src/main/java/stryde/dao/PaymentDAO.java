package stryde.dao;

import jakarta.persistence.*;
import stryde.enums.OrderStatus;
import stryde.enums.PaymentMethod;
import stryde.model.Order;
import stryde.model.Payment;
import stryde.util.DBUtil;

import java.time.LocalDateTime;

public class PaymentDAO {
    public boolean insertPayment(Payment payment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(payment);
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

    public Payment findByOrderId(Long orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String query = "SELECT p FROM Payment p WHERE p.order.orderId = :orderId";
        try {
            TypedQuery<Payment> paymentQuery = em.createQuery(query, Payment.class);
            paymentQuery.setParameter("orderId", orderId);
            return paymentQuery.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public boolean confirmPaymentByOrderId(Long orderId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Order order = em.find(Order.class, orderId, LockModeType.PESSIMISTIC_WRITE);
            if (order == null || order.getStatus() == OrderStatus.CANCELLED
                    || order.getPayment() == null || order.getPayment().getPaymentDate() != null) {
                trans.rollback();
                return false;
            }
            order.getPayment().setPaymentDate(LocalDateTime.now());
            if (order.getPayment().getPaymentMethod() == PaymentMethod.BANK_TRANSFER
                    && order.getStatus() == OrderStatus.PENDING) {
                order.setStatus(OrderStatus.CONFIRMED);
            }
            trans.commit();
            return true;
        } catch (RuntimeException e) {
            System.out.print(e);
            if (trans.isActive()) trans.rollback();
            return false;
        } finally {
            em.close();
        }
    }
}
