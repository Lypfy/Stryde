package stryde.service;

import jakarta.persistence.EntityManager;
import stryde.dao.ProductVariantDAO;
import stryde.model.Color;
import stryde.model.ProductImage;
import stryde.model.Size;
import stryde.util.DBUtil;

import java.util.List;

public class ProductVariantService {
    private final ProductVariantDAO productVariantDAO = new ProductVariantDAO();
    public List<Size>  getSize(Integer productId) {
        if(productId==null){
            return null;
        }else{
            return productVariantDAO.getSizes(productId);
        }
    }

    public List<Color>  getColor(Integer productId) {
        if(productId==null){
            return null;
        }else {
            return productVariantDAO.getColors(productId);
        }
    }

    public ProductImage  getProductImage(Integer productId) {
        if(productId==null){
            return null;
        }else {
            return productVariantDAO.getProductImage(productId);
        }
    }
}
