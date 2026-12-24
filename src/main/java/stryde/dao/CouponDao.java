package stryde.dao;

import jakarta.persistence.*;
import stryde.enums.CouponStatus;
import stryde.model.Coupon;
import stryde.model.CouponOfUser;
import stryde.util.DBUtil;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public class CouponDao {

    public List<CouponOfUser> listCoupon(Long userId ){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        String Squery = "SELECT c FROM CouponOfUser c WHERE c.users.userId = :userId AND c.couponStatus = :couponStatus AND c.expirationDate > :nowDay";
        TypedQuery<CouponOfUser> query = em.createQuery(Squery, CouponOfUser.class);
        query.setParameter("userId", userId);
        query.setParameter("couponStatus", CouponStatus.AVAILABLE);
        query.setParameter("nowDay", LocalDateTime.now());
        List<CouponOfUser> couponOfUsers = null;
        try {
            couponOfUsers = query.getResultList();
        }catch (Exception e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return couponOfUsers;

    }


    public boolean checkCouponValid (Long couponId){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT c FROM Coupon c WHERE c.couponId = :couponId AND c.quantity > 0";
        TypedQuery<Coupon> query = em.createQuery(Squery, Coupon.class);
        query.setParameter("couponId", couponId);

        Coupon coupon = null;
        try {
            coupon = query.getSingleResult();
            return coupon != null;
        } catch (Exception e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return false;

    }

    public Coupon findById(Long couponId){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT c FROM Coupon c WHERE c.couponId = :couponId";
        TypedQuery<Coupon> query = em.createQuery(Squery, Coupon.class);
        query.setParameter("couponId", couponId);
        Coupon coupon = null;
        try{
            coupon = query.getSingleResult();
            if( coupon != null){
                return coupon;
            }
        }catch  (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return null;
    }

    public Coupon findById(String couponCode){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT c FROM Coupon c WHERE c.CouponCode = :CouponCode";
        TypedQuery<Coupon> query = em.createQuery(Squery, Coupon.class);
        query.setParameter("CouponCode", couponCode);
        Coupon coupon = null;
        try{
            coupon = query.getSingleResult();
            if( coupon != null){
                return coupon;
            }
        }catch  (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return null;
    }

    public boolean addCoupon(Coupon coupon) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            em.persist(coupon);

            trans.commit();
            return true;

        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }

            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }
    }

    public boolean updateCoupon(Coupon coupon) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        String Squery = "UPDATE Coupon c SET " +
                "c.CouponCode = :couponCode, " +
                "c.CouponDiscountType = :discountType, " +
                "c.discountValue = :discountValue, " +
                "c.quantity = :quantity " +
                "WHERE c.couponId = :couponId";

        try {
            trans.begin();

            Query query = em.createQuery(Squery);

            query.setParameter("couponCode", coupon.getCouponCode());
            query.setParameter("discountType", coupon.getCouponDiscountType());
            query.setParameter("discountValue", coupon.getDiscountValue());
            query.setParameter("quantity", coupon.getQuantity());
            query.setParameter("couponId", coupon.getCouponId());

            int result = query.executeUpdate();

            trans.commit();

            return result > 0;

        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }

            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }
    }

    public boolean deleteCoupon(Long couponId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        String Squery = "DELETE FROM Coupon c " +
                "WHERE c.couponId = :couponId AND NOT EXISTS (" +
                "SELECT cu.userCouponId FROM CouponOfUser cu " +
                "WHERE cu.coupon.couponId = c.couponId)";

        try {
            trans.begin();

            Query query = em.createQuery(Squery);
            query.setParameter("couponId", couponId);

            int result = query.executeUpdate();

            trans.commit();

            return result > 0;

        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }

            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }
    }

    public List<Coupon> couponList(){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT c FROM Coupon c";
        TypedQuery<Coupon> query = em.createQuery(Squery, Coupon.class);
        List<Coupon> coupons = null;

        try {
            coupons = query.getResultList();
            if( coupons != null){
                return coupons;
            }
        }catch (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return null;
    }



}
