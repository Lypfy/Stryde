package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import stryde.model.Review;
import stryde.util.DBUtil;

import java.util.List;

public class ReviewDAO {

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
        catch(NoResultException e){
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
    }
}
