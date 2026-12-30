package stryde.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import stryde.model.Category;
import stryde.model.Product;
import stryde.service.CategoryService;
import stryde.service.ProductService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebFilter({"/home.jsp", "/"})
public class HomeDataLoader extends HttpFilter {
    private static final int HOME_CATEGORY_LIMIT = 3;
    private static final int HOME_PRODUCT_LIMIT = 4;

    private final CategoryService categoryService = new CategoryService();
    private final ProductService productService = new ProductService();

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            try {
                List<Category> categories = categoryService.getActiveCategories();
                if (categories != null && categories.size() > HOME_CATEGORY_LIMIT) {
                    categories = categories.subList(0, HOME_CATEGORY_LIMIT);
                }
                request.setAttribute("homeCategories", categories != null ? categories : List.of());

                List<Product> featured = productService.findCustomerProducts(
                        "", null, List.of(), List.of(), "all", null, null,
                        "newest", 1, HOME_PRODUCT_LIMIT);
                if (featured == null) {
                    featured = List.of();
                }

                List<Long> productIds = new ArrayList<>(featured.size());
                for (Product p : featured) {
                    productIds.add(p.getProductId());
                }
                Map<Long, String> thumbnails = productService.findProductThumbnails(productIds);

                request.setAttribute("featuredProducts", featured);
                request.setAttribute("productThumbnails", thumbnails != null ? thumbnails : Map.of());
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        chain.doFilter(request, response);
    }
}