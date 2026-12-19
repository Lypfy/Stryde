package stryde.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "lineItems")
@Getter
@Setter
public class LineItem implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lineItemId;
    private int quantity;
    private boolean active;

    @ManyToOne
    @JoinColumn(name = "variantId")
    private ProductVariant productVariant;

    @ManyToOne
    @JoinColumn(name = "cartId")
    private Cart cart;

    @ManyToOne
    @JoinColumn(name = "orderId")
    private Order order;
}
