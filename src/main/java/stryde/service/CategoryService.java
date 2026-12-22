package stryde.service;

import stryde.dao.CategoryDAO;
import stryde.enums.category.DeleteCategoryResult;
import stryde.enums.category.InsertCategoryResult;
import stryde.enums.category.UpdateCategoryResult;
import stryde.model.Category;

import java.util.List;

public class CategoryService {
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> getListCategories() {
        return categoryDAO.getListCategories();
    }

    public List<Category> getActiveCategories() {
        return categoryDAO.getActiveCategories();
    }

    public Category getCategoryById(Long categoryId) {
        return categoryDAO.findById(categoryId);
    }

    public InsertCategoryResult insertCategory(String name, String description) {
        name = name == null ? "" : name.trim();
        description = description == null ? "" : description.trim();

        if (name.isEmpty() || name.length() > 255) {
            return InsertCategoryResult.NAME_INVALID;
        }
        if (description.length() > 255) {
            return InsertCategoryResult.DESCRIPTION_INVALID;
        }
        if (categoryDAO.existsByName(name)) {
            return InsertCategoryResult.NAME_EXISTS;
        }

        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryDAO.insert(category) ? InsertCategoryResult.SUCCESS : InsertCategoryResult.FAILED;
    }

    public DeleteCategoryResult deleteCategory(Long categoryId) {
        if (categoryId == null || categoryId <= 0) {
            return DeleteCategoryResult.ID_INVALID;
        }
        return categoryDAO.delete(categoryId);
    }

    public UpdateCategoryResult updateCategory(Long categoryId, String name, String description) {
        if (categoryId == null || categoryId <= 0) {
            return UpdateCategoryResult.ID_INVALID;
        }
        name = name == null ? "" : name.trim();
        description = description == null ? "" : description.trim();
        if (name.isEmpty() || name.length() > 255) {
            return UpdateCategoryResult.NAME_INVALID;
        }
        if (description.length() > 255) {
            return UpdateCategoryResult.DESCRIPTION_INVALID;
        }
        return categoryDAO.update(categoryId, name, description);
    }
}
