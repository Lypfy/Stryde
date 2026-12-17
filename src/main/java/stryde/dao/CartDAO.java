package stryde.dao;

import jakarta.persistence.*;
import stryde.model.LineItem;
import stryde.util.DBUtil;

import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public boolean remove(Long id){
        EntityManager em =  DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        String sQuery = "DELETE FROM Cart c WHERE c.cartId = :cartId";
        Query q = em.createQuery(sQuery);
        q.setParameter("cartId", id );
        boolean count = false;
        try {
            trans.begin();
            int value = q.executeUpdate();
            if(value != 0){
                count = true;
            }
            trans.commit();
        } catch (Exception ex) {
            trans.rollback();
            System.out.println(ex);
        } finally {
            em.close();
        }
        return count;
    }

    public List<LineItem> getListLineItems (Long userId) {
        EntityManager em =  DBUtil.getEmFactory().createEntityManager();
        String sQuery = "SELECT li FROM LineItem li WHERE li.cart.user.userId = :userId";
        TypedQuery<LineItem> lineItem = em.createQuery(sQuery, LineItem.class);
        lineItem.setParameter("userId", userId);
        List<LineItem> lineItemList = new ArrayList<>();

        try {
            lineItemList = lineItem.getResultList();
        } catch (NoResultException ex) {
            System.out.println(ex);
        }finally {
            em.close();
        }
        return lineItemList;
    }

}
