package stryde.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Cart implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<LineItem> lineItems;

    @OneToOne
    private User user;

    public Cart () {
        lineItems = new ArrayList();
    }

    public Cart(int id, List lineItems) {
        this.id = id;
        this.lineItems = new ArrayList(lineItems);
    }

    public int getId() {
        return id;
    }

    public List<LineItem> getCart() {
        return lineItems;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCart(List lineItems) {
        this.lineItems = lineItems;
    }


}
