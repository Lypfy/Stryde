package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "ProductVariants")
@Getter
@Setter
public class ProductVariant implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long variantId;
    @Column(precision = 12, scale = 2)
    private BigDecimal priceAdjustment;

    @ManyToOne
    @JoinColumn(name = "colorId")
    private Color color;

    @ManyToOne
    @JoinColumn(name = "sizeId")
    private Size size;

    @OneToOne
    @JoinColumn(name = "imageId" , unique = true)
    private ProductImage productImage;

    @OneToOne(mappedBy = "productVariant")
    private LineItem lineItem;

    @ManyToOne
    @JoinColumn(name = "productId")
    private Product product;

}
