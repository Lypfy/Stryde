package stryde.dao;

import jakarta.persistence.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stryde.model.Category;
import stryde.model.Product;
import stryde.util.DBUtil;

import java.lang.reflect.*;
import java.util.List;

import static org.junit.Assert.*;

public class CategoryDAOTest {
    private CategoryDAO dao;
    private Category stored;
    private boolean active, committed, rolledBack, closed, removed, failCommit, failRead;
    private long productCount;
    private Field factoryField;
    private EntityManagerFactory originalFactory;

    @Before public void setUp() throws Exception {
        stored = new Category();
        stored.setCaterogryId(1L);
        stored.setName("Shoes");
        EntityTransaction transaction = proxy(EntityTransaction.class, (p, method, args) -> {
            switch (method.getName()) {
                case "begin": active = true; return null;
                case "isActive": return active;
                case "commit":
                    if (failCommit) throw new IllegalStateException("Database unavailable");
                    committed = true; active = false; return null;
                case "rollback": rolledBack = true; active = false; return null;
                default: return null;
            }
        });
        EntityManager manager = proxy(EntityManager.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getTransaction": return transaction;
                case "find": return Long.valueOf(1).equals(args[1]) ? stored : null;
                case "createQuery":
                    return proxy(TypedQuery.class, (q, operation, values) -> {
                        switch (operation.getName()) {
                            case "setParameter": return q;
                            case "getSingleResult": return productCount;
                            case "getResultList":
                                if (failRead) throw new IllegalStateException("Database unavailable");
                                return stored == null ? List.of() : List.of(stored);
                            default: return null;
                        }
                    });
                case "persist": stored = (Category) args[0]; return null;
                case "remove":
                    assertSame(stored, args[0]);
                    removed = true; stored = null; return null;
                case "close": closed = true; return null;
                default: return null;
            }
        });
        EntityManagerFactory factory = proxy(EntityManagerFactory.class, (p, method, args) ->
                method.getName().equals("createEntityManager") ? manager : null);
        factoryField = DBUtil.class.getDeclaredField("emf");
        factoryField.setAccessible(true);
        originalFactory = (EntityManagerFactory) factoryField.get(null);
        factoryField.set(null, factory);
        dao = new CategoryDAO();
    }

    @After public void restoreFactory() throws Exception {
        if (factoryField != null && originalFactory != null) factoryField.set(null, originalFactory);
    }

    @Test public void updateChangesTextWithoutReactivatingOrRemovingProductLinks() {
        stored.setActive(false);
        List<Product> products = List.of(new Product());
        stored.setProducts(products);
        Category submitted = new Category();
        submitted.setCaterogryId(1L);
        submitted.setName("Updated");
        submitted.setDescription("Description");
        assertTrue(dao.update(submitted));
        assertEquals("Updated", stored.getName());
        assertEquals("Description", stored.getDescription());
        assertFalse(stored.isActive());
        assertSame(products, stored.getProducts());
        assertTrue(committed && closed);
    }

    @Test public void deactivationKeepsRowAndAssociationsAndIsRepeatable() {
        List<Product> products = List.of(new Product());
        stored.setProducts(products);
        assertTrue(dao.deactivate(1L));
        assertTrue(dao.deactivate(1L));
        assertFalse(stored.isActive());
        assertSame(products, stored.getProducts());
        assertFalse(removed);
    }

    @Test public void activationKeepsTextAndProductsAndIsRepeatable() {
        stored.setActive(false);
        stored.setDescription("Daily shoes");
        List<Product> products = List.of(new Product());
        stored.setProducts(products);
        assertTrue(dao.activate(1L));
        assertTrue(dao.activate(1L));
        assertTrue(stored.isActive());
        assertEquals("Shoes", stored.getName());
        assertEquals("Daily shoes", stored.getDescription());
        assertSame(products, stored.getProducts());
        assertTrue(committed && closed);
        assertFalse(removed);
    }

    @Test public void deleteChecksProductLinksAgainInsideTransaction() {
        productCount = 1;
        assertFalse(dao.delete(1L));
        assertNotNull(stored);
        assertFalse(removed || committed);
        assertTrue(rolledBack && closed);
    }

    @Test public void unlinkedCategoryCanBeDeleted() {
        assertTrue(dao.delete(1L));
        assertTrue(removed && committed && closed);
    }

    @Test public void missingIdsNeverCommit() {
        Category missing = new Category();
        missing.setCaterogryId(99L);
        assertFalse(dao.update(missing));
        assertFalse(dao.deactivate(99L));
        assertFalse(dao.activate(99L));
        assertFalse(dao.delete(99L));
        assertTrue(rolledBack);
        assertFalse(committed);
    }

    @Test public void commitFailureRollsBackAndClosesManager() {
        failCommit = true;
        assertFalse(dao.insert(new Category()));
        assertFalse(dao.activate(1L));
        assertTrue(rolledBack && closed);
        assertFalse(committed);
    }

    @Test public void failedListIsDifferentFromEmptyList() {
        failRead = true;
        assertNull(dao.getListCategories());
        assertTrue(closed);
        failRead = false;
        stored = null;
        assertTrue(dao.getListCategories().isEmpty());
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
