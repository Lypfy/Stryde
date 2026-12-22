package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(
    name = "ProductVariants",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_productvariants_product_color_size",
        columnNames = {"productId", "colorId", "sizeId"}
    )
)
@Getter
@Setter
public class ProductVariant implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer variantId;
    private boolean active = true;

    @Column(precision = 12, scale = 2)
    private BigDecimal priceAdjustment;

    @Column(name = "stockquantity", nullable = false)
    private int stockQuantity = 0;

    @ManyToOne
    @JoinColumn(name = "colorId")
    private Color color;

    @ManyToOne
    @JoinColumn(name = "sizeId")
    private Size size;

    @ManyToOne
    @JoinColumn(name = "productId")
    private Product product;

    @OneToOne
    @JoinColumn(name = "imageId", unique = true)
    private ProductImage productImage;
}
