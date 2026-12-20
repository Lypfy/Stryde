package stryde.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(name = "addresses")
@Getter
@Setter
public class Address implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;
    private String city;
    private String district;
    private String street;
    private Boolean isDefault = false;

    @ManyToOne
    @JoinColumn(name = "userId")
    private User user;

}
