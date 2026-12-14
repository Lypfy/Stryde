package stryde.model;

public class LineItem {
    private String id;
    private ProductVariant productVariant ;
    private int quantity;

    public LineItem() {}

    public LineItem(String id, ProductVariant productVariant, int quantity) {
        this.id = id;
        this.productVariant = productVariant;
        this.quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public ProductVariant getProductVariant() {
        return productVariant;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setProductVariant(ProductVariant productVariant) {
        this.productVariant = productVariant;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
