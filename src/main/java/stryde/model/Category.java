package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table( name = "categories" )
@Getter
@Setter
public class Category implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long caterogryId;
    private String name;
    private String description;
    private boolean active = true;

    @ManyToMany(mappedBy = "categories")
    private List<Product> products ;
}
