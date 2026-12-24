package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import stryde.enums.CouponDiscountType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table( name = "coupons" )
@Getter
@Setter
public class Coupon implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long couponId;
    private String CouponCode;
    private CouponDiscountType CouponDiscountType;
    @Column(precision = 12, scale = 2)
    private BigDecimal discountValue;
    private int quantity;

    public Coupon() {}

    public Coupon(Long couponId, String couponCode, CouponDiscountType couponDiscountType, BigDecimal discountValue, int quantity) {
        this.couponId = couponId;
        CouponCode = couponCode;
        CouponDiscountType = couponDiscountType;
        this.discountValue = discountValue;
        this.quantity = quantity;
    }

    @OneToMany(mappedBy = "coupon" , fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<CouponOfUser> couponOfUsers;



}
