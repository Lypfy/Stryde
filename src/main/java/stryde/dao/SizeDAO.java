package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import stryde.model.Size;
import stryde.util.DBUtil;

import java.util.List;

public class SizeDAO {
    public List<Size> getListSizes() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Size> query = em.createQuery(
                "SELECT s FROM Size s ORDER BY s.sizeValue ASC, s.sizeId ASC",
                Size.class
            );
            return query.getResultList();
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public List<Size> getActiveSizes() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery(
                "SELECT s FROM Size s WHERE s.active = true ORDER BY s.sizeValue ASC",
                Size.class
            ).getResultList();
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public Size getSizeById(Integer sizeId) {
        if (sizeId == null || sizeId <= 0) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Size.class, sizeId);
        } finally {
            em.close();
        }
    }

    public boolean isExistByValue(int sizeValue, Integer excludeSizeId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT COUNT(s) FROM Size s WHERE s.sizeValue = :sizeValue";
            if (excludeSizeId != null) {
                jpql += " AND s.sizeId <> :sizeId";
            }
            TypedQuery<Long> query = em.createQuery(jpql, Long.class);
            query.setParameter("sizeValue", sizeValue);
            if (excludeSizeId != null) {
                query.setParameter("sizeId", excludeSizeId);
            }
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public boolean hasVariants(Integer sizeId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(pv) FROM ProductVariant pv WHERE pv.size.sizeId = :sizeId",
                Long.class
            );
            query.setParameter("sizeId", sizeId);
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public boolean insert(Size size) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(size);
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

    public boolean update(Size submitted) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Size size = em.find(Size.class, submitted.getSizeId(), LockModeType.PESSIMISTIC_WRITE);
            if (size == null) {
                trans.rollback();
                return false;
            }
            size.setSizeValue(submitted.getSizeValue());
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

    public boolean deactivate(Integer sizeId) {
        return setActive(sizeId, false);
    }

    public boolean activate(Integer sizeId) {
        return setActive(sizeId, true);
    }

    private boolean setActive(Integer sizeId, boolean active) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Size size = em.find(Size.class, sizeId, LockModeType.PESSIMISTIC_WRITE);
            if (size == null) {
                trans.rollback();
                return false;
            }
            size.setActive(active);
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

    public boolean delete(Integer sizeId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Size size = em.find(Size.class, sizeId, LockModeType.PESSIMISTIC_WRITE);
            if (size == null) {
                trans.rollback();
                return false;
            }
            Long variantCount = em.createQuery(
                "SELECT COUNT(pv) FROM ProductVariant pv WHERE pv.size.sizeId = :sizeId",
                Long.class
            ).setParameter("sizeId", sizeId).getSingleResult();
            if (variantCount > 0) {
                trans.rollback();
                return false;
            }
            em.remove(size);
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
