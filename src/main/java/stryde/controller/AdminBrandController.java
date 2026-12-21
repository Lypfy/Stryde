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
    private final UserService userService = new UserService();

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
        String message = "Không thể lưu thay đổi thương hiệu.";
        boolean success = false;
        if (action == null) {
            action = "";
        }
        try {
            switch (action) {
                case "insert" -> success = brandService.insertBrand(name, logoUrl);
                case "update" ->
                        success = brandService.updateBrand(Long.parseLong(request.getParameter("id")), name, logoUrl);
                case "hide", "restore" -> success = brandService.changeBrandStatus(
                        Long.parseLong(request.getParameter("id")), "restore".equals(action));
                default -> {
                    message = "Thao tác không hợp lệ!";
                }
            }
        } catch (Exception e) {
            System.out.print(e);
            message = "Đã xảy ra lỗi khi xử lý thương hiệu! Vui lòng thử lại.";
        }
        if (success) {
            response.sendRedirect(request.getContextPath() + "/admin/brands");
            return;
        }
        request.setAttribute("error", message);
        request.setAttribute("brands", brandService.getBrands(null));
        request.getRequestDispatcher("/admin/brand-manage.jsp").forward(request, response);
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
                    request.setAttribute("error", "Không tìm thấy thương hiệu!");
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
