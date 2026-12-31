package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import stryde.enums.variant.DeleteVariantResult;
import stryde.enums.variant.InsertVariantResult;
import stryde.enums.variant.UpdateVariantResult;
import stryde.model.Color;
import stryde.model.Product;
import stryde.model.ProductImage;
import stryde.model.ProductVariant;
import stryde.model.Size;
import stryde.util.DBUtil;

import java.math.BigDecimal;
import java.util.List;

public class ProductVariantDAO {
    public List<Color> getColors(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String query = "SELECT DISTINCT pv.color FROM ProductVariant pv " +
                       "WHERE pv.product.productId = :productId " +
                       "AND pv.product.active = true " +
                       "AND pv.active = true " +
                       "AND pv.color.active = true " +
                       "AND pv.size.active = true " +
                       "ORDER BY pv.color.name ASC";
        TypedQuery<Color> q = em.createQuery(query, Color.class);
        q.setParameter("productId", productId);

        List<Color> colors = null;

        try {
            colors = q.getResultList();
            if(colors != null){
                return colors;
            }
        } catch (NoResultException e){
            System.out.println(e);
        } finally {
            em.close();
        }
        return null;
    }

    public List<Size> getSizes(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String query = "SELECT DISTINCT pv.size FROM ProductVariant pv " +
                        "WHERE pv.product.productId = :productId " +
                        "AND pv.product.active = true " +
                        "AND pv.active = true " +
                        "AND pv.color.active = true " +
                        "AND pv.size.active = true " +
                        "ORDER BY pv.size.sizeValue ASC";
        TypedQuery<Size> q = em.createQuery(query, Size.class);
        q.setParameter("productId", productId);

        List<Size> sizes = null;

        try {
            sizes = q.getResultList();
            if(sizes != null){
                return sizes;
            }
        }catch (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return null;
    }

    public ProductImage  getProductImage(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        String Squery = "SELECT pv.productImage FROM ProductVariant pv " +
                        "WHERE pv.product.productId = :productId " + 
                        "AND pv.active = true " + 
                        "AND pv.productImage IS NOT NULL " + 
                        "AND pv.productImage.active = true";
        TypedQuery<ProductImage> q = em.createQuery(Squery, ProductImage.class);
        q.setParameter("productId", productId);
        q.setMaxResults(1); // chi tra ve mot anh dai dien
        ProductImage productImage = null;

        try {
            productImage = q.getSingleResult();
            if(productImage != null){
                return productImage;
            }
        }catch  (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }

        return null;
    }

    public List<ProductVariant> findByProductId(Long productId) {
        if (productId == null || productId <= 0) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                    "SELECT pv FROM ProductVariant pv " +
                    "LEFT JOIN FETCH pv.color " +
                    "LEFT JOIN FETCH pv.size " +
                    "LEFT JOIN FETCH pv.product " +
                    "LEFT JOIN FETCH pv.productImage " +
                    "WHERE pv.product.productId = :productId " +
                    "ORDER BY pv.color.name ASC, pv.size.sizeValue ASC, pv.variantId ASC",
                    ProductVariant.class
            ).setParameter("productId", productId).getResultList();
        }
        catch (Exception e) {
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
    }

    public ProductVariant getVariant (Long productId, Long sizeId, Long colorId ) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT pv FROM ProductVariant pv WHERE pv.product.productId = :productId " +
                "AND pv.size.sizeId = :sizeId AND pv.color.colorId = : colorId " ;
        TypedQuery<ProductVariant> q = em.createQuery(Squery, ProductVariant.class);
        q.setParameter("productId", productId);
        q.setParameter("sizeId", sizeId);
        q.setParameter("colorId", colorId);
        ProductVariant productVariant = null;

        try{
            productVariant = q.getSingleResult();
            return productVariant;
        }catch(NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }

