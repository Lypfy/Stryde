package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import stryde.enums.product.DeleteProductResult;
import stryde.enums.product.InsertProductResult;
import stryde.enums.product.UpdateProductResult;
import stryde.model.Brand;
import stryde.model.Product;
import stryde.model.ProductVariant;
import stryde.util.DBUtil;
import stryde.model.Category;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public class ProductDao {
    public Product getProductById(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT p FROM Product p WHERE p.productId = :productId";
        TypedQuery<Product> query = em.createQuery(Squery, Product.class);
        query.setParameter("productId", productId);

        Product product = null;

        try {
            product =  query.getSingleResult() ;
            if (product != null){
                return product;
            }
        } catch(NoResultException e){
            System.out.println(e);
        } finally {
            em.close();
        }

        return null;
    }

    public List<ProductVariant> getProductVariants(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<ProductVariant> q = em.createQuery(
                "SELECT pv FROM ProductVariant pv " +
                "JOIN FETCH pv.color c " +
                "JOIN FETCH pv.size s " +
                "LEFT JOIN FETCH pv.productImage img " +
                "WHERE pv.product.productId = :productId " +
                "AND pv.product.active = true " +
                "AND pv.active = true " + 
                "AND c.active = true " +
                "AND s.active = true " +
                "ORDER BY c.name ASC, s.sizeValue ASC",
                ProductVariant.class
            );
            q.setParameter("productId", productId);
            return q.getResultList();
        } catch (Exception e) {
            System.out.println(e);
            return List.of();
        } finally {
            em.close();
        }
    }

    public List<Product> getRelatedProducts(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        String Squery = "SELECT DISTINCT p FROM Product p " +
                "JOIN p.categories c " +
                "WHERE c IN (SELECT c2 FROM Product p2 " +
                "JOIN p2.categories c2 " +
                "WHERE p2.productId = :productId) " +
                "AND p.productId <> :productId " +
                "ORDER BY p.productId ASC ";
        TypedQuery<Product> query = em.createQuery(Squery, Product.class);
        query.setParameter("productId", productId);
        query.setMaxResults(3);
        List<Product> products = null;

        try {
            products = query.getResultList();
            if(products != null){
                return products;
            }
        }catch (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return null;
    }

    public Product getProductForAdmin(Long productId) {
        if (productId == null || productId <= 0) {
            return null;
        }

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Product> query = em.createQuery(
                "SELECT DISTINCT p FROM Product p " +
                "LEFT JOIN FETCH p.brand " +
                "LEFT JOIN FETCH p.categories " +
                "WHERE p.productId = :productId",
                Product.class
            );
            query.setParameter("productId", productId);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    private String buildAdminWhere(String keyword, Long brandId, Long categoryId, Boolean active) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (keyword != null && !keyword.trim().isEmpty()) {
            where.append(" AND LOWER(p.name) LIKE LOWER(:keyword)");
        }

        if (brandId != null && brandId > 0) {
            where.append(" AND p.brand.brandId = :brandId");
        }

        if (categoryId != null && categoryId > 0) {
            where.append(" AND EXISTS (SELECT 1 FROM Product p2 JOIN p2.categories c ")
                 .append("WHERE p2 = p AND c.categoryId = :categoryId)");
        }

        if (active != null) {
            where.append(" AND p.active = :active");
        }

        return where.toString();
    }

    private void bindAdminParams(TypedQuery<?> query, String keyword, Long brandId,
                                Long categoryId, Boolean active) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.setParameter("keyword", "%" + keyword.trim() + "%");
        }
        
        if (brandId != null && brandId > 0) {
            query.setParameter("brandId", brandId);
        }

        if (categoryId != null && categoryId > 0) {
            query.setParameter("categoryId", categoryId);
        }

        if (active != null) {
            query.setParameter("active", active);
        }
    }

    public List<Product> findAdminProducts(String keyword, Long brandId, Long categoryId,
                                            Boolean active, int page, int pageSize) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT p FROM Product p"
                        + buildAdminWhere(keyword, brandId, categoryId, active)
                        + " ORDER BY p.productId DESC";
            TypedQuery<Product> query = em.createQuery(jpql, Product.class);
            bindAdminParams(query, keyword, brandId, categoryId, active);
            query.setFirstResult((page - 1) * pageSize);
            query.setMaxResults(pageSize);

            List<Product> products = query.getResultList();
            for (Product p : products) {
                if (p.getCategories() != null) {
                    p.getCategories().size();
                }
            }
            return products;
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public long countAdminProducts(String keyword, Long brandId, Long categoryId, Boolean active) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT COUNT(p) FROM Product p"
                        + buildAdminWhere(keyword, brandId, categoryId, active);
            TypedQuery<Long> query = em.createQuery(jpql, Long.class);
            bindAdminParams(query, keyword, brandId, categoryId, active);
            return query.getSingleResult();
        } catch (Exception e) {
            System.out.println(e);
            return -1L;
        } finally {
            em.close();
        }
    }

    private List<Category> loadCategories(EntityManager em, List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> uniqueIds = new ArrayList<>(new LinkedHashSet<>(categoryIds));
        return em.createQuery(
                "SELECT c FROM Category c WHERE c.categoryId IN :ids",
                Category.class
        ).setParameter("ids", uniqueIds).getResultList();
    }

    // Cac ham phuc vu hien thi ProductCustomer
    private String buildCustomerWhere(String keyword, Long categoryId, List<Long> brandIds, List<Long> colorIds,
                                      String priceRange, BigDecimal minPrice, BigDecimal maxPrice) {
        StringBuilder where = new StringBuilder(" WHERE p.active = true AND (p.brand IS NULL OR p.brand.active = true)");
        if (keyword != null && !keyword.trim().isEmpty()) {
            where.append(" AND LOWER(p.name) LIKE LOWER(:keyword)");
        }

        if (categoryId != null && categoryId > 0) {
            where.append(" AND EXISTS (SELECT 1 FROM Product p2 JOIN p2.categories c ").append("WHERE p2 = p AND c.categoryId = :categoryId AND c.active = true)");
        }

        if (brandIds != null && !brandIds.isEmpty()) {
            where.append(" AND p.brand.brandId IN :brandIds");
        }

        if (colorIds != null && !colorIds.isEmpty()) {
            where.append(" AND EXISTS (SELECT 1 FROM ProductVariant pv ")
                .append("WHERE pv.product = p AND pv.active = true ")
                .append("AND pv.color.active = true AND pv.color.colorId IN :colorIds)");
        }

        if (minPrice != null || maxPrice != null) {
            if (minPrice != null) {
                where.append(" AND p.basePrice >= :minPrice");
            }
            if (maxPrice != null) {
                where.append(" AND p.basePrice <= :maxPrice");
            }
        }
        else if ("under-1m".equals(priceRange)) {
            where.append(" AND p.basePrice < :price1m");
        }
        else if ("1m-2m".equals(priceRange)) {
            where.append(" AND p.basePrice >= :price1m AND p.basePrice <= :price2m");
        }
        else if ("over-2m".equals(priceRange)) {
            where.append(" AND p.basePrice > :price2m");
        }

        return where.toString();
    }

    private void bindCustomerParams(TypedQuery<?> query, String keyword, Long categoryId, List<Long> brandIds,
                                    List<Long> colorIds, String priceRange, BigDecimal minPrice, BigDecimal maxPrice) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.setParameter("keyword", "%" + keyword.trim() + "%");
        }

        if (categoryId != null && categoryId > 0) {
            query.setParameter("categoryId", categoryId);
        }

        if (brandIds != null && !brandIds.isEmpty()) {
            query.setParameter("brandIds", brandIds);
        }

        if (colorIds != null && !colorIds.isEmpty()) {
            query.setParameter("colorIds", colorIds);
        }

        if (minPrice != null || maxPrice != null) {
            if (minPrice != null) {
                query.setParameter("minPrice", minPrice);
            }
            if (maxPrice != null) {
                query.setParameter("maxPrice", maxPrice);
            }
        }
        else if ("under-1m".equals(priceRange)) {
            query.setParameter("price1m", new BigDecimal("1000000"));
        }
        else if ("1m-2m".equals(priceRange)) {
            query.setParameter("price1m", new BigDecimal("1000000"));
            query.setParameter("price2m", new BigDecimal("2000000"));
        }
        else if ("over-2m".equals(priceRange)) {
            query.setParameter("price2m", new BigDecimal("2000000"));
        }
    }

    private String buildCustomerOrderBy(String sort) {
        if ("price-asc".equals(sort)) {
            return " ORDER BY p.basePrice ASC, p.productId DESC";
        }

        if ("price-desc".equals(sort)) {
            return " ORDER BY p.basePrice DESC, p.productId DESC";
        }

        return " ORDER BY p.productId DESC";
    }

    public List<Product> findCustomerProducts(String keyword, Long categoryId, List<Long> brandIds, List<Long> colorIds,
                                              String priceRange, BigDecimal minPrice, BigDecimal maxPrice,
                                              String sort, int page, int pageSize) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT p.productId, p.name, p.basePrice, b.name "
                        + "FROM Product p LEFT JOIN p.brand b"
                        + buildCustomerWhere(keyword, categoryId, brandIds, colorIds, priceRange, minPrice, maxPrice)
                        + buildCustomerOrderBy(sort);

            TypedQuery<Object[]> query = em.createQuery(jpql, Object[].class);
            bindCustomerParams(query, keyword, categoryId, brandIds, colorIds, priceRange, minPrice, maxPrice);
            query.setFirstResult((page - 1) * pageSize);
            query.setMaxResults(pageSize);

            List<Object[]> rows = query.getResultList();
            List<Product> products = new ArrayList<>(rows.size());
            for (Object[] row : rows) {
                Product p = new Product();
                p.setProductId((Long) row[0]);
                p.setName((String) row[1]);
                p.setBasePrice((BigDecimal) row[2]);
                if (row[3] != null) {
                    Brand b = new Brand();
                    b.setName((String) row[3]);
                    p.setBrand(b);
                }
                products.add(p);
            }
            return products;
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public Map<Long, String> findProductThumbnails(List<Long> productIds) {
        Map<Long, String> thumbnails = new HashMap<>();
        if (productIds == null || productIds.isEmpty()) {
            return thumbnails;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                    "SELECT pv.product.productId, img.imageUrl " +
                    "FROM ProductVariant pv " +
                    "JOIN pv.productImage img " +
                    "WHERE pv.product.productId IN :productIds " +
                    "AND pv.active = true " +
                    "AND img.active = true " +
                    "AND img.imageUrl IS NOT NULL " +
                    "ORDER BY pv.product.productId ASC, pv.variantId ASC",
                    Object[].class
            ).setParameter("productIds", productIds).getResultList();

            for (Object[] row : rows) {
                Long pid = (Long) row[0];
                String url = (String) row[1];
                if (url != null && !url.isBlank()) {
                    thumbnails.putIfAbsent(pid, url);
                }
            }
            return thumbnails;
        } catch (Exception e) {
            System.out.println(e);
            return thumbnails;
        } finally {
            em.close();
        }
    }

    public long countCustomerProducts(String keyword, Long categoryId, List<Long> brandIds, List<Long> colorIds,
                                      String priceRange, BigDecimal minPrice, BigDecimal maxPrice) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT COUNT(p) FROM Product p"
                        + buildCustomerWhere(keyword, categoryId, brandIds, colorIds, priceRange, minPrice, maxPrice);
            TypedQuery<Long> query = em.createQuery(jpql, Long.class);
            bindCustomerParams(query, keyword, categoryId, brandIds, colorIds, priceRange, minPrice, maxPrice);
            return query.getSingleResult();
        } catch (Exception e) {
            System.out.println(e);
            return -1L;
        } finally {
            em.close();
        }
    }
    // =========================

    public InsertProductResult insert(Product product, Long brandId, List<Long> categoryIds) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Brand brand = em.find(Brand.class, brandId);
            if (brand == null) {
                return InsertProductResult.BRAND_INVALID;
            }
            product.setBrand(brand);
            product.setCategories(loadCategories(em, categoryIds));
            em.persist(product);
            trans.commit();
            return InsertProductResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return InsertProductResult.FAILED;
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

    public UpdateProductResult update(Long productId, String name, String description,
                                      BigDecimal basePrice, Long brandId, List<Long> categoryIds) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Product product = em.find(Product.class, productId, LockModeType.PESSIMISTIC_WRITE);
            if (product == null) {
                return UpdateProductResult.NOT_FOUND;
            }
            Brand brand = em.find(Brand.class, brandId);
            if (brand == null) {
                return UpdateProductResult.BRAND_INVALID;
            }
            product.setName(name);
            product.setDescription(description);
            product.setBasePrice(basePrice);
            product.setBrand(brand);
            product.setCategories(loadCategories(em, categoryIds));
            trans.commit();
            return UpdateProductResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return UpdateProductResult.FAILED;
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

    public UpdateProductResult deactivate(Long productId) {
        return setActive(productId, false);
    }

    public UpdateProductResult activate(Long productId) {
        return setActive(productId, true);
    }

    private UpdateProductResult setActive(Long productId, boolean active) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Product product = em.find(Product.class, productId, LockModeType.PESSIMISTIC_WRITE);
            if (product == null) {
                return UpdateProductResult.NOT_FOUND;
            }
            product.setActive(active);
            trans.commit();
            return UpdateProductResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return UpdateProductResult.FAILED;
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

    public DeleteProductResult delete(Long productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Product product = em.find(Product.class, productId, LockModeType.PESSIMISTIC_WRITE);
            if (product == null) {
                return DeleteProductResult.NOT_FOUND;
            }
            
            Long lineItemCount = em.createQuery(
                    "SELECT COUNT(li) FROM LineItem li WHERE li.productVariant.product.productId = :productId",
                    Long.class
            ).setParameter("productId", productId).getSingleResult();
            if (lineItemCount > 0) {
                return DeleteProductResult.HAS_LINE_ITEMS;
            }
            if (product.getCategories() != null) {
                product.getCategories().clear();
            }
            em.remove(product);
            trans.commit();
            return DeleteProductResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return DeleteProductResult.FAILED;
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
}
