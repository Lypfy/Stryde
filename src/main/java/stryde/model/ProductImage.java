package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table( name = "productImages" )
@Getter
@Setter
public class ProductImage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long imageId;
    private String imageUrl;
    private boolean active = true;

    @OneToOne(mappedBy = "productImage")
    private ProductVariant productVariant;

}
