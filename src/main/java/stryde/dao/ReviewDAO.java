package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import stryde.enums.OrderStatus;
import stryde.model.Review;
import stryde.model.Product;
import stryde.model.User;
import stryde.util.DBUtil;

import java.util.List;

public class ReviewDAO {

    public boolean delete(Long userId, Long productId, Long reviewId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Review review = em.find(Review.class, reviewId);
            if (review == null
                    || !review.getUser().getUserId().equals(userId)
                    || !review.getProduct().getProductId().equals(productId)
                    || !review.getUser().isActive()) {
                transaction.rollback();
                return false;
            }

            em.remove(review);
            transaction.commit();
            return true;
        } catch (Exception e) {
            System.out.println(e);
            if (transaction.isActive()) {
                transaction.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    public boolean update(Long userId, Long productId, Long reviewId, int rating, String comment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Review review = em.find(Review.class, reviewId);
            if (review == null
                    || !review.getUser().getUserId().equals(userId)
                    || !review.getProduct().getProductId().equals(productId)
                    || !review.getUser().isActive()) {
                transaction.rollback();
                return false;
            }
            review.setRating(rating);
            review.setComment(comment);
            transaction.commit();
            return true;
        } catch (Exception e) {
            System.out.println(e);
            if (transaction.isActive()) {
                transaction.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    public List<Review> getReviews(Long productId){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "SELECT r FROM Review r " + "WHERE r.product.productId = :productId";
            TypedQuery<Review> q = em.createQuery(qString, Review.class);
            q.setParameter("productId", productId);
            return q.getResultList();
        }
        finally {
            em.close();
        }
    }

    public Review getReviewByUserId(Long userId, Long productId){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try{
            String qString = "SELECT r FROM Review r " + "WHERE r.user.userId = :userId "
                    + "AND r.product.productId = :productId";
            TypedQuery<Review> q = em.createQuery(qString, Review.class);
            q.setParameter("userId", userId);
            q.setParameter("productId", productId);
            return q.getSingleResult();
        }
        catch(NoResultException e) {
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
    }

    public boolean hasPurchasedProduct(Long userId, Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "SELECT COUNT(li) FROM Order o JOIN o.lineItems li "
                    + "WHERE o.user.userId = :userId "
                    + "AND li.productVariant.product.productId = :productId "
                    + "AND o.status = :status";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("userId", userId);
            q.setParameter("productId", productId);
            q.setParameter("status", OrderStatus.DELIVERED);
            return q.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public boolean insert(Long userId, Long productId, int rating, String comment) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Product product = em.find(Product.class, productId);
            User user = em.find(User.class, userId);
            if (product == null || user == null || !user.isActive()) {
                transaction.rollback();
                return false;
            }

            Review review = new Review(product, user, rating, comment);
            em.persist(review);
            transaction.commit();
            return true;
        } catch (Exception e) {
            System.out.println(e);
            if (transaction.isActive()) {
                transaction.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    public double getAverageRating(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "SELECT AVG(r.rating) FROM Review r "
                    + "WHERE r.product.productId = :productId";
            TypedQuery<Double> q = em.createQuery(qString, Double.class);
            q.setParameter("productId", productId);
            Double averageRating = q.getSingleResult();
            return averageRating == null ? 0.0 : averageRating;
        } finally {
            em.close();
        }
    }
}
