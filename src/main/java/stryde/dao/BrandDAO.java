package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import stryde.model.Brand;
import stryde.util.DBUtil;

import java.util.List;

public class BrandDAO {
    public boolean isExistByName(String name) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            Long count = em.createQuery(
                    "SELECT COUNT(b) FROM Brand b WHERE LOWER(b.name) = LOWER(:name)", Long.class)
                    .setParameter("name", name)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
    public void insert(Brand brand) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(brand);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            throw new RuntimeException("Lỗi khi lưu thương hiệu",e);
        } finally {
            em.close();
        }
    }
    public void update(Brand brand){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(brand);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            throw new RuntimeException("Lỗi khi update", e);
        } finally {
            em.close();
        }
    }
    public Brand findById(Long id){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Brand.class, id);
        } finally {
            em.close();
        }
    }
    public List<Brand> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("Select b from Brand b ORDER BY b.name ASC", Brand.class).getResultList();
        } finally {
            em.close();
        }
    }
    public List<Brand> searchByName(String keyword) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT b FROM Brand b WHERE LOWER(b.name) LIKE LOWER(:kw) ORDER BY b.name ASC", Brand.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();
        }  finally {
            em.close();
        }
    }
}
// Chưa có hàm xoá
