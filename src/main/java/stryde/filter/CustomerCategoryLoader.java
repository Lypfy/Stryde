package stryde.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import stryde.model.Category;
import stryde.service.CategoryService;

import java.io.IOException;
import java.util.List;

@WebFilter("/product")
public class CustomerCategoryLoader extends HttpFilter {
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("GET".equals(request.getMethod())) {
            List<Category> categories = null;
            try {
                categories = categoryService.getActiveCategories();
            }
            catch (Exception e) {
                System.out.println(e);
            }
            if (categories == null) {
                String message = "Unable to load categories. Please try again.";
                request.setAttribute("message", message);
            }
            else {
                request.setAttribute("categories", categories);
            }
        }

        chain.doFilter(request, response);
    }
}
