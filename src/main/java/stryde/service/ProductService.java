package stryde.service;

import stryde.dao.ProductDao;
import stryde.model.Product;
import stryde.model.ProductVariant;

import java.util.List;

public class ProductService {
    private final ProductDao productDAO = new ProductDao();
    public Product  getProductById(Long productId) {
        if( productId == null) {
            return null;
        }else {
            return productDAO.getProductById(productId);
        }
    }

    public List<ProductVariant> getProductVariants(Long productId) {
        if( productId == null) {
            return null;
        }else {
            return productDAO.getProductVariants(productId);
        }
    }

    public List<Product> getRelatedProducts(Long productId) {
        if( productId == null) {
            return null;
        }else {
            return productDAO.getRelatedProducts(productId);
        }

    }
}
