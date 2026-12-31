package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.model.User;
import stryde.service.UserService;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/user")
public class AdminUserController extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Long userId = requireAdmin(request, response);
            if (userId == null) return;

            HttpSession session = request.getSession(false);
            request.setAttribute("message", session.getAttribute("message"));
            session.removeAttribute("message");

            String action = request.getParameter("action");
            if (action != null && !"getListUsers".equals(action)) {
                request.setAttribute("message", "Invalid user management action.");
            }

            loadUsers(request);
        }
        catch (Exception e) {
            System.out.println(e);
            request.setAttribute("message", "Unable to load users. Please try again later.");
        }

        request.setAttribute("userListLoaded", true);
        request.getRequestDispatcher("/admin/user-manage.jsp").forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            Long userId = requireAdmin(request, response);
            if (userId == null) return;

            String action = request.getParameter("action");
            String message;
            if ("lockAccount".equals(action) || "unlockAccount".equals(action)) {
                Long targetUserId = Long.valueOf(request.getParameter("targetUserId"));
                if ("lockAccount".equals(action)) {
                    boolean success = userService.lockAccount(userId, targetUserId);
                    message = success ? "Account locked successfully." : "Unable to lock account.";
                }
                else {
                    boolean success = userService.unlockAccount(userId, targetUserId);
                    message = success ? "Account unlocked successfully." : "Unable to unlock account.";
                }
            }
            else {
                message = "Invalid user management action.";
            }
            request.getSession(false).setAttribute("message", message);
        }
        catch (Exception e) {
            System.out.println(e);
            request.setAttribute("message", "Unable to update account. Please try again later.");
            try {
                loadUsers(request);
            }
            catch (Exception loadEx) {
                System.out.println(loadEx);
            }
            request.setAttribute("userListLoaded", true);
            request.getRequestDispatcher("/admin/user-manage.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/admin/user?action=getListUsers");
    }

    private void loadUsers(HttpServletRequest request) {
        List<User> users = userService.getListUsers();
        if (users == null) {
            users = List.of();
        }
        int activeCount = 0;
        int adminCount = 0;
        for (User account : users) {
            if (account.isActive()) activeCount++;
            if (account.isAdmin()) adminCount++;
        }
        request.setAttribute("users", users);
        request.setAttribute("totalUsers", users.size());
        request.setAttribute("activeUsers", activeCount);
        request.setAttribute("lockedUsers", users.size() - activeCount);
        request.setAttribute("adminUsers", adminCount);
    }

    private Long requireAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId)
                || !userService.isAdmin(userId)) {
            response.sendRedirect(request.getContextPath() + "/home.jsp");
            return null;
        }
        return userId;
    }
}
