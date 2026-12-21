package stryde.service;

import stryde.dao.CategoryDAO;
import stryde.enums.CategoryResult;
import stryde.model.Category;

import java.util.List;

public class CategoryService {
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> getListCategories() {
        return categoryDAO.getListCategories();
    }

    public Category getCategoryById(Long categoryId) {
        if (categoryId == null || categoryId <= 0) return null;
        return categoryDAO.getCategoryById(categoryId);
    }

    public CategoryResult validate(Category category) {
        if (category == null) return CategoryResult.NAME_INVALID;
        String name = category.getName() == null ? "" : category.getName().trim();
        String description = category.getDescription() == null ? "" : category.getDescription().trim();
        category.setName(name);
        category.setDescription(description);

        if (name.isEmpty() || name.length() > 255) return CategoryResult.NAME_INVALID;
        if (description.length() > 255) return CategoryResult.DESCRIPTION_INVALID;
        if (categoryDAO.isExistByName(name, category.getCaterogryId())) return CategoryResult.NAME_EXISTS;
        return CategoryResult.SUCCESS;
    }

    public CategoryResult insert(Category category) {
        if (category == null) return CategoryResult.NAME_INVALID;
        category.setCaterogryId(null);
        CategoryResult result = validate(category);
        if (result != CategoryResult.SUCCESS) return result;
        category.setActive(true);
        return categoryDAO.insert(category) ? CategoryResult.SUCCESS : CategoryResult.FAILED;
    }

    public CategoryResult update(Category category) {
        if (category == null || getCategoryById(category.getCaterogryId()) == null) return CategoryResult.NOT_FOUND;
        CategoryResult result = validate(category);
        if (result != CategoryResult.SUCCESS) return result;
        return categoryDAO.update(category) ? CategoryResult.SUCCESS : CategoryResult.FAILED;
    }

    public CategoryResult deactivate(Long categoryId) {
        if (getCategoryById(categoryId) == null) return CategoryResult.NOT_FOUND;
        return categoryDAO.deactivate(categoryId) ? CategoryResult.SUCCESS : CategoryResult.FAILED;
    }

    public CategoryResult activate(Long categoryId) {
        if (getCategoryById(categoryId) == null) return CategoryResult.NOT_FOUND;
        return categoryDAO.activate(categoryId) ? CategoryResult.SUCCESS : CategoryResult.FAILED;
    }

    public CategoryResult delete(Long categoryId) {
        if (getCategoryById(categoryId) == null) return CategoryResult.NOT_FOUND;
        if (categoryDAO.hasProducts(categoryId)) return CategoryResult.HAS_PRODUCTS;
        return categoryDAO.delete(categoryId) ? CategoryResult.SUCCESS : CategoryResult.FAILED;
    }
}
