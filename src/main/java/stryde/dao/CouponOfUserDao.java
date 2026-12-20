package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import stryde.enums.CouponStatus;
import stryde.model.CouponOfUser;
import stryde.util.DBUtil;

import java.time.LocalDateTime;
import java.util.Date;

public class CouponOfUserDao {
    public boolean ckeckCouponValid(Long userId, Long couponId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        String Squery = "SELECT c FROM CouponOfUser c "
                + "WHERE c.users.userId = :userId "
                + "AND c.coupon.couponId = :couponId "
                + "AND c.couponStatus = :couponStatus "
                + "AND c.expirationDate > :now";
        TypedQuery<CouponOfUser> query = em.createQuery(Squery, CouponOfUser.class);
        query.setParameter("userId", userId);
        query.setParameter("couponId", couponId);
        query.setParameter("couponStatus", CouponStatus.AVAILABLE);
        query.setParameter("now", LocalDateTime.now());

        CouponOfUser couponOfUser = null;
        try {
            couponOfUser = query.getSingleResult();
            return couponOfUser  != null;
        }catch (NoResultException e){
            System.out.println(e);

        }finally {
            em.close();
        }
        return false;
    }
}
