package stryde.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "lineItems")
@Getter
@Setter
public class LineItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lineItemId;
    private int quantity;

    @OneToOne
    @JoinColumn(name = "variantId" , unique = true )
    private ProductVariant productVariant;

    @ManyToOne
    @JoinColumn(name = "cartId")
    private Cart cart;

    @ManyToOne
    @JoinColumn(name = "orderId")
    private Order order;

}
