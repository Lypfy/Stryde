package stryde.service;

import stryde.dao.ProductDao;
import stryde.enums.product.DeleteProductResult;
import stryde.enums.product.InsertProductResult;
import stryde.enums.product.UpdateProductResult;
import stryde.model.Product;
import stryde.model.ProductVariant;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ProductService {
    private static final BigDecimal MAX_BASE_PRICE = new BigDecimal("9999999999.99");
    private final ProductDao productDAO = new ProductDao();

    public Product getProductById(Long productId) {
        if (productId == null) {
            return null;
        }
        return productDAO.getProductById(productId);
    }

    public List<ProductVariant> getProductVariants(Long productId) {
        if (productId == null) {
            return null;
        }
        return productDAO.getProductVariants(productId);
    }

    public List<Product> getRelatedProducts(Long productId) {
        if (productId == null) {
            return null;
        }
        return productDAO.getRelatedProducts(productId);
    }

    public Product getProductForAdmin(Long productId) {
        if (productId == null || productId <= 0) {
            return null;
        }
        return productDAO.getProductForAdmin(productId);
    }

    public List<Product> findAdminProducts(String keyword, Long brandId, Long categoryId,
                                           Boolean active, int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 10;
        }
        return productDAO.findAdminProducts(keyword, brandId, categoryId, active, page, pageSize);
    }

    public long countAdminProducts(String keyword, Long brandId, Long categoryId, Boolean active) {
        return productDAO.countAdminProducts(keyword, brandId, categoryId, active);
    }

    public List<Product> findCustomerProducts(String keyword, Long categoryId, List<Long> brandIds, List<Long> colorIds,
                                              String priceRange, BigDecimal minPrice, BigDecimal maxPrice,
                                              String sort, int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 9;
        }
        return productDAO.findCustomerProducts(keyword, categoryId, brandIds, colorIds,
                priceRange, minPrice, maxPrice, sort, page, pageSize);
    }

    public long countCustomerProducts(String keyword, Long categoryId, List<Long> brandIds, List<Long> colorIds,
                                      String priceRange, BigDecimal minPrice, BigDecimal maxPrice) {
        return productDAO.countCustomerProducts(keyword, categoryId, brandIds, colorIds,
                priceRange, minPrice, maxPrice);
    }

    public Map<Long, String> findProductThumbnails(List<Long> productIds) {
        return productDAO.findProductThumbnails(productIds);
    }

    private boolean isInvalidName(String name) {
        return name.isEmpty() || name.length() > 255;
    }

    private boolean isInvalidPrice(BigDecimal basePrice) {
        return basePrice == null
                || basePrice.compareTo(BigDecimal.ZERO) < 0
                || basePrice.compareTo(MAX_BASE_PRICE) > 0;
    }

    private boolean isInvalidBrandId(Long brandId) {
        return brandId == null || brandId <= 0;
    }

    private boolean hasInvalidCategoryIds(List<Long> categoryIds) {
        if (categoryIds == null) {
            return false;
        }
        for (Long id : categoryIds) {
            if (id == null || id <= 0) {
                return true;
            }
        }
        return false;
    }

    public InsertProductResult insertProduct(String name, String description, BigDecimal basePrice,
                                             Long brandId, List<Long> categoryIds) {
        name = name == null ? "" : name.trim();
        description = description == null ? "" : description.trim();

        if (isInvalidName(name)) {
            return InsertProductResult.NAME_INVALID;
        }
        if (isInvalidPrice(basePrice)) {
            return InsertProductResult.PRICE_INVALID;
        }
        if (isInvalidBrandId(brandId)) {
            return InsertProductResult.BRAND_INVALID;
        }
        if (hasInvalidCategoryIds(categoryIds)) {
            return InsertProductResult.CATEGORY_INVALID;
        }

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setBasePrice(basePrice);
        product.setActive(true);
        return productDAO.insert(product, brandId, categoryIds);
    }

    public UpdateProductResult updateProduct(Long productId, String name, String description,
                                             BigDecimal basePrice, Long brandId, List<Long> categoryIds) {
        if (productId == null || productId <= 0) {
            return UpdateProductResult.ID_INVALID;
        }
        name = name == null ? "" : name.trim();
        description = description == null ? "" : description.trim();

        if (isInvalidName(name)) {
            return UpdateProductResult.NAME_INVALID;
        }
        if (isInvalidPrice(basePrice)) {
            return UpdateProductResult.PRICE_INVALID;
        }
        if (isInvalidBrandId(brandId)) {
            return UpdateProductResult.BRAND_INVALID;
        }
        if (hasInvalidCategoryIds(categoryIds)) {
            return UpdateProductResult.CATEGORY_INVALID;
        }

        return productDAO.update(productId, name, description, basePrice, brandId, categoryIds);
    }

    public UpdateProductResult changeProductStatus(Long productId, boolean active) {
        if (productId == null || productId <= 0) {
            return UpdateProductResult.ID_INVALID;
        }
        return active ? productDAO.activate(productId) : productDAO.deactivate(productId);
    }

    public DeleteProductResult deleteProduct(Long productId) {
        if (productId == null || productId <= 0) {
            return DeleteProductResult.ID_INVALID;
        }
        return productDAO.delete(productId);
    }
}
