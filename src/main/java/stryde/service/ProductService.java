package stryde.service;

import stryde.dao.ProductDao;
import stryde.model.Product;
import stryde.model.ProductVariant;

import java.util.List;

public class ProductService {
    private final ProductDao productDAO = new ProductDao();
    public Product  getProductById(Integer productId) {
        if( productId == null) {
            return null;
        }else {
            return productDAO.getProductById(productId);
        }
    }

    public List<ProductVariant> getProductVariants(Integer productId) {
        if( productId == null) {
            return null;
        }else {
            return productDAO.getProductVariants(productId);
        }
    }

    public List<Product> getRelatedProducts(Integer productId) {
        if( productId == null) {
            return null;
        }else {
            return productDAO.getRelatedProducts(productId);
        }

    }
}
