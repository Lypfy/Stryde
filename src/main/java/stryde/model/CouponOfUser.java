package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import stryde.enums.CouponStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class CouponOfUser implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userCouponId ;
    private CouponStatus couponStatus;
    private LocalDateTime claimeAt;
    private LocalDateTime  expirationDate;

    public CouponOfUser() {}

    public CouponOfUser(Long userCouponId, CouponStatus couponStatus, LocalDateTime claimeAt, LocalDateTime expirationDate, User users, Coupon coupon) {
        this.userCouponId = userCouponId;
        this.couponStatus = couponStatus;
        this.claimeAt = claimeAt;
        this.expirationDate = expirationDate;
        this.users = users;
        this.coupon = coupon;
    }

    @ManyToOne
    @JoinColumn(name = "userId")
    private User users;

    @ManyToOne
    @JoinColumn(name = "couponId")
    private Coupon coupon;

    @OneToOne(mappedBy = "couponOfUser")
    private Order order ;


}
