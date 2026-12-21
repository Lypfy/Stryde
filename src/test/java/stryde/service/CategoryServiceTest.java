package stryde.service;

import org.junit.Before;
import org.junit.Test;
import stryde.dao.CategoryDAO;
import stryde.enums.CategoryResult;
import stryde.model.Category;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class CategoryServiceTest {
    private CategoryService service;
    private TestDAO dao;

    @Before
    public void setUp() throws Exception {
        service = new CategoryService();
        dao = new TestDAO();
        Field field = CategoryService.class.getDeclaredField("categoryDAO");
        field.setAccessible(true);
        field.set(service, dao);
    }

    @Test public void insertTrimsFieldsAndAlwaysCreatesAnActiveCategory() {
        Category category = category(99L, "  Shoes  ", "  Daily shoes  ");
        category.setActive(false);
        assertEquals(CategoryResult.SUCCESS, service.insert(category));
        assertNull(dao.saved.getCaterogryId());
        assertEquals("Shoes", dao.saved.getName());
        assertEquals("Daily shoes", dao.saved.getDescription());
        assertTrue(dao.saved.isActive());
    }

    @Test public void invalidNamesNeverWrite() {
        for (String name : new String[]{null, "", "   ", "a".repeat(256)}) {
            assertEquals(CategoryResult.NAME_INVALID, service.insert(category(null, name, "")));
        }
        assertEquals(CategoryResult.NAME_INVALID, service.insert(null));
        assertEquals(0, dao.writes);
    }

    @Test public void optionalDescriptionAndStorageBoundariesAreSupported() {
        assertEquals(CategoryResult.SUCCESS, service.insert(category(null, "a".repeat(255), null)));
        assertEquals("", dao.saved.getDescription());
        assertEquals(CategoryResult.SUCCESS, service.insert(category(null, "Shoes", "a".repeat(255))));
        assertEquals(CategoryResult.DESCRIPTION_INVALID, service.insert(category(null, "Shoes", "a".repeat(256))));
    }

    @Test public void duplicatesAreRejectedAndEditExcludesItsOwnId() {
        dao.duplicate = true;
        assertEquals(CategoryResult.NAME_EXISTS, service.insert(category(null, "Shoes", "")));
        assertEquals(0, dao.writes);
        dao.duplicate = false;
        assertEquals(CategoryResult.SUCCESS, service.update(category(1L, "Shoes", "Updated")));
        assertEquals(Long.valueOf(1), dao.excludedId);
    }

    @Test public void missingAndInvalidIdsNeverMutate() {
        for (Long id : new Long[]{null, 0L, -1L, 99L}) {
            assertEquals(CategoryResult.NOT_FOUND, service.update(category(id, "Shoes", "")));
            assertEquals(CategoryResult.NOT_FOUND, service.deactivate(id));
            assertEquals(CategoryResult.NOT_FOUND, service.activate(id));
            assertEquals(CategoryResult.NOT_FOUND, service.delete(id));
        }
        assertEquals(0, dao.writes);
    }

    @Test public void linkedCategoriesMustBeDeactivatedInsteadOfDeleted() {
        dao.linked = true;
        assertEquals(CategoryResult.HAS_PRODUCTS, service.delete(1L));
        assertEquals(0, dao.writes);
        assertEquals(CategoryResult.SUCCESS, service.deactivate(1L));
        assertEquals(1, dao.writes);
    }

    @Test public void unlinkedCategoryCanBeDeletedAndDaoFailuresAreNotSuccess() {
        assertEquals(CategoryResult.SUCCESS, service.delete(1L));
        dao.succeeds = false;
        assertEquals(CategoryResult.FAILED, service.insert(category(null, "Shoes", "")));
        assertEquals(CategoryResult.FAILED, service.update(category(1L, "Shoes", "")));
        assertEquals(CategoryResult.FAILED, service.deactivate(1L));
        assertEquals(CategoryResult.FAILED, service.activate(1L));
        assertEquals(CategoryResult.FAILED, service.delete(1L));
    }

    @Test public void listFailureRemainsDifferentFromAnEmptyList() {
        dao.categories = null;
        assertNull(service.getListCategories());
        dao.categories = List.of();
        assertTrue(service.getListCategories().isEmpty());
    }

    @Test public void activationIsAllowedEvenWhenCategoryHasProducts() {
        dao.linked = true;
        assertEquals(CategoryResult.SUCCESS, service.activate(1L));
        assertEquals(1, dao.writes);
    }

    private Category category(Long id, String name, String description) {
        Category category = new Category();
        category.setCaterogryId(id);
        category.setName(name);
        category.setDescription(description);
        return category;
    }

    private static class TestDAO extends CategoryDAO {
        boolean duplicate, linked;
        boolean succeeds = true;
        int writes;
        Long excludedId;
        Category saved;
        List<Category> categories = List.of();
        @Override public List<Category> getListCategories() { return categories; }
        @Override public Category getCategoryById(Long id) {
            if (!Long.valueOf(1).equals(id)) return null;
            Category category = new Category();
            category.setCaterogryId(id);
            return category;
        }
        @Override public boolean isExistByName(String name, Long id) { excludedId = id; return duplicate; }
        @Override public boolean hasProducts(Long id) { return linked; }
        @Override public boolean insert(Category category) { writes++; saved = category; return succeeds; }
        @Override public boolean update(Category category) { writes++; saved = category; return succeeds; }
        @Override public boolean deactivate(Long id) { writes++; return succeeds; }
        @Override public boolean activate(Long id) { writes++; return succeeds; }
        @Override public boolean delete(Long id) { writes++; return succeeds; }
    }
}
