package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import stryde.enums.CategoryResult;
import stryde.model.Category;
import stryde.service.CategoryService;
import stryde.service.UserService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/categories")
public class CategoryController extends HttpServlet {
    private final CategoryService categoryService = new CategoryService();
    private final UserService userService = new UserService();

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkAdmin(request, response)) return;
        HttpSession session = request.getSession(false);
        String message = (String) session.getAttribute("message");
        session.removeAttribute("message");
        try {
            String action = request.getParameter("action");
            if ("edit".equals(action)) {
                Long categoryId = Long.valueOf(request.getParameter("categoryId"));
                Category category = categoryService.getCategoryById(categoryId);
                if (category == null) message = "Category not found.";
                else request.setAttribute("formCategory", category);
            }
            else if (action != null && !action.equals("list")) {
                message = "Invalid category action.";
            }
        }
        catch (Exception e) {
            System.out.println(e);
            message = "Unable to load the category. Please check the category ID and try again.";
        }
        request.setAttribute("message", message);
        showCategories(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!checkAdmin(request, response)) return;
        HttpSession session = request.getSession(false);
        String token = (String) session.getAttribute("categoryToken");
        if (token == null || !token.equals(request.getParameter("token"))) {
            request.setAttribute("message", "Invalid request. Please reload the page and try again.");
            showCategories(request, response);
            return;
        }

        String action = request.getParameter("action");
        String message;
        CategoryResult result = CategoryResult.INVALID_ACTION;
        try {
            if ("insert".equals(action) || "update".equals(action)) {
                Category category = new Category();
                category.setName(request.getParameter("name"));
                category.setDescription(request.getParameter("description"));
                request.setAttribute("formCategory", category);
                if (action.equals("update")) {
                    category.setCaterogryId(Long.valueOf(request.getParameter("categoryId")));
                    result = categoryService.update(category);
                }
                else {
                    result = categoryService.insert(category);
                }
            }
            else if ("deactivate".equals(action)) {
                Long categoryId = Long.valueOf(request.getParameter("categoryId"));
                result = categoryService.deactivate(categoryId);
            }
            else if ("activate".equals(action)) {
                Long categoryId = Long.valueOf(request.getParameter("categoryId"));
                result = categoryService.activate(categoryId);
            }
            else if ("delete".equals(action)) {
                Long categoryId = Long.valueOf(request.getParameter("categoryId"));
                result = categoryService.delete(categoryId);
            }
            message = getMessage(result, action);
        }
        catch (Exception e) {
            System.out.println(e);
            result = CategoryResult.FAILED;
            message = "Unable to process the category. Please check your information and try again.";
        }

        if (result == CategoryResult.SUCCESS) {
            session.setAttribute("message", message);
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        }
        else {
            request.setAttribute("message", message);
            showCategories(request, response);
        }
    }

    private boolean checkAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId) || userId <= 0) {
            request.getSession().setAttribute("message", "Please log in to manage categories.");
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return false;
        }
        String message = "Only active administrators can manage categories.";
        try {
            if (userService.isAdmin(userId)) return true;
        }
        catch (Exception e) {
            System.out.println(e);
            message = "Unable to verify administrator access. Please try again.";
        }
        request.setAttribute("message", message);
        response.sendError(HttpServletResponse.SC_FORBIDDEN, message);
        return false;
    }

    private void showCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Category> categories = null;
        try {
            categories = categoryService.getListCategories();
        }
        catch (Exception e) {
            System.out.println(e);
        }
        if (categories == null) {
            request.setAttribute("message", "Unable to load categories. Please try again.");
            request.setAttribute("categoryLoadFailed", true);
            categories = List.of();
        }
        HttpSession session = request.getSession(false);
        if (session.getAttribute("categoryToken") == null) {
            session.setAttribute("categoryToken", UUID.randomUUID().toString());
        }
        request.setAttribute("categories", categories);
        request.setAttribute("categoryLoaded", true);
        request.getRequestDispatcher("/admin/category-manage.jsp").forward(request, response);
    }

    private String getMessage(CategoryResult result, String action) {
        switch (result) {
            case SUCCESS:
                if ("delete".equals(action)) return "Category deleted successfully.";
                if ("deactivate".equals(action)) return "Category deactivated successfully.";
                if ("activate".equals(action)) return "Category activated successfully.";
                return "Category saved successfully.";
            case NAME_INVALID:
                return "Category name must be between 1 and 255 characters.";
            case DESCRIPTION_INVALID:
                return "Description must not exceed 255 characters.";
            case NAME_EXISTS:
                return "A category with this name already exists.";
            case NOT_FOUND:
                return "Category not found.";
            case HAS_PRODUCTS:
                return "This category contains products. Deactivate it instead.";
            case INVALID_ACTION:
                return "Invalid category action.";
            default:
                return "Unable to save the category changes. Please try again.";
        }
    }
}