        return null;
    }

    public ProductVariant getVariantForAdmin(Long variantId) {
        if (variantId == null || variantId <= 0) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                    "SELECT pv FROM ProductVariant pv " +
                    "LEFT JOIN FETCH pv.color " +
                    "LEFT JOIN FETCH pv.size " +
                    "LEFT JOIN FETCH pv.product " +
                    "LEFT JOIN FETCH pv.productImage " +
                    "WHERE pv.variantId = :variantId",
                    ProductVariant.class
            ).setParameter("variantId", variantId).getSingleResult();
        }
        catch (NoResultException e) {
            return null;
        }
        finally {
            em.close();
        }
    }

    private boolean existsCombination(EntityManager em, Long productId,
                                      Long colorId, Long sizeId, Long excludeVariantId) {
        String jpql = "SELECT COUNT(pv) FROM ProductVariant pv "
                + "WHERE pv.product.productId = :productId "
                + "AND pv.color.colorId = :colorId "
                + "AND pv.size.sizeId = :sizeId";
        if (excludeVariantId != null) {
            jpql += " AND pv.variantId <> :variantId";
        }
        TypedQuery<Long> q = em.createQuery(jpql, Long.class);
        q.setParameter("productId", productId);
        q.setParameter("colorId", colorId);
        q.setParameter("sizeId", sizeId);
        if (excludeVariantId != null) {
            q.setParameter("variantId", excludeVariantId);
        }
        return q.getSingleResult() > 0;
    }

    public InsertVariantResult insert(Long productId, Long colorId, Long sizeId,
                                      BigDecimal priceAdjustment, int stockQuantity) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Product product = em.find(Product.class, productId);
            if (product == null) {
                return InsertVariantResult.PRODUCT_NOT_FOUND;
            }
            Color color = em.find(Color.class, colorId);
            if (color == null || !color.isActive()) {
                return InsertVariantResult.COLOR_INVALID;
            }
            Size size = em.find(Size.class, sizeId);
            if (size == null || !size.isActive()) {
                return InsertVariantResult.SIZE_INVALID;
            }
            BigDecimal basePrice = product.getBasePrice() != null ? product.getBasePrice() : BigDecimal.ZERO;
            if (basePrice.add(priceAdjustment).compareTo(BigDecimal.ZERO) < 0) {
                return InsertVariantResult.PRICE_INVALID;
            }
            if (existsCombination(em, productId, colorId, sizeId, null)) {
                return InsertVariantResult.COMBINATION_EXISTS;
            }

            ProductVariant variant = new ProductVariant();
            variant.setProduct(product);
            variant.setColor(color);
            variant.setSize(size);
            variant.setPriceAdjustment(priceAdjustment);
            variant.setStockQuantity(stockQuantity);
            variant.setActive(true);
            em.persist(variant);
            trans.commit();
            return InsertVariantResult.SUCCESS;
        } catch (Exception e) {
            System.out.println(e);
            return InsertVariantResult.FAILED;
        } finally {
            try {
                if (trans.isActive()) {
                    trans.rollback();
                }
            } finally {
                em.close();
            }
        }
    }

    public UpdateVariantResult update(Long productId, Long variantId, Long colorId, Long sizeId,
                                      BigDecimal priceAdjustment, int stockQuantity) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            ProductVariant variant = em.find(ProductVariant.class, variantId, LockModeType.PESSIMISTIC_WRITE);
            if (variant == null || variant.getProduct() == null
                    || (productId != null && !productId.equals(variant.getProduct().getProductId()))) {
                return UpdateVariantResult.NOT_FOUND;
            }

            Color color = em.find(Color.class, colorId);
            boolean sameColor = variant.getColor() != null && colorId.equals(variant.getColor().getColorId());
            if (color == null || (!sameColor && !color.isActive())) {
                return UpdateVariantResult.COLOR_INVALID;
            }

            Size size = em.find(Size.class, sizeId);
            boolean sameSize = variant.getSize() != null && sizeId.equals(variant.getSize().getSizeId());
            if (size == null || (!sameSize && !size.isActive())) {
                return UpdateVariantResult.SIZE_INVALID;
            }

            BigDecimal basePrice = variant.getProduct().getBasePrice() != null
                    ? variant.getProduct().getBasePrice()
                    : BigDecimal.ZERO;
            if (basePrice.add(priceAdjustment).compareTo(BigDecimal.ZERO) < 0) {
                return UpdateVariantResult.PRICE_INVALID;
            }
            if (existsCombination(em, variant.getProduct().getProductId(), colorId, sizeId, variantId)) {
                return UpdateVariantResult.COMBINATION_EXISTS;
            }

            variant.setColor(color);
            variant.setSize(size);
            variant.setPriceAdjustment(priceAdjustment);
            variant.setStockQuantity(stockQuantity);
            trans.commit();
            return UpdateVariantResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return UpdateVariantResult.FAILED;
        }
        finally {
            try {
                if (trans.isActive()) {
                    trans.rollback();
                }
            }
            finally {
                em.close();
            }
        }
    }

    public UpdateVariantResult updateStock(Long productId, Long variantId, int stockQuantity) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            ProductVariant variant = em.find(ProductVariant.class, variantId, LockModeType.PESSIMISTIC_WRITE);
            if (variant == null || variant.getProduct() == null
                    || (productId != null && !productId.equals(variant.getProduct().getProductId()))) {
                return UpdateVariantResult.NOT_FOUND;
            }
            variant.setStockQuantity(stockQuantity);
            trans.commit();
            return UpdateVariantResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return UpdateVariantResult.FAILED;
        }
        finally {
            try {
                if (trans.isActive()) {
                    trans.rollback();
                }
            }
            finally {
                em.close();
            }
        }
    }

    public UpdateVariantResult deactivate(Long productId, Long variantId) {
        return setActive(productId, variantId, false);
    }

    public UpdateVariantResult activate(Long productId, Long variantId) {
        return setActive(productId, variantId, true);
    }

    private UpdateVariantResult setActive(Long productId, Long variantId, boolean active) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            ProductVariant variant = em.find(ProductVariant.class, variantId, LockModeType.PESSIMISTIC_WRITE);
            if (variant == null || variant.getProduct() == null
                    || (productId != null && !productId.equals(variant.getProduct().getProductId()))) {
                return UpdateVariantResult.NOT_FOUND;
            }
            variant.setActive(active);
            trans.commit();
            return UpdateVariantResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return UpdateVariantResult.FAILED;
        }
        finally {
            try {
                if (trans.isActive()) {
                    trans.rollback();
                }
            }
            finally {
                em.close();
            }
        }
    }

    public DeleteVariantResult delete(Long productId, Long variantId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            ProductVariant variant = em.find(ProductVariant.class, variantId, LockModeType.PESSIMISTIC_WRITE);
            if (variant == null || variant.getProduct() == null
                    || (productId != null && !productId.equals(variant.getProduct().getProductId()))) {
                return DeleteVariantResult.NOT_FOUND;
            }
            Long lineItemCount = em.createQuery(
                    "SELECT COUNT(li) FROM LineItem li WHERE li.productVariant.variantId = :variantId",
                    Long.class
            ).setParameter("variantId", variantId).getSingleResult();
            if (lineItemCount > 0) {
                return DeleteVariantResult.HAS_LINE_ITEMS;
            }
            em.remove(variant);
            trans.commit();
            return DeleteVariantResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return DeleteVariantResult.FAILED;
        }
        finally {
            try {
                if (trans.isActive()) {
                    trans.rollback();
                }
            }
            finally {
                em.close();
            }
        }
    }
}
