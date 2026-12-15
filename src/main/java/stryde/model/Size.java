package stryde.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "sizes")
@Getter
@Setter
public class Size {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sizeId;
    private int sizevalue;

    @OneToMany(mappedBy = "size" , fetch = FetchType.LAZY,  cascade = CascadeType.ALL)
    private List<ProductVariant> productVariants;
}
