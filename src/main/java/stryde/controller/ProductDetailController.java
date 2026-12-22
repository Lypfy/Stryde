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
import java.util.List;

@WebServlet("/product-details")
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

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");

        Integer productId ;

        String message = null;

        String requestedId = request.getParameter("productId");
        if (requestedId == null) {
            requestedId = request.getParameter("id");
        }

        try {
            productId = requestedId == null ? 4 : Integer.parseInt(requestedId);

            if (productId <= 0 ) {
                message = "ID sản phẩm không hợp lệ.";

                request.setAttribute("message", message);
                request.getRequestDispatcher("/product-details.jsp")
                        .forward(request, response);
                return;
            }

        } catch (NumberFormatException e) {
            message = "ID sản phẩm không hợp lệ hoặc không tồn tại.";

            request.setAttribute("message", message);
            request.getRequestDispatcher("/product-details.jsp")
                    .forward(request, response);
            return;
        }

        Product product = productService.getProductById(productId);

        if (product == null) {
            response.sendError(404);
            return;
        }


        List<Color> colors = productVariantService.getColor(productId);
        List<Size>  sizes = productVariantService.getSize(productId);
        ProductImage productImage = productVariantService.getProductImage(productId);
        List<ProductVariant> productVariants = productService.getProductVariants(productId);
        List<Product> relatedProducts = productService.getRelatedProducts(productId);

        request.setAttribute("product", product);
        request.setAttribute("colors", colors);
        request.setAttribute("sizes", sizes);
        request.setAttribute("productImage", productImage);
        request.setAttribute("productVariants", productVariants);
        request.setAttribute("relatedProducts", relatedProducts);

        request.getRequestDispatcher("/product-details.jsp")
                .forward(request, response);


    }
}
