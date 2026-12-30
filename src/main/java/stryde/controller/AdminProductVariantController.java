package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.variant.DeleteVariantResult;
import stryde.enums.variant.InsertVariantResult;
import stryde.enums.variant.UpdateVariantResult;
import stryde.model.Color;
import stryde.model.Product;
import stryde.model.ProductVariant;
import stryde.model.Size;
import stryde.service.ColorService;
import stryde.service.ProductService;
import stryde.service.ProductVariantService;
import stryde.service.SizeService;
import stryde.service.UserService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/admin/variants")
public class AdminProductVariantController extends HttpServlet {
    private final ProductVariantService variantService = new ProductVariantService();
    private final ProductService productService = new ProductService();
    private final ColorService colorService = new ColorService();
    private final SizeService sizeService = new SizeService();
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireAdmin(request, response);
        if (session == null) {
            return;
        }

        Long productId = parsePositiveLong(request.getParameter("productId"));
        Product product = productId != null ? productService.getProductForAdmin(productId) : null;
        if (product == null) {
            session.setAttribute("productMessage", "Không tìm thấy sản phẩm để quản lý biến thể.");
            response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
            return;
        }

        String flashMessage = (String) session.getAttribute("variantMessage");
        if (flashMessage != null) {
            request.setAttribute("message", flashMessage);
            session.removeAttribute("variantMessage");
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        if (action.equals("edit")) {
            Long variantId = parsePositiveLong(request.getParameter("variantId"));
            ProductVariant variant = variantId != null ? variantService.getVariantForAdmin(variantId) : null;
            if (variant == null || variant.getProduct() == null
                    || !product.getProductId().equals(variant.getProduct().getProductId())) {
                request.setAttribute("message", "Không tìm thấy biến thể thuộc sản phẩm này.");
            }
            else {
                request.setAttribute("formVariant", variant);
                request.setAttribute("formColorId",
                        variant.getColor() != null ? variant.getColor().getColorId() : null);
                request.setAttribute("formSizeId",
                        variant.getSize() != null ? variant.getSize().getSizeId() : null);
            }
        }
        else if (!action.equals("list")) {
            request.setAttribute("message", "Thao tác không hợp lệ.");
        }

        loadPageData(request, product);
        request.getRequestDispatcher("/admin/variant-manage.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = requireAdmin(request, response);
        if (session == null) {
            return;
        }

        Long productId = parsePositiveLong(request.getParameter("productId"));
        Product product = productId != null ? productService.getProductForAdmin(productId) : null;
        if (product == null) {
            session.setAttribute("productMessage", "Không tìm thấy sản phẩm để quản lý biến thể.");
            response.sendRedirect(request.getContextPath() + "/admin/products?action=list");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        String redirectUrl = request.getContextPath() + "/admin/variants?productId=" + productId;

        if (action.equals("insert")) {
            Long colorId = parsePositiveLong(request.getParameter("colorId"));
            Long sizeId = parsePositiveLong(request.getParameter("sizeId"));
            BigDecimal priceAdjustment = parsePriceAdjustment(request.getParameter("priceAdjustment"));
            Integer stockQuantity = parseNonNegativeInt(request.getParameter("stockQuantity"));

            InsertVariantResult result;
            if (stockQuantity == null) {
                result = InsertVariantResult.STOCK_INVALID;
            }
            else {
                try {
                    result = variantService.insertVariant(productId, colorId, sizeId, priceAdjustment, stockQuantity);
                }
                catch (Exception e) {
                    System.out.println(e);
                    result = InsertVariantResult.FAILED;
                }
            }

            if (result == InsertVariantResult.SUCCESS) {
                session.setAttribute("variantMessage", "Đã thêm biến thể thành công.");
                response.sendRedirect(redirectUrl);
                return;
            }

            String message = switch (result) {
                case PRODUCT_NOT_FOUND -> "Không tìm thấy sản phẩm.";
                case COLOR_INVALID -> "Màu sắc không hợp lệ hoặc đã ngừng sử dụng.";
                case SIZE_INVALID -> "Kích cỡ không hợp lệ hoặc đã ngừng sử dụng.";
                case COMBINATION_EXISTS -> "Tổ hợp màu sắc và kích cỡ này đã tồn tại cho sản phẩm.";
                case PRICE_INVALID -> "Phụ thu giá không hợp lệ (giá bán sau điều chỉnh phải >= 0).";
                case STOCK_INVALID -> "Tồn kho phải là số nguyên >= 0.";
                default -> "Không thể thêm biến thể. Vui lòng thử lại.";
            };
            preserveForm(request, null, colorId, sizeId, priceAdjustment, stockQuantity);
            request.setAttribute("message", message);
        }
        else if (action.equals("update")) {
            Long variantId = parsePositiveLong(request.getParameter("variantId"));
            Long colorId = parsePositiveLong(request.getParameter("colorId"));
            Long sizeId = parsePositiveLong(request.getParameter("sizeId"));
            BigDecimal priceAdjustment = parsePriceAdjustment(request.getParameter("priceAdjustment"));
            Integer stockQuantity = parseNonNegativeInt(request.getParameter("stockQuantity"));

            UpdateVariantResult result;
            if (stockQuantity == null) {
                result = UpdateVariantResult.STOCK_INVALID;
            }
            else {
                try {
                    result = variantService.updateVariant(productId, variantId, colorId, sizeId, priceAdjustment, stockQuantity);
                }
                catch (Exception e) {
                    System.out.println(e);
                    result = UpdateVariantResult.FAILED;
                }
            }

            if (result == UpdateVariantResult.SUCCESS) {
                session.setAttribute("variantMessage", "Đã cập nhật biến thể thành công.");
                response.sendRedirect(redirectUrl);
                return;
            }

            String message = switch (result) {
                case ID_INVALID -> "ID biến thể không hợp lệ.";
                case NOT_FOUND -> "Không tìm thấy biến thể thuộc sản phẩm này.";
                case COLOR_INVALID -> "Màu sắc không hợp lệ hoặc đã ngừng sử dụng.";
                case SIZE_INVALID -> "Kích cỡ không hợp lệ hoặc đã ngừng sử dụng.";
                case COMBINATION_EXISTS -> "Tổ hợp màu sắc và kích cỡ này đã tồn tại cho sản phẩm.";
                case PRICE_INVALID -> "Phụ thu giá không hợp lệ (giá bán sau điều chỉnh phải >= 0).";
                case STOCK_INVALID -> "Tồn kho phải là số nguyên >= 0.";
                default -> "Không thể cập nhật biến thể. Vui lòng thử lại.";
            };
            if (result != UpdateVariantResult.ID_INVALID && result != UpdateVariantResult.NOT_FOUND) {
                preserveForm(request, variantId, colorId, sizeId, priceAdjustment, stockQuantity);
            }
            request.setAttribute("message", message);
        }
        else if (action.equals("updateStock")) {
            Long variantId = parsePositiveLong(request.getParameter("variantId"));
            Integer stockQuantity = parseNonNegativeInt(request.getParameter("stockQuantity"));
            UpdateVariantResult result = stockQuantity == null
                    ? UpdateVariantResult.STOCK_INVALID
                    : variantService.updateStock(productId, variantId, stockQuantity);
            if (result == UpdateVariantResult.SUCCESS) {
                session.setAttribute("variantMessage", "Đã cập nhật tồn kho thành công.");
                response.sendRedirect(redirectUrl);
                return;
            }
            String message = switch (result) {
                case ID_INVALID -> "ID biến thể không hợp lệ.";
                case NOT_FOUND -> "Không tìm thấy biến thể thuộc sản phẩm này.";
                case STOCK_INVALID -> "Tồn kho phải là số nguyên >= 0.";
                default -> "Không thể cập nhật tồn kho.";
            };
            request.setAttribute("message", message);
        }
        else if (action.equals("deactivate") || action.equals("activate")) {
            boolean activate = action.equals("activate");
            Long variantId = parsePositiveLong(request.getParameter("variantId"));
            UpdateVariantResult result = variantService.changeVariantStatus(productId, variantId, activate);
            if (result == UpdateVariantResult.SUCCESS) {
                session.setAttribute("variantMessage",
                        activate ? "Đã bật bán biến thể." : "Đã tắt bán biến thể.");
                response.sendRedirect(redirectUrl);
                return;
            }
            String message = switch (result) {
                case ID_INVALID -> "ID biến thể không hợp lệ.";
                case NOT_FOUND -> "Không tìm thấy biến thể thuộc sản phẩm này.";
                default -> "Không thể đổi trạng thái biến thể.";
            };
            request.setAttribute("message", message);
        }
        else if (action.equals("delete")) {
            Long variantId = parsePositiveLong(request.getParameter("variantId"));
            DeleteVariantResult result = variantService.deleteVariant(productId, variantId);
            if (result == DeleteVariantResult.SUCCESS) {
                session.setAttribute("variantMessage", "Đã xóa biến thể thành công.");
                response.sendRedirect(redirectUrl);
                return;
            }
            String message = switch (result) {
                case ID_INVALID -> "ID biến thể không hợp lệ.";
                case NOT_FOUND -> "Không tìm thấy biến thể thuộc sản phẩm này.";
                case HAS_LINE_ITEMS -> "Biến thể đã phát sinh trong giỏ hàng hoặc đơn hàng. Vui lòng tắt bán thay vì xóa.";
                default -> "Không thể xóa biến thể.";
            };
            request.setAttribute("message", message);
        }
        else {
            request.setAttribute("message", "Thao tác không hợp lệ.");
        }

        loadPageData(request, product);
        request.getRequestDispatcher("/admin/variant-manage.jsp").forward(request, response);
    }

    private HttpSession requireAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId) || userId <= 0) {
            request.getSession().setAttribute("message", "Vui lòng đăng nhập để quản lý biến thể.");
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

    private void loadPageData(HttpServletRequest request, Product product) {
        List<ProductVariant> variants = variantService.findByProductId(product.getProductId());
        if (variants == null) {
            request.setAttribute("variantLoadFailed", true);
            variants = List.of();
        }
        List<Color> colors = colorService.getListColors();
        List<Size> sizes = sizeService.getListSizes();

        request.setAttribute("product", product);
        request.setAttribute("variants", variants);
        request.setAttribute("colors", colors != null ? colors : List.of());
        request.setAttribute("sizes", sizes != null ? sizes : List.of());
        request.setAttribute("variantLoaded", true);
    }

    private void preserveForm(HttpServletRequest request, Long variantId, Long colorId, Long sizeId,
                              BigDecimal priceAdjustment, Integer stockQuantity) {
        ProductVariant variant = new ProductVariant();
        variant.setVariantId(variantId);
        variant.setPriceAdjustment(priceAdjustment != null ? priceAdjustment : BigDecimal.ZERO);
        variant.setStockQuantity(stockQuantity != null ? stockQuantity : 0);
        request.setAttribute("formVariant", variant);
        request.setAttribute("formColorId", colorId);
        request.setAttribute("formSizeId", sizeId);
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

    private Integer parseNonNegativeInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val >= 0 ? val : null;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parsePriceAdjustment(String raw) {
        if (raw == null || raw.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw.trim());
        }
        catch (NumberFormatException e) {
            return null;
        }
    }
}
