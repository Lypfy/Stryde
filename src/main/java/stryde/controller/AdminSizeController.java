package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.SizeResult;
import stryde.model.Size;
import stryde.service.SizeService;
import stryde.service.UserService;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/sizes")
public class AdminSizeController extends HttpServlet {
    private final SizeService sizeService = new SizeService();
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) return;

        HttpSession session = request.getSession(false);
        String message = (String) session.getAttribute("message");
        session.removeAttribute("message");

        try {
            String action = request.getParameter("action");
            if ("edit".equals(action)) {
                Integer sizeId = Integer.valueOf(request.getParameter("sizeId"));
                Size size = sizeService.getSizeById(sizeId);
                if (size == null) {
                    message = "Không tìm thấy kích cỡ.";
                } else {
                    request.setAttribute("formSize", size);
                }
            } else if (action != null && !"list".equals(action)) {
                message = "Thao tác không hợp lệ.";
            }
        } catch (Exception e) {
            System.out.println(e);
            message = "Không thể tải kích cỡ. Vui lòng kiểm tra ID và thử lại.";
        }

        request.setAttribute("message", message);
        showSizes(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!isAdmin(request, response)) return;

        HttpSession session = request.getSession(false);
        String token = (String) session.getAttribute("sizeToken");
        if (token == null || !token.equals(request.getParameter("token"))) {
            request.setAttribute("message", "Yêu cầu không hợp lệ. Vui lòng tải lại trang và thử lại.");
            showSizes(request, response);
            return;
        }

        String action = request.getParameter("action");
        String message;
        SizeResult result = SizeResult.INVALID_ACTION;

        try {
            if ("insert".equals(action) || "update".equals(action)) {
                Size size = new Size();
                if ("update".equals(action)) {
                    size.setSizeId(Integer.valueOf(request.getParameter("sizeId")));
                }
                request.setAttribute("formSize", size);

                String rawValue = request.getParameter("sizeValue");
                if (rawValue == null || rawValue.isBlank()) {
                    result = SizeResult.VALUE_INVALID;
                } else {
                    size.setSizeValue(Integer.parseInt(rawValue.trim()));
                    result = "update".equals(action)
                            ? sizeService.update(size)
                            : sizeService.insert(size);
                }
            } else if ("deactivate".equals(action)) {
                Integer sizeId = Integer.valueOf(request.getParameter("sizeId"));
                result = sizeService.deactivate(sizeId);
            } else if ("activate".equals(action)) {
                Integer sizeId = Integer.valueOf(request.getParameter("sizeId"));
                result = sizeService.activate(sizeId);
            } else if ("delete".equals(action)) {
                Integer sizeId = Integer.valueOf(request.getParameter("sizeId"));
                result = sizeService.delete(sizeId);
            }
            message = getMessage(result, action);
        } catch (NumberFormatException e) {
            System.out.println(e);
            result = SizeResult.VALUE_INVALID;
            message = "Giá trị kích cỡ hoặc ID phải là số nguyên hợp lệ.";
        } catch (Exception e) {
            System.out.println(e);
            result = SizeResult.FAILED;
            message = "Không thể xử lý kích cỡ. Vui lòng kiểm tra thông tin và thử lại.";
        }

        if (result == SizeResult.SUCCESS) {
            session.setAttribute("message", message);
            response.sendRedirect(request.getContextPath() + "/admin/sizes");
        } else {
            request.setAttribute("message", message);
            showSizes(request, response);
        }
    }

    private boolean isAdmin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId) || userId <= 0) {
            request.getSession().setAttribute("message", "Vui lòng đăng nhập để quản lý kích cỡ.");
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return false;
        }
        String message = "Chỉ quản trị viên đang hoạt động mới có thể quản lý kích cỡ.";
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

    private void showSizes(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Size> sizes = null;
        try {
            sizes = sizeService.getListSizes();
        } catch (Exception e) {
            System.out.println(e);
        }
        if (sizes == null) {
            request.setAttribute("message", "Không thể tải danh sách kích cỡ. Vui lòng thử lại.");
            request.setAttribute("sizeLoadFailed", true);
            sizes = List.of();
        }
        HttpSession session = request.getSession(false);
        if (session.getAttribute("sizeToken") == null) {
            session.setAttribute("sizeToken", UUID.randomUUID().toString());
        }
        request.setAttribute("sizes", sizes);
        request.setAttribute("sizeLoaded", true);
        request.getRequestDispatcher("/admin/size-manage.jsp").forward(request, response);
    }

    private String getMessage(SizeResult result, String action) {
        return switch (result) {
            case SUCCESS -> {
                if ("delete".equals(action)) yield "Đã xóa kích cỡ thành công.";
                if ("deactivate".equals(action)) yield "Đã ngừng sử dụng kích cỡ.";
                if ("activate".equals(action)) yield "Đã kích hoạt lại kích cỡ.";
                yield "Đã lưu kích cỡ thành công.";
            }
            case VALUE_INVALID -> "Kích cỡ phải là số nguyên từ " + SizeService.MIN_SIZE + " đến " + SizeService.MAX_SIZE + ".";
            case VALUE_EXISTS -> "Kích cỡ này đã tồn tại.";
            case NOT_FOUND -> "Không tìm thấy kích cỡ.";
            case HAS_VARIANTS -> "Kích cỡ đang được biến thể sản phẩm sử dụng. Vui lòng ngừng sử dụng thay vì xóa.";
            case INVALID_ACTION -> "Thao tác không hợp lệ.";
            default -> "Không thể lưu thay đổi kích cỡ. Vui lòng thử lại.";
        };
    }
}
