package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import stryde.model.Brand;
import stryde.model.Color;
import stryde.model.Product;
import stryde.service.BrandService;
import stryde.service.ColorService;
import stryde.service.ProductService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/product")
public class ProductController extends HttpServlet {
    private static final int DEFAULT_PAGE_SIZE = 9;

    private final ProductService productService = new ProductService();
    private final BrandService brandService = new BrandService();
    private final ColorService colorService = new ColorService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // categories đã được CustomerCategoryLoader (@WebFilter("/product")) nạp sẵn vào request

        String keyword = request.getParameter("keyword");
        if (keyword == null) {
            keyword = "";
        }
        Long categoryId = parsePositiveLong(request.getParameter("categoryId"));
        List<Long> selectedBrandIds = parsePositiveLongList(request.getParameterValues("brandId"));
        List<Long> selectedColorIds = parsePositiveLongList(request.getParameterValues("colorId"));

        String price = request.getParameter("price");
        if (!"under-1m".equals(price) && !"1m-2m".equals(price) && !"over-2m".equals(price)) {
            price = "all";
        }

        BigDecimal minPrice = parseNonNegativePrice(request.getParameter("minPrice"));
        BigDecimal maxPrice = parseNonNegativePrice(request.getParameter("maxPrice"));
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            BigDecimal temp = minPrice;
            minPrice = maxPrice;
            maxPrice = temp;
        }

        String sort = request.getParameter("sort");
        if (!"price-asc".equals(sort) && !"price-desc".equals(sort)) {
            sort = "newest";
        }

        Integer rawPage = parsePositiveInt(request.getParameter("page"));
        int page = rawPage != null ? rawPage : 1;

        long totalItems = productService.countCustomerProducts(
                keyword, categoryId, selectedBrandIds, selectedColorIds, price, minPrice, maxPrice);
        int totalPages = totalItems > 0 ? (int) Math.ceil((double) totalItems / DEFAULT_PAGE_SIZE) : 1;
        if (page > totalPages) {
            page = totalPages;
        }

        List<Product> products = productService.findCustomerProducts(
                keyword, categoryId, selectedBrandIds, selectedColorIds, price, minPrice, maxPrice,
                sort, page, DEFAULT_PAGE_SIZE);
        if (products == null || totalItems < 0) {
            request.setAttribute("productLoadFailed", true);
            products = List.of();
            totalItems = 0;
            totalPages = 1;
        }

        List<Long> productIds = new ArrayList<>(products.size());
        for (Product p : products) {
            productIds.add(p.getProductId());
        }
        Map<Long, String> productThumbnails = productService.findProductThumbnails(productIds);

        List<Brand> brands = brandService.getActiveBrands();
        List<Color> colors = colorService.getActiveColors();

        request.setAttribute("products", products);
        request.setAttribute("productThumbnails", productThumbnails);
        request.setAttribute("brands", brands != null ? brands : List.of());
        request.setAttribute("colors", colors != null ? colors : List.of());
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedBrandIds", selectedBrandIds);
        request.setAttribute("selectedColorIds", selectedColorIds);
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedPrice", price);
        request.setAttribute("minPrice", minPrice != null ? minPrice.stripTrailingZeros().toPlainString() : "");
        request.setAttribute("maxPrice", maxPrice != null ? maxPrice.stripTrailingZeros().toPlainString() : "");
        request.setAttribute("selectedSort", sort);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);

        request.getRequestDispatcher("/product.jsp").forward(request, response);
    }

    private Integer parsePositiveInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parsePositiveLong(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            long val = Long.parseLong(raw.trim());
            return val > 0 ? val : null;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseNonNegativePrice(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            BigDecimal val = new BigDecimal(raw.trim());
            return val.compareTo(BigDecimal.ZERO) >= 0 ? val : null;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private List<Long> parsePositiveLongList(String[] raws) {
        List<Long> ids = new ArrayList<>();
        if (raws == null) {
            return ids;
        }
        for (String raw : raws) {
            Long id = parsePositiveLong(raw);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }
}