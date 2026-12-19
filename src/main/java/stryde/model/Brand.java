package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "brands")
@Getter
@Setter
public class Brand implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long brandId;
    private String name;
    private String logoUrl;
    private boolean active = true;

    @OneToMany(mappedBy = "brand" , fetch = FetchType.LAZY,  cascade = CascadeType.ALL)
    private List<Product> products ;
}
