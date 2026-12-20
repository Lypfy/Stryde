package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.model.Brand;
import stryde.service.BrandService;
import stryde.service.UserService;

import java.io.IOException;

@WebServlet("/admin/brands")
public class AdminBrandController extends HttpServlet {
    private final BrandService brandService = new BrandService();
    private final UserService userService =  new UserService();
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (!userService.isAdmin(userId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = request.getParameter("action");
        String name = request.getParameter("name");
        String logoUrl = request.getParameter("logoUrl");
        if (action == null) {
            action = "";
        }
        try {
            if (action.equals("insert")) {
                brandService.insertBrand(name, logoUrl);
            }  else if (action.equals("update")) {
                Long id = Long.parseLong(request.getParameter("id"));
                brandService.updateBrand(id, name, logoUrl);
            } else if (action.equals("hide")) {
                Long id = Long.parseLong(request.getParameter("id"));
                brandService.changeBrandStatus(id, false);
            } else if (action.equals("restore")) {
                Long id = Long.parseLong(request.getParameter("id"));
                brandService.changeBrandStatus(id, true);
            }
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("brands", brandService.getBrands(null));
            request.getRequestDispatcher("/admin/brand-manage.jsp").forward(request, response);
        }
    }
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
        throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        Long userId = session != null ? (Long) session.getAttribute("userId") : null;
        if (!userService.isAdmin(userId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = request.getParameter("action");
        String keyword = request.getParameter("keyword");
        if (action == null) {
            action = "list";
        }
        if (action.equals("edit")) {
            try {
                Long id = Long.parseLong(request.getParameter("id"));
                Brand editBrand = brandService.getBrandById(id);
                if (editBrand == null) {
                    request.setAttribute("error", "Không tìm thấy thương hiệu!" );
                } else {
                    request.setAttribute("editBrand", editBrand);
                }
            } catch (NumberFormatException e) {
                request.setAttribute("error", "ID thương hiệu không hợp lệ!");
            }
        }
        request.setAttribute("brands", brandService.getBrands(keyword));
        request.setAttribute("keyword", keyword);
        request.getRequestDispatcher("/admin/brand-manage.jsp").forward(request, response);
    }
}
