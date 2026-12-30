package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.model.*;
import stryde.service.ProductService;
import stryde.service.ProductVariantService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet({"/product-detail", "/product-details"})
public class ProductDetailController extends HttpServlet {
    private final ProductService productService = new ProductService();
    private final ProductVariantService productVariantService = new ProductVariantService();


    @Override
    protected void doPost (HttpServletRequest request, HttpServletResponse response)
        throws IOException, ServletException{


    }

    @Override
    protected void doGet (HttpServletRequest request, HttpServletResponse response)
        throws IOException, ServletException{

        HttpSession session = request.getSession(false);

        Long productId ;

        String message = null;

        String requestedId = request.getParameter("productId");
        if (requestedId == null) {
            requestedId = request.getParameter("id");
        }

        try {
            productId = requestedId == null ? 4L : Long.parseLong(requestedId);

            if (productId <= 0 ) {
                message = "Invalid product ID.";

                request.setAttribute("message", message);
                request.getRequestDispatcher("/product-details.jsp")
                        .forward(request, response);
                return;
            }

        } catch (Exception e) {
            System.out.println(e);
            message = "Invalid or missing product ID.";

            request.setAttribute("message", message);
            request.getRequestDispatcher("/product-details.jsp")
                    .forward(request, response);
            return;
        }

        Product product = productService.getProductById(productId);

        if (product == null || !product.isActive()) {
            request.setAttribute("message", "Sản phẩm không tồn tại hoặc đã ngừng kinh doanh");
            request.getRequestDispatcher("/product-details.jsp").forward(request, response);
            return;
        }


        List<Color> colors = productVariantService.getColor(productId);
        List<Size>  sizes = productVariantService.getSize(productId);
        ProductImage productImage = productVariantService.getProductImage(productId);
        List<ProductVariant> productVariants = productService.getProductVariants(productId);
        List<Product> relatedProducts = productService.getRelatedProducts(productId);

        Long selectedColorId = parsePositiveLong(request.getParameter("colorId"));
        Long selectedSizeId = parsePositiveLong(request.getParameter("sizeId"));

        // Tính các size hợp lệ với màu đang chọn và ảnh theo màu
        Set<Long> validSizeIds = new HashSet<>();
        String displayImage = productImage != null && productImage.getImageUrl() != null
                ? productImage.getImageUrl()
                : "";

        if (selectedColorId != null && productVariants != null) {
            for (ProductVariant pv : productVariants) {
                if (pv.isActive() && pv.getColor() != null
                        && selectedColorId.equals(pv.getColor().getColorId())) {
                    if (pv.getSize() != null) {
                        validSizeIds.add(pv.getSize().getSizeId());
                    }
                    if (pv.getProductImage() != null && pv.getProductImage().getImageUrl() != null) {
                        displayImage = pv.getProductImage().getImageUrl();
                    }
                }
            }
            if (selectedSizeId != null && !validSizeIds.contains(selectedSizeId)) {
                selectedSizeId = null;
            }
        }

        // Tìm biến thể khớp cả màu và size để cập nhật giá, ảnh và tồn kho
        ProductVariant selectedVariant = null;
        BigDecimal displayPrice = product.getBasePrice() != null ? product.getBasePrice() : BigDecimal.ZERO;
        if (selectedColorId != null && selectedSizeId != null && productVariants != null) {
            for (ProductVariant pv : productVariants) {
                if (pv.isActive()
                        && pv.getColor() != null && selectedColorId.equals(pv.getColor().getColorId())
                        && pv.getSize() != null && selectedSizeId.equals(pv.getSize().getSizeId())) {
                    selectedVariant = pv;
                    BigDecimal adj = pv.getPriceAdjustment() != null ? pv.getPriceAdjustment() : BigDecimal.ZERO;
                    displayPrice = displayPrice.add(adj);
                    if (pv.getProductImage() != null && pv.getProductImage().getImageUrl() != null) {
                        displayImage = pv.getProductImage().getImageUrl();
                    }
                    break;
                }
            }
        }

        boolean canBuy = selectedVariant != null && selectedVariant.getStockQuantity() > 0;

        request.setAttribute("product", product);
        request.setAttribute("colors", colors);
        request.setAttribute("sizes", sizes);
        request.setAttribute("productImage", productImage);
        request.setAttribute("productVariants", productVariants);
        request.setAttribute("relatedProducts", relatedProducts);
        request.setAttribute("selectedColorId", selectedColorId);
        request.setAttribute("selectedSizeId", selectedSizeId);
        request.setAttribute("validSizeIds", validSizeIds);
        request.setAttribute("selectedVariant", selectedVariant);
        request.setAttribute("displayPrice", displayPrice);
        request.setAttribute("displayImage", displayImage);
        request.setAttribute("canBuy", canBuy);

        request.getRequestDispatcher("/review")
                .forward(request, response);
    }

    private Long parsePositiveLong(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            long val = Long.parseLong(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
