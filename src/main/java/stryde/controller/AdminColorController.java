package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.ColorResult;
import stryde.model.Color;
import stryde.service.ColorService;
import stryde.service.UserService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/colors")
public class AdminColorController extends HttpServlet {
    private final ColorService colorService = new ColorService();
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmind(request, response)) return;

        HttpSession session = request.getSession(false);
        String message = (String) session.getAttribute("message");
        session.removeAttribute("message");

        try {
            String action = request.getParameter("action");
            if ("edit".equals(action)) {
                Integer colorId = Integer.valueOf(request.getParameter("colorId"));
                Color color = colorService.getColorById(colorId);
                if (color == null) {
                    message = "Không tìm thấy màu sắc.";
                } else {
                    request.setAttribute("formColor", color);
                }
            } else if (action != null && !"list".equals(action)) {
                message = "Thao tác không hợp lệ.";
            }
        } catch (Exception e) {
            System.out.println(e);
            message = "Không thể tải màu sắc. Vui lòng kiểm tra colorId và thử lại.";
        }

        request.setAttribute("message", message);
        showColors(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!isAdmind(request, response)) return;

        HttpSession session = request.getSession(false);
        String token = (String) session.getAttribute("colorToken");
        if (token == null || !token.equals(request.getParameter("token"))) {
            request.setAttribute("message", "Yêu cầu không hợp lệ. Vui lòng tải lại trang và thử lại.");
            showColors(request, response);
            return;
        }

        String action = request.getParameter("action");
        String message;
        ColorResult result = ColorResult.INVALID_ACTION;

        try {
            if ("insert".equals(action) || "update".equals(action)) {
                Color color = new Color();
                color.setName(request.getParameter("name"));
                color.setHexCode(request.getParameter("hexCode"));
                request.setAttribute("formColor", color);

                if ("update".equals(action)) {
                    color.setColorId(Integer.valueOf(request.getParameter("colorId")));
                    result = colorService.update(color);
                } else {
                    result = colorService.insert(color);
                }
            } else if ("deactivate".equals(action)) {
                Integer colorId = Integer.valueOf(request.getParameter("colorId"));
                result = colorService.deactivate(colorId);
            } else if ("activate".equals(action)) {
                Integer colorId = Integer.valueOf(request.getParameter("colorId"));
                result = colorService.activate(colorId);
            } else if ("delete".equals(action)) {
                Integer colorId = Integer.valueOf(request.getParameter("colorId"));
                result = colorService.delete(colorId);
            }
            message = getMessage(result, action);
        } catch (Exception e) {
            System.out.println(e);
            result = ColorResult.FAILED;
            message = "Không thể xử lý. Vui lòng kiểm tra thông tin và thử lại.";
        }

        if (result == ColorResult.SUCCESS) {
            session.setAttribute("message", message);
            response.sendRedirect(request.getContextPath() + "/admin/colors");
        } else {
            request.setAttribute("message", message);
            showColors(request, response);
        }
    }

    private boolean isAdmind(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId) || userId <= 0) {
            request.getSession().setAttribute("message", "Vui lòng đăng nhập để quản lý màu sắc.");
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return false;
        }
        String message = "Chỉ quản trị viên đang hoạt động mới có thể quản lý màu sắc.";
        try {
            if (userService.isAdmin(userId)) return true;
        } catch (Exception e) {
            System.out.println(e);
            message = "Không thể xác minh quyền quản trị. Vui lòng thử lại.";
        }
        request.setAttribute("message", message);
        response.sendError(HttpServletResponse.SC_FORBIDDEN, message);
        return false;
    }

    private void showColors(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Color> colors = null;
        try {
            colors = colorService.getListColors();
        } catch (Exception e) {
            System.out.println(e);
        }
        if (colors == null) {
            request.setAttribute("message", "Không thể tải danh sách màu sắc. Vui lòng thử lại.");
            request.setAttribute("colorLoadFailed", true);
            colors = List.of();
        }
        HttpSession session = request.getSession(false);
        if (session.getAttribute("colorToken") == null) {
            session.setAttribute("colorToken", UUID.randomUUID().toString());
        }
        request.setAttribute("colors", colors);
        request.setAttribute("colorLoaded", true);
        request.getRequestDispatcher("/admin/color-manage.jsp").forward(request, response);
    }

    private String getMessage(ColorResult result, String action) {
        return switch (result) {
            case SUCCESS -> {
                if ("delete".equals(action)) yield "Đã xóa màu sắc thành công.";
                if ("deactivate".equals(action)) yield "Đã ngừng sử dụng màu sắc.";
                if ("activate".equals(action)) yield "Đã kích hoạt lại màu sắc.";
                yield "Đã lưu màu sắc thành công.";
            }
            case NAME_INVALID -> "Tên màu phải có độ dài từ 1 đến 255 ký tự.";
            case HEX_INVALID -> "Mã màu không hợp lệ. Vui lòng nhập theo định dạng #RRGGBB (ví dụ #FF0000).";
            case NAME_EXISTS -> "Tên màu này đã tồn tại.";
            case NOT_FOUND -> "Không tìm thấy màu sắc.";
            case HAS_VARIANTS -> "Màu sắc đang được biến thể sản phẩm sử dụng. Vui lòng ngừng sử dụng thay vì xóa.";
            case INVALID_ACTION -> "Thao tác không hợp lệ.";
            default -> "Không thể lưu thay đổi màu sắc. Vui lòng thử lại.";
        };
    }
}