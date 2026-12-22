package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.category.DeleteCategoryResult;
import stryde.enums.category.InsertCategoryResult;
import stryde.enums.category.UpdateCategoryResult;
import stryde.model.Category;
import stryde.service.CategoryService;
import stryde.service.UserService;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/categories")
public class CategoryController extends HttpServlet {
    private final CategoryService categoryService = new CategoryService();
    private final UserService userService = new UserService();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String url = "/home.jsp";
        if (action == null) {
            action = "join";
        }

        if (action.equals("join")) {
            url = "/home.jsp";
        }
        else if (action.equals("insert")) {
            HttpSession session = requireAdmin(request, response);
            if (session == null) {
                return;
            }

            String name = request.getParameter("name");
            String description = request.getParameter("description");
            InsertCategoryResult result;
            try {
                result = categoryService.insertCategory(name, description);
            }
            catch (Exception e) {
                System.out.println(e);
                result = InsertCategoryResult.FAILED;
            }

            String message;
            switch (result) {
                case SUCCESS:
                    // Redirect về GET để tránh gửi lại form khi tải lại trang.
                    session.setAttribute("categoryMessage", "Category added successfully.");
                    response.sendRedirect(request.getContextPath() + "/admin/categories?action=list");
                    return;
                case NAME_INVALID:
                    message = "Category name must be between 1 and 255 characters.";
                    break;
                case DESCRIPTION_INVALID:
                    message = "Description must not exceed 255 characters.";
                    break;
                case NAME_EXISTS:
                    message = "Category name already exists.";
                    break;
                default:
                    message = "Unable to add category. Please try again.";
            }

            Category category = new Category();
            category.setName(name);
            category.setDescription(description);
            request.setAttribute("category", category);
            request.setAttribute("message", message);
            loadCategories(request);
            url = "/admin/category-manage.jsp";
        }
        else if (action.equals("update")) {
            HttpSession session = requireAdmin(request, response);
            if (session == null) {
                return;
            }

            String name = request.getParameter("name");
            String description = request.getParameter("description");
            Long categoryId = null;
            UpdateCategoryResult result;
            try {
                categoryId = Long.valueOf(request.getParameter("categoryId"));
                result = categoryService.updateCategory(categoryId, name, description);
            }
            catch (Exception e) {
                System.out.println(e);
                result = categoryId == null ? UpdateCategoryResult.ID_INVALID : UpdateCategoryResult.FAILED;
            }

            String message;
            switch (result) {
                case SUCCESS:
                    session.setAttribute("categoryMessage", "Category updated successfully.");
                    response.sendRedirect(request.getContextPath() + "/admin/categories?action=list");
                    return;
                case ID_INVALID:
                    message = "Invalid category ID.";
                    break;
                case NOT_FOUND:
                    message = "Category not found.";
                    break;
                case NAME_INVALID:
                    message = "Category name must be between 1 and 255 characters.";
                    break;
                case DESCRIPTION_INVALID:
                    message = "Description must not exceed 255 characters.";
                    break;
                case NAME_EXISTS:
                    message = "Category name already exists.";
                    break;
                default:
                    message = "Unable to update category. Please try again.";
            }

            // Giữ chế độ sửa và dữ liệu đã nhập khi vẫn có thể thử lưu lại.
            if (result != UpdateCategoryResult.ID_INVALID && result != UpdateCategoryResult.NOT_FOUND) {
                Category category = new Category();
                category.setCaterogryId(categoryId);
                category.setName(name);
                category.setDescription(description);
                request.setAttribute("category", category);
            }
            request.setAttribute("message", message);
            loadCategories(request);
            url = "/admin/category-manage.jsp";
        }
        else if (action.equals("delete")) {
            HttpSession session = requireAdmin(request, response);
            if (session == null) {
                return;
            }

            Long categoryId = null;
            DeleteCategoryResult result;
            try {
                categoryId = Long.valueOf(request.getParameter("categoryId"));
                result = categoryService.deleteCategory(categoryId);
            }
            catch (Exception e) {
                System.out.println(e);
                result = categoryId == null ? DeleteCategoryResult.ID_INVALID : DeleteCategoryResult.FAILED;
            }

            String message;
            switch (result) {
                case SUCCESS:
                    session.setAttribute("categoryMessage", "Category deleted successfully.");
                    response.sendRedirect(request.getContextPath() + "/admin/categories?action=list");
                    return;
                case ID_INVALID:
                    message = "Invalid category ID.";
                    break;
                case NOT_FOUND:
                    message = "Category not found.";
                    break;
                case HAS_PRODUCTS:
                    message = "Cannot delete a category that is assigned to products.";
                    break;
                default:
                    message = "Unable to delete category. Please try again.";
            }

            request.setAttribute("message", message);
            loadCategories(request);
            url = "/admin/category-manage.jsp";
        }
        request.getRequestDispatcher(url).forward(request, response);
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String url = "/home.jsp";
        if (action == null) {
            action = "join";
        }
        if (action.equals("join")) {
            url = "/home.jsp";
        }
        else if (action.equals("list")) {
            HttpSession session = requireAdmin(request, response);
            if (session == null) {
                return;
            }

            Object message = session.getAttribute("categoryMessage");
            request.setAttribute("message", message);
            session.removeAttribute("categoryMessage");
            loadCategories(request);
            url = "/admin/category-manage.jsp";
        }
        else if (action.equals("edit")) {
            if (requireAdmin(request, response) == null) {
                return;
            }

            Long categoryId = null;
            String message = null;
            try {
                categoryId = Long.valueOf(request.getParameter("categoryId"));
                if (categoryId <= 0) {
                    message = "Invalid category ID.";
                }
                else {
                    Category category = categoryService.getCategoryById(categoryId);
                    if (category == null) {
                        message = "Category not found.";
                    }
                    else {
                        request.setAttribute("category", category);
                    }
                }
            }
            catch (Exception e) {
                System.out.println(e);
                message = categoryId == null ? "Invalid category ID." : "Unable to load category. Please try again.";
            }
            request.setAttribute("message", message);
            loadCategories(request);
            url = "/admin/category-manage.jsp";
        }
        request.getRequestDispatcher(url).forward(request, response);
    }

    private HttpSession requireAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return null;
        }
        Long userId = (Long) session.getAttribute("userId");
        if (!userService.isAdmin(userId)) {
            response.sendRedirect(request.getContextPath() + "/home.jsp");
            return null;
        }
        return session;
    }

    private void loadCategories(HttpServletRequest request) {
        List<Category> categories = null;
        try {
            categories = categoryService.getListCategories();
        }
        catch (Exception e) {
            System.out.println(e);
        }
        if (categories != null) {
            request.setAttribute("categories", categories);
        }
        else if (request.getAttribute("message") == null) {
            String message = "Unable to load categories. Please try again.";
            request.setAttribute("message", message);
        }
    }
}
