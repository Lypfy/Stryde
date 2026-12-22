package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import stryde.model.Product;
import stryde.model.ProductVariant;
import stryde.model.Size;
import stryde.util.DBUtil;

import java.util.List;

public class ProductDao {
    public Product getProductById(Integer productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String Squery = "SELECT p FROM Product p WHERE p.productId = :productId";
        TypedQuery<Product> query = em.createQuery(Squery, Product.class);
        query.setParameter("productId", productId);

        Product product = null;

        try{
            product =  query.getSingleResult() ;
            if(product != null){
                return product;
            }
        }catch(NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }

        return null;
    }

    public List<ProductVariant> getProductVariants(Integer productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String query = "SELECT DISTINCT p.productVariants FROM Product p WHERE p.productId = :productId " +
                "AND p.active = true";
        TypedQuery<ProductVariant> q = em.createQuery(query, ProductVariant.class);
        q.setParameter("productId", productId);

        List<ProductVariant> productVariants = null;

        try {
            productVariants = q.getResultList();
            if(productVariants != null){
                return productVariants;
            }
        }catch (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return null;
    }

    public List<Product> getRelatedProducts(Integer productId) {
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
}
