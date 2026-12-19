package stryde.dao;

import jakarta.persistence.*;
import stryde.model.Payment;
import stryde.util.DBUtil;

import java.time.LocalDateTime;

public class PaymentDAO {
    public void insertPayment(Payment payment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(payment);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            throw e;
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

    public boolean confirmPayment(Long paymentId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        String query = "UPDATE Payment p " +
                "SET p.paymentDate = :paymentDate WHERE p.paymentId = :paymentId AND p.paymentDate IS NULL";
        try {
            trans.begin();
            Query q = em.createQuery(query);
            q.setParameter("paymentId", paymentId);
            q.setParameter("paymentDate", LocalDateTime.now());
            int res = q.executeUpdate();
            trans.commit();
            return res > 0;
        } catch (RuntimeException e) {
            if (trans.isActive()) trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
