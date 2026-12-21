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

//  Thêm thương hiệu mới
    public boolean insert(Brand brand) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(brand);
            trans.commit();
            return true;
        } catch (Exception e) {
            System.out.print(e);
            if (trans.isActive()) trans.rollback();
            return false;
        } finally {
            em.close();
        }
    }

//  Lưu thay đổi của thương hiệu khi sửa thông tin, ẩn hoặc mở lại
    public boolean update(Brand brand){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(brand);
            trans.commit();
            return true;
        } catch (Exception e) {
            System.out.print(e);
            if (trans.isActive()) trans.rollback();
            return false;
        } finally {
            em.close();
        }
    }

//   Tìm thương hiệu theo ID ở mọi trạng thái, trả về null nếu không tìm thấy
    public Brand findById(Long id){
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Brand.class, id);
        } finally {
            em.close();
        }
    }

//    Lấy tất cả thương hiệu
    public List<Brand> findAll() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("Select b from Brand b ORDER BY b.name ASC", Brand.class).getResultList();
        } finally {
            em.close();
        }
    }

//    Chỉ lấy thương hiệu đang hoạt động
    public List<Brand> findAllActiveBrands() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.createQuery("SELECT b FROM Brand b WHERE b.active = true ORDER BY b.name ASC", Brand.class).getResultList();
        } finally {
            em.close();
        }
    }

    /** Tìm theo một phần tên ở mọi trạng thái, không phân biệt hoa thường. */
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
