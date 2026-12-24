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

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");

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

        if (product == null) {
            request.setAttribute("message", "Product not found.");
            request.getRequestDispatcher("/product-details.jsp").forward(request, response);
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

        request.getRequestDispatcher("/review")
                .forward(request, response);


    }
}
