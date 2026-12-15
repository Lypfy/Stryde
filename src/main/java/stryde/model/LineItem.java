package stryde.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
public class LineItem implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @OneToOne
    private ProductVariant productVariant ;

    private int quantity;

    @ManyToOne
    private Cart cart;

    public LineItem() {}

    public LineItem(int id, ProductVariant productVariant, int quantity) {
        this.id = id;
        this.productVariant = productVariant;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public ProductVariant getProductVariant() {
        return productVariant;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setProductVariant(ProductVariant productVariant) {
        this.productVariant = productVariant;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
