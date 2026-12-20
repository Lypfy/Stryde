package stryde.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import stryde.enums.UserRole;

import java.io.Serializable;
import java.util.List;

import static stryde.enums.UserRole.USER;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private UserRole role = USER;
    private boolean active = true;

    @OneToMany(mappedBy = "user" , fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Address> addresses;

    @OneToMany(mappedBy = "user" , fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Order> orders;

    @OneToOne(mappedBy = "user")
    private Cart cart;

    public User() {

    }

    public User(String fullName, String email, String password, String phone) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phone = phone;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    @OneToMany(mappedBy = "users", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<CouponOfUser>  couponOfUsers;

}
