package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.product.DeleteProductResult;
import stryde.enums.product.InsertProductResult;
import stryde.enums.product.UpdateProductResult;
import stryde.model.Brand;
import stryde.model.Category;
import stryde.model.Product;
import stryde.service.BrandService;
import stryde.service.CategoryService;
import stryde.service.ProductService;
import stryde.service.UserService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/products")
public class AdminProductController extends HttpServlet {
    private static final int DEFAULT_PAGE_SIZE = 10;

    private final ProductService productService = new ProductService();
    private final BrandService brandService = new BrandService();
    private final CategoryService categoryService = new CategoryService();
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireAdmin(request, response);
        if (session == null) {
            return;
        }

        String flashMessage = (String) session.getAttribute("productMessage");
        if (flashMessage != null) {
            request.setAttribute("message", flashMessage);
            session.removeAttribute("productMessage");
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        if (action.equals("edit")) {
            Long productId = parsePositiveLong(request.getParameter("productId"));
            if (productId == null) {
                request.setAttribute("message", "ID sản phẩm không hợp lệ.");
            }
            else {
                Product product = productService.getProductForAdmin(productId);
                if (product == null) {
                    request.setAttribute("message", "Không tìm thấy sản phẩm.");
                }
                else {
                    request.setAttribute("formProduct", product);
                    request.setAttribute("formBrandId",
                            product.getBrand() != null ? product.getBrand().getBrandId() : null);
                    List<Long> formCategoryIds = new ArrayList<>();
                    if (product.getCategories() != null) {
                        for (Category c : product.getCategories()) {
                            formCategoryIds.add(c.getCategoryId());
                        }
                    }
                    request.setAttribute("formCategoryIds", formCategoryIds);
                }
            }
        }
        else if (!action.equals("list")) {
            request.setAttribute("message", "Thao tác không hợp lệ.");
        }

        loadListAndOptions(request);
        request.getRequestDispatcher("/admin/product-manage.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = requireAdmin(request, response);
        if (session == null) {
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        String url = "/admin/product-manage.jsp";

        if (action.equals("insert")) {
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            BigDecimal basePrice = parsePrice(request.getParameter("basePrice"));
            Long brandId = parsePositiveLong(request.getParameter("brandId"));
            List<Long> categoryIds = parseLongList(request.getParameterValues("categoryIds"));

            InsertProductResult result;
            try {
                result = productService.insertProduct(name, description, basePrice, brandId, categoryIds);
            }
            catch (Exception e) {
                System.out.println(e);
                result = InsertProductResult.FAILED;
            }

            if (result == InsertProductResult.SUCCESS) {
                session.setAttribute("productMessage", "Đã thêm sản phẩm thành công.");
                response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
                return;
            }

            String message = switch (result) {
                case NAME_INVALID -> "Tên sản phẩm phải từ 1 đến 255 ký tự.";
                case PRICE_INVALID -> "Giá cơ bản phải từ 0 đến 9.999.999.999,99.";
                case BRAND_INVALID -> "Thương hiệu không hợp lệ hoặc không tồn tại.";
                case CATEGORY_INVALID -> "Danh sách danh mục không hợp lệ.";
                default -> "Không thể thêm sản phẩm. Vui lòng thử lại.";
            };
            preserveForm(request, null, name, description, request.getParameter("basePrice"), brandId, categoryIds);
            request.setAttribute("message", message);
        }
        else if (action.equals("update")) {
            Long productId = parsePositiveLong(request.getParameter("productId"));
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            BigDecimal basePrice = parsePrice(request.getParameter("basePrice"));
            Long brandId = parsePositiveLong(request.getParameter("brandId"));
            List<Long> categoryIds = parseLongList(request.getParameterValues("categoryIds"));

            UpdateProductResult result;
            try {
                result = productService.updateProduct(productId, name, description, basePrice, brandId, categoryIds);
            }
            catch (Exception e) {
                System.out.println(e);
                result = UpdateProductResult.FAILED;
            }

            if (result == UpdateProductResult.SUCCESS) {
                session.setAttribute("productMessage", "Đã cập nhật sản phẩm thành công.");
                response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
                return;
            }

            String message = switch (result) {
                case ID_INVALID -> "ID sản phẩm không hợp lệ.";
                case NOT_FOUND -> "Không tìm thấy sản phẩm.";
                case NAME_INVALID -> "Tên sản phẩm phải từ 1 đến 255 ký tự.";
                case PRICE_INVALID -> "Giá cơ bản phải từ 0 đến 9.999.999.999,99.";
                case BRAND_INVALID -> "Thương hiệu không hợp lệ hoặc không tồn tại.";
                case CATEGORY_INVALID -> "Danh sách danh mục không hợp lệ.";
                default -> "Không thể cập nhật sản phẩm. Vui lòng thử lại.";
            };
            if (result != UpdateProductResult.ID_INVALID && result != UpdateProductResult.NOT_FOUND) {
                preserveForm(request, productId, name, description, request.getParameter("basePrice"), brandId, categoryIds);
            }
            request.setAttribute("message", message);
        }
        else if (action.equals("deactivate") || action.equals("activate")) {
            boolean activate = action.equals("activate");
            Long productId = parsePositiveLong(request.getParameter("productId"));
            UpdateProductResult result = productService.changeProductStatus(productId, activate);
            if (result == UpdateProductResult.SUCCESS) {
                session.setAttribute("productMessage",
                        activate ? "Đã hiện sản phẩm." : "Đã ẩn sản phẩm.");
                response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
                return;
            }
            String message = switch (result) {
                case ID_INVALID -> "ID sản phẩm không hợp lệ.";
                case NOT_FOUND -> "Không tìm thấy sản phẩm.";
                default -> "Không thể đổi trạng thái sản phẩm.";
            };
            request.setAttribute("message", message);
        }
        else if (action.equals("delete")) {
            Long productId = parsePositiveLong(request.getParameter("productId"));
            DeleteProductResult result = productService.deleteProduct(productId);
            if (result == DeleteProductResult.SUCCESS) {
                session.setAttribute("productMessage", "Đã xóa sản phẩm thành công.");
                response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
                return;
            }
            String message = switch (result) {
                case ID_INVALID -> "ID sản phẩm không hợp lệ.";
                case NOT_FOUND -> "Không tìm thấy sản phẩm.";
                case HAS_LINE_ITEMS -> "Sản phẩm đã phát sinh trong giỏ hàng hoặc đơn hàng. Vui lòng ẩn sản phẩm thay vì xóa.";
                default -> "Không thể xóa sản phẩm.";
            };
            request.setAttribute("message", message);
        }
        else {
            request.setAttribute("message", "Thao tác không hợp lệ.");
        }

        loadListAndOptions(request);
        request.getRequestDispatcher(url).forward(request, response);
    }

    private HttpSession requireAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId) || userId <= 0) {
            request.getSession().setAttribute("message", "Vui lòng đăng nhập để quản lý sản phẩm.");
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return null;
        }
        try {
            if (userService.isAdmin(userId)) {
                return session;
            }
        }
        catch (Exception e) {
            System.out.println(e);
        }
        response.sendRedirect(request.getContextPath() + "/home.jsp");
        return null;
    }

    private void loadListAndOptions(HttpServletRequest request) {
        String keyword = request.getParameter("keyword");
        if (keyword == null) {
            keyword = "";
        }
        Long brandId = parsePositiveLong(request.getParameter("brandId"));
        Long categoryId = parsePositiveLong(request.getParameter("categoryId"));
        String activeParam = request.getParameter("active");
        Boolean active = null;
        if ("true".equals(activeParam)) {
            active = Boolean.TRUE;
        }
        else if ("false".equals(activeParam)) {
            active = Boolean.FALSE;
        }

        Integer rawPage = parsePositiveInt(request.getParameter("page"));
        int page = rawPage != null ? rawPage : 1;

        long totalItems = productService.countAdminProducts(keyword, brandId, categoryId, active);
        int totalPages = totalItems > 0 ? (int) Math.ceil((double) totalItems / DEFAULT_PAGE_SIZE) : 1;
        if (page > totalPages) {
            page = totalPages;
        }

        List<Product> products = productService.findAdminProducts(
                keyword, brandId, categoryId, active, page, DEFAULT_PAGE_SIZE);
        if (products == null || totalItems < 0) {
            request.setAttribute("productLoadFailed", true);
            products = List.of();
            totalItems = 0;
            totalPages = 1;
        }

        List<Brand> brands = brandService.getBrands(null);
        List<Category> categories = categoryService.getListCategories();

        request.setAttribute("products", products);
        request.setAttribute("brands", brands != null ? brands : List.of());
        request.setAttribute("categories", categories != null ? categories : List.of());
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedBrandId", brandId);
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedActive", activeParam != null ? activeParam : "all");
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("productLoaded", true);
    }

    private void preserveForm(HttpServletRequest request, Long productId, String name,
                              String description, String rawPrice, Long brandId, List<Long> categoryIds) {
        Product product = new Product();
        product.setProductId(productId);
        product.setName(name);
        product.setDescription(description);
        product.setBasePrice(parsePrice(rawPrice));
        request.setAttribute("formProduct", product);
        request.setAttribute("formBrandId", brandId);
        request.setAttribute("formCategoryIds", categoryIds != null ? categoryIds : List.of());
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

    private BigDecimal parsePrice(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private List<Long> parseLongList(String[] raws) {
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