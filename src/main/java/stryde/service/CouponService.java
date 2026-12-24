package stryde.service;

import stryde.dao.CouponDao;
import stryde.dao.CouponOfUserDao;
import stryde.model.Coupon;
import stryde.model.CouponOfUser;

import java.util.List;

public class CouponService {
    CouponDao couponDao = new CouponDao();
    public List<CouponOfUser> listCoupon(Long userId){
        CouponDao couponDao = new CouponDao();
        if( userId == null ){
            return null;
        }else{
            return couponDao.listCoupon(userId);
        }
    }

    public boolean checkCouponValid(Long couponId){
        CouponDao couponDao = new CouponDao();
        if( couponId == null ){
            return false;
        }else {
            return couponDao.checkCouponValid(couponId);
        }
    }

    public boolean checkCouponValid(Long userId, Long couponId){
        CouponOfUserDao couponOfUserDao = new CouponOfUserDao();
        if( userId == null || couponId == null ){
            return false;
        }else {
            return couponOfUserDao.ckeckCouponValid(userId, couponId);
        }
    }

    public boolean addCoupon(Coupon coupon){
        if( coupon == null ){
            return false;
        }
        return couponDao.addCoupon(coupon);
    }

    public boolean deleteCoupon(Long couponId){
        if( couponId == null ){
            return false;
        }
        return couponDao.deleteCoupon(couponId);

    }

    public boolean updateCoupon(Coupon coupon){
        if( coupon == null ){
            return false;
        }
        return couponDao.updateCoupon(coupon);
    }

    public List<Coupon>  listAllCoupon(){
        if( couponDao == null ){
            return null;
        }
        return couponDao.couponList();
    }
}
