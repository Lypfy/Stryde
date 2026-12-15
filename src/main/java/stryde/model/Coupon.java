package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import stryde.enums.CouponDiscountType;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table( name = "coupons" )
@Getter
@Setter
public class Coupon implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int couponId;
    private String CouponCode;
    private CouponDiscountType CouponDiscountType;
    @Column(precision = 12, scale = 2)
    private BigDecimal discountValue;
    private int quantity;

    @ManyToOne
    @JoinColumn(name = "orderID")
    private Order order;


}
