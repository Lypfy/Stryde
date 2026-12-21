package stryde.dao;

import jakarta.persistence.*;
import stryde.model.Category;
import stryde.util.DBUtil;

import java.util.List;

public class CategoryDAO {
    public List<Category> getListCategories() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "SELECT c FROM Category c ORDER BY c.caterogryId";
            TypedQuery<Category> query = em.createQuery(qString, Category.class);
            return query.getResultList();
        }
        catch (Exception e) {
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
    }

    public Category getCategoryById(Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Category.class, categoryId);
        }
        finally {
            em.close();
        }
    }

    public boolean isExistByName(String name, Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "SELECT COUNT(c) FROM Category c WHERE LOWER(TRIM(c.name)) = LOWER(:name)";
            if (categoryId != null) qString += " AND c.caterogryId <> :categoryId";
            TypedQuery<Long> query = em.createQuery(qString, Long.class);
            query.setParameter("name", name);
            if (categoryId != null) query.setParameter("categoryId", categoryId);
            return query.getSingleResult() > 0;
        }
        finally {
            em.close();
        }
    }

    public boolean insert(Category category) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(category);
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }

    public boolean update(Category submitted) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category category = em.find(Category.class, submitted.getCaterogryId(), LockModeType.PESSIMISTIC_WRITE);
            if (category == null) {
                trans.rollback();
                return false;
            }
            category.setName(submitted.getName());
            category.setDescription(submitted.getDescription());
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }

    public boolean deactivate(Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category category = em.find(Category.class, categoryId, LockModeType.PESSIMISTIC_WRITE);
            if (category == null) {
                trans.rollback();
                return false;
            }
            category.setActive(false);
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }

    public boolean activate(Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category category = em.find(Category.class, categoryId, LockModeType.PESSIMISTIC_WRITE);
            if (category == null) {
                trans.rollback();
                return false;
            }
            category.setActive(true);
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }

    public boolean hasProducts(Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "SELECT COUNT(p) FROM Product p JOIN p.categories c WHERE c.caterogryId = :categoryId";
            TypedQuery<Long> query = em.createQuery(qString, Long.class);
            query.setParameter("categoryId", categoryId);
            return query.getSingleResult() > 0;
        }
        finally {
            em.close();
        }
    }

    public boolean delete(Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category category = em.find(Category.class, categoryId, LockModeType.PESSIMISTIC_WRITE);
            if (category == null) {
                trans.rollback();
                return false;
            }
            String qString = "SELECT COUNT(p) FROM Product p JOIN p.categories c WHERE c.caterogryId = :categoryId";
            TypedQuery<Long> query = em.createQuery(qString, Long.class);
            query.setParameter("categoryId", categoryId);
            if (query.getSingleResult() > 0) {
                trans.rollback();
                return false;
            }
            em.remove(category);
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }
}
