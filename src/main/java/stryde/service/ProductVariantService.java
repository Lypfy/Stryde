package stryde.service;

import stryde.dao.ProductVariantDAO;
import stryde.enums.variant.DeleteVariantResult;
import stryde.enums.variant.InsertVariantResult;
import stryde.enums.variant.UpdateVariantResult;
import stryde.model.Color;
import stryde.model.ProductImage;
import stryde.model.ProductVariant;
import stryde.model.Size;

import java.math.BigDecimal;
import java.util.List;

public class ProductVariantService {
    private static final BigDecimal MAX_ABS_PRICE_ADJUSTMENT = new BigDecimal("9999999999.99");
    private final ProductVariantDAO productVariantDAO = new ProductVariantDAO();

    public List<Size> getSize(Long productId) {
        if (productId == null) {
            return null;
        }
        return productVariantDAO.getSizes(productId);
    }

    public List<Color> getColor(Long productId) {
        if (productId == null) {
            return null;
        }
        return productVariantDAO.getColors(productId);
    }

    public ProductImage getProductImage(Long productId) {
        if (productId == null) {
            return null;
        }
        return productVariantDAO.getProductImage(productId);
    }

    public List<ProductVariant> findByProductId(Long productId) {
        if (productId == null || productId <= 0) {
            return null;
        }
        return productVariantDAO.findByProductId(productId);
    }

    public ProductVariant getVariantForAdmin(Long variantId) {
        if (variantId == null || variantId <= 0) {
            return null;
        }
        return productVariantDAO.getVariantForAdmin(variantId);
    }

    public ProductVariant getVariant(Long productId , Long sizeId, Long colorId ) {
        if(productId == null ) {
            return null;
        }
        return productVariantDAO.getVariant(productId, sizeId, colorId);
    }

    private boolean isInvalidPriceAdjustment(BigDecimal priceAdjustment) {
        return priceAdjustment == null
                || priceAdjustment.abs().compareTo(MAX_ABS_PRICE_ADJUSTMENT) > 0;
    }

    public InsertVariantResult insertVariant(Long productId, Long colorId, Long sizeId,
                                             BigDecimal priceAdjustment, int stockQuantity) {
        if (productId == null || productId <= 0) {
            return InsertVariantResult.PRODUCT_NOT_FOUND;
        }
        if (colorId == null || colorId <= 0) {
            return InsertVariantResult.COLOR_INVALID;
        }
        if (sizeId == null || sizeId <= 0) {
            return InsertVariantResult.SIZE_INVALID;
        }
        if (isInvalidPriceAdjustment(priceAdjustment)) {
            return InsertVariantResult.PRICE_INVALID;
        }
        if (stockQuantity < 0) {
            return InsertVariantResult.STOCK_INVALID;
        }
        return productVariantDAO.insert(productId, colorId, sizeId, priceAdjustment, stockQuantity);
    }

    public UpdateVariantResult updateVariant(Long productId, Long variantId, Long colorId, Long sizeId,
                                             BigDecimal priceAdjustment, int stockQuantity) {
        if (variantId == null || variantId <= 0) {
            return UpdateVariantResult.ID_INVALID;
        }
        if (colorId == null || colorId <= 0) {
            return UpdateVariantResult.COLOR_INVALID;
        }
        if (sizeId == null || sizeId <= 0) {
            return UpdateVariantResult.SIZE_INVALID;
        }
        if (isInvalidPriceAdjustment(priceAdjustment)) {
            return UpdateVariantResult.PRICE_INVALID;
        }
        if (stockQuantity < 0) {
            return UpdateVariantResult.STOCK_INVALID;
        }
        return productVariantDAO.update(productId, variantId, colorId, sizeId, priceAdjustment, stockQuantity);
    }

    public UpdateVariantResult updateStock(Long productId, Long variantId, int stockQuantity) {
        if (variantId == null || variantId <= 0) {
            return UpdateVariantResult.ID_INVALID;
        }
        if (stockQuantity < 0) {
            return UpdateVariantResult.STOCK_INVALID;
        }
        return productVariantDAO.updateStock(productId, variantId, stockQuantity);
    }

    public UpdateVariantResult changeVariantStatus(Long productId, Long variantId, boolean active) {
        if (variantId == null || variantId <= 0) {
            return UpdateVariantResult.ID_INVALID;
        }
        return active
                ? productVariantDAO.activate(productId, variantId)
                : productVariantDAO.deactivate(productId, variantId);
    }

    public DeleteVariantResult deleteVariant(Long productId, Long variantId) {
        if (variantId == null || variantId <= 0) {
            return DeleteVariantResult.ID_INVALID;
        }
        return productVariantDAO.delete(productId, variantId);
    }
}
