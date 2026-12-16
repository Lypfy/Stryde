package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import stryde.enums.OrderStatus;

import java.util.List;

@Entity
@Table( name = "orders" )
@Getter
@Setter
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;
    private OrderStatus status;
    private String note;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "order" , fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<LineItem> lineItems;

    @OneToOne
    @JoinColumn(name = "paymentId")
    private Payment payment;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Coupon> coupons;


}
