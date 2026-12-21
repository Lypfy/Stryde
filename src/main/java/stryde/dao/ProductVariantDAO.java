package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import stryde.model.Color;
import stryde.model.ProductImage;
import stryde.model.Size;
import stryde.util.DBUtil;

import java.util.List;

public class ProductVariantDAO {
    public List<Color> getColors(Integer productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String query = "SELECT DISTINCT pv.color FROM ProductVariant pv WHERE pv.product.productId = :productId " +
                "AND pv.active = true";
        TypedQuery<Color> q = em.createQuery(query, Color.class);
        q.setParameter("productId", productId);

        List<Color> colors = null;

        try {
            colors = q.getResultList();
            if(colors != null){
                return colors;
            }
        }catch (NoResultException e){
            System.out.println(e);
        }finally {
            em.close();
        }
        return null;
    }

    public List<Size> getSizes(Integer productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String query = "SELECT DISTINCT pv.size FROM ProductVariant pv WHERE pv.product.productId = :productId " +
                "AND pv.active = true";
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

    public ProductImage  getProductImage(Integer productId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        String Squery = "SELECT pv.productImage FROM ProductVariant pv WHERE pv.product.productId = :productId AND pv.active = true";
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
}
