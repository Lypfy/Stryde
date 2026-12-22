package stryde.dao;

import jakarta.persistence.EntityManager;
import stryde.model.Color;
import stryde.util.DBUtil;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ColorDAO {
    public List<Color> getListColors() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Color> query = em.createQuery(
                "SELECT c FROM Color c ORDER BY c.colorId ASC",
                Color.class
            );
            return query.getResultList();
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public List<Color> getActiveColors() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM Color c WHERE c.active = true ORDER BY c.name ASC",
                Color.class
            ).getResultList();
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public Color getColorById(Integer colorId) {
        if (colorId == null || colorId <= 0) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Color.class, colorId);
        } finally {
            em.close();
        }
    }

    public boolean isExistByName(String name, Integer excludeColorId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT COUNT(c) FROM Color c WHERE LOWER(TRIM(c.name)) = LOWER(:name)";
            if (excludeColorId != null) {
                jpql += " AND c.colorId <> :colorId";
            }
            TypedQuery<Long> query = em.createQuery(jpql, Long.class);
            query.setParameter("name", name.trim());
            if (excludeColorId != null) {
                query.setParameter("colorId", excludeColorId);
            }
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public boolean hasVariants(Integer colorId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(pv) FROM ProductVariant pv WHERE pv.color.colorId = :colorId",
                Long.class
            );
            query.setParameter("colorId", colorId);
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public boolean insert(Color color) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(color);
            trans.commit();
            return true;
        } catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    public boolean update(Color submitted) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Color color = em.find(Color.class, submitted.getColorId(), LockModeType.PESSIMISTIC_WRITE);
            if (color == null) {
                trans.rollback();
                return false;
            }
            color.setName(submitted.getName());
            color.setHexCode(submitted.getHexCode());
            trans.commit();
            return true;
        } catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    public boolean deactivate(Integer colorId) {
        return setActive(colorId, false);
    }

    public boolean activate(Integer colorId) {
        return setActive(colorId, true);
    }

    private boolean setActive(Integer colorId, boolean active) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Color color = em.find(Color.class, colorId, LockModeType.PESSIMISTIC_WRITE);
            if (color == null) {
                trans.rollback();
                return false;
            }
            color.setActive(active);
            trans.commit();
            return true;
        } catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    public boolean delete(Integer colorId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Color color = em.find(Color.class, colorId, LockModeType.PESSIMISTIC_WRITE);
            if (color == null) {
                trans.rollback();
                return false;
            }
            Long variantCount = em.createQuery(
                "SELECT COUNT(pv) FROM ProductVariant pv WHERE pv.color.colorId = :colorId",
                Long.class
            ).setParameter("colorId", colorId).getSingleResult();
            if (variantCount > 0) {
                trans.rollback();
                return false;
            }
            em.remove(color);
            trans.commit();
            return true;
        } catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }
}
