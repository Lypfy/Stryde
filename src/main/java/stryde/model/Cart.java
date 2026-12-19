package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "carts")
@Getter
@Setter
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cartId;
    private boolean active;

    @OneToMany(mappedBy = "cart" , fetch = FetchType.EAGER , cascade = CascadeType.ALL)
    private List<LineItem> lineItems;

    @OneToOne
    @JoinColumn(name = "userId")
    private User user;

}
