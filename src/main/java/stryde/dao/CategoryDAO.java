package stryde.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import stryde.enums.category.DeleteCategoryResult;
import stryde.enums.category.UpdateCategoryResult;
import stryde.model.Category;
import stryde.util.DBUtil;

import java.util.List;

public class CategoryDAO {
    // lấy tất cả danh mục, kể cả danh mục đã tắt. Luồng admin dùng phương thức này.
    public List<Category> getListCategories() {
        return getListCategories(false);
    }

    // lấy chỉ danh mục đang hoạt động. Luồng khách hàng dùng phương thức này.
    public List<Category> getActiveCategories() {
        return getListCategories(true);
    }

    private List<Category> getListCategories(boolean activeOnly) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "SELECT c FROM Category c";
            if (activeOnly) {
                qString += " WHERE c.active = true";
            }
            qString += " ORDER BY c.name";
            TypedQuery<Category> q = em.createQuery(qString, Category.class);
            return q.getResultList();
        }
        catch (Exception e) {
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
    }

    public boolean existsByName(String name) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return existsByName(em, name, null);
        }
        finally {
            em.close();
        }
    }

    public Category findById(Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Category.class, categoryId);
        }
        finally {
            em.close();
        }
    }

    private boolean existsByName(EntityManager em, String name, Long categoryId) {
        String qString = "SELECT COUNT(c) FROM Category c WHERE LOWER(TRIM(c.name)) = LOWER(:name)";
        if (categoryId != null) {
            qString += " AND c.categoryId <> :categoryId";
        }
        TypedQuery<Long> q = em.createQuery(qString, Long.class);
        q.setParameter("name", name);
        if (categoryId != null) {
            q.setParameter("categoryId", categoryId);
        }
        return q.getSingleResult() > 0;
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
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        }
        finally {
            em.close();
        }
    }

    public DeleteCategoryResult delete(Long categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category category = em.find(Category.class, categoryId, LockModeType.PESSIMISTIC_WRITE);
            if (category == null) {
                return DeleteCategoryResult.NOT_FOUND;
            }

            // Kiểm tra liên kết sản phẩm trong cùng transaction với thao tác xóa.
            String qString = "SELECT COUNT(p) FROM Product p JOIN p.categories c "
                    + "WHERE c.categoryId = :categoryId";
            TypedQuery<Long> q = em.createQuery(qString, Long.class);
            q.setParameter("categoryId", categoryId);
            if (q.getSingleResult() > 0) {
                return DeleteCategoryResult.HAS_PRODUCTS;
            }

            em.remove(category);
            trans.commit();
            return DeleteCategoryResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return DeleteCategoryResult.FAILED;
        }
        finally {
            try {
                if (trans.isActive()) {
                    trans.rollback();
                }
            }
            finally {
                em.close();
            }
        }
    }

    public UpdateCategoryResult update(Long categoryId, String name, String description) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            Category category = em.find(Category.class, categoryId, LockModeType.PESSIMISTIC_WRITE);
            if (category == null) {
                return UpdateCategoryResult.NOT_FOUND;
            }
            if (existsByName(em, name, categoryId)) {
                return UpdateCategoryResult.NAME_EXISTS;
            }

            // Chỉ cập nhật hai trường của form trên entity đang được quản lý.
            category.setName(name);
            category.setDescription(description);
            trans.commit();
            return UpdateCategoryResult.SUCCESS;
        }
        catch (Exception e) {
            System.out.println(e);
            return UpdateCategoryResult.FAILED;
        }
        finally {
            try {
                if (trans.isActive()) {
                    trans.rollback();
                }
            }
            finally {
                em.close();
            }
        }
    }
}
