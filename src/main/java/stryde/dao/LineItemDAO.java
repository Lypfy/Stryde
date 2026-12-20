package stryde.dao;

import jakarta.persistence.*;
import stryde.model.LineItem;
import stryde.util.DBUtil;

public class LineItemDAO {
    public void down(Long LineItemId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        String qString = "UPDATE LineItem li SET li.quantity = li.quantity - 1 WHERE li.lineItemId = :lineItemId AND li.quantity > 0";
        Query query = em.createQuery(qString);
        query.setParameter("lineItemId", LineItemId);

        try {
            trans.begin();
            query.executeUpdate();
            trans.commit();
        }catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            System.out.println(e);
        }finally {
            em.close();
        }
    }

    public void up(Long LineItemId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        String qString = "UPDATE LineItem li SET li.quantity = li.quantity + 1 WHERE li.lineItemId = :lineItemId";
        Query query = em.createQuery(qString);
        query.setParameter("lineItemId", LineItemId);

        try {
            trans.begin();
            query.executeUpdate();
            trans.commit();
        }catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            System.out.println(e);
        }finally {
            em.close();
        }
    }

    public void updateQuantity(Long LineItemId, Integer quantity) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        String qString = "UPDATE LineItem li SET li.quantity = :quantity WHERE li.lineItemId = :lineItemId";
        Query query = em.createQuery(qString);
        query.setParameter("quantity", quantity);
        query.setParameter("lineItemId", LineItemId);

        try {
            trans.begin();
            query.executeUpdate();
            trans.commit();
        }catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            System.out.println(e);
        }finally {
            em.close();
        }

    }

    public boolean lineItemIdExist(Long lineItemId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT lt FROM LineItem lt WHERE lt.lineItemId = :lineItemId";
        TypedQuery<LineItem> query = em.createQuery(qString, LineItem.class);
        query.setParameter("lineItemId", lineItemId);

        LineItem lineItem = null;
        try {
            lineItem = query.getSingleResult();
        }catch (NoResultException e) {
            System.out.println(e);
        }finally {
            em.close();
        }
        return lineItem != null;
    }

    public boolean deleteLineItem(Long lineItemId){
        EntityManager em =  DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        String sQuery = "DELETE FROM LineItem li WHERE li.lineItemId = :lineItemId";
        try {
            trans.begin();
            Query q = em.createQuery(sQuery);
            q.setParameter("lineItemId", lineItemId );

            int value = q.executeUpdate();
            trans.commit();

            return value > 0;

        } catch (Exception ex) {
            if (trans.isActive()) {
                trans.rollback();
            }
            System.out.println(ex);
            return false;
        } finally {
            em.close();
        }
    }

}
