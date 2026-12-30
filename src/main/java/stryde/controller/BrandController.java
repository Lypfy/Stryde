package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import stryde.model.Brand;
import stryde.service.BrandService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Route /product đã chuyển qua ProductController
public class BrandController extends HttpServlet {
    private final BrandService brandService = new BrandService();
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String[] rawBrandIds = request.getParameterValues("brandId");
        List<Long>  selectedBrandIds = new ArrayList<>();
        if (rawBrandIds != null) {
            for (String s :  rawBrandIds) {
                try {
                    selectedBrandIds.add(Long.parseLong(s));
                } catch (Exception e) {
                    System.out.print(e);
                }
            }
        }
        request.setAttribute("brands", brandService.getActiveBrands());
        request.setAttribute("selectedBrandIds", selectedBrandIds);
        request.getRequestDispatcher("/product.jsp").forward(request, response);
        }
}
