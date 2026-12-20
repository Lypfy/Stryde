package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import stryde.enums.user.PasswordResult;
import stryde.enums.user.UpdateProfileResult;
import stryde.model.User;
import stryde.service.UserService;
import stryde.util.MailUtil;

import java.io.IOException;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import stryde.enums.UserRole;

@WebServlet("/user")
public class UserController extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        String url = "/home.jsp";
        if (action == null) {
            action = "join";
        }

        if (action.equals("join")) {
            url = "/home.jsp";
        }
        else if (action.equals("logout")) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        else if (action.equals("register")) {
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String phone = request.getParameter("phone");

            User user = new User(fullName, email, password, phone);
            Map<String, String> errors = userService.validate(user);
            if (!errors.isEmpty()) {
                request.setAttribute("errors", errors);
                url = "/register.jsp";
            }
            else {
                if (!userService.insert(user)) {
                    request.setAttribute("message", "System error, please try again!");
                    url = "/register.jsp";
                }
                else {
                    request.setAttribute("message", "Registration successful!");
                    url = "/home.jsp";
                }
            }
        }
        else if (action.equals("login")) {
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            User user = userService.login(email, password);

            if (user != null) {
                // Có thể tạo session và khiến server gửi cookie JSESSIONID
                HttpSession session = request.getSession();
                request.changeSessionId();
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("fullName", user.getFullName());
                session.setAttribute("phone", user.getPhone());
                // Hết hạn sau 1 tuần không có request được tính là truy cập session.
                session.setMaxInactiveInterval(60 * 60 * 24 * 7);
                String redirectUrl = user.getRole() == UserRole.ADMIN
                        ? "/admin.jsp" : "/home.jsp";
                response.sendRedirect(request.getContextPath() + redirectUrl);
                return;
            }
            else {
                request.setAttribute("message", "Login Failed");
                url = "/login.jsp";
            }
        }
        else if (action.equals("forgotPassword")) {
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            PasswordResult password_result = userService.isValidPassword(password);
            email = (email != null) ? email.trim() : "";
            String message = null;
            if (email.isEmpty()) {
                message = "Please enter your email.";
                url = "/forgot-password.jsp";
            }
            else if (password_result != PasswordResult.SUCCESS) {
                url = "/forgot-password.jsp";
                if (password_result == PasswordResult.TOO_SHORT) {
                    message = "Password must be at least 8 characters long!";
                }
                else {
                    message = "Password must not exceed 64 characters!";
                }
            }
            else if (!userService.existEmail(email)) {
                message = "Email not available";
                url = "/forgot-password.jsp";
            }
            else {
                try {
                    MailUtil resend = new MailUtil();
                    resend.sendOtp(request, email);

                    HttpSession session = request.getSession();
                    session.setAttribute("resetEmail", email);
                    session.setAttribute("resetPassword", password);

                    url = "/verify-otp.jsp";
                } catch (Exception e) {
                    System.out.println(e);
                    message = "Send OTP failed";
                    url = "/forgot-password.jsp";
                }
            }
            request.setAttribute("message", message);
        }
        else if (action.equals("verifyOTP")) {
            String otp = request.getParameter("otpValue");
            String message = null;
            HttpSession session = request.getSession(false);
            Long expiresAt = session == null
                    ? null
                    : (Long) session.getAttribute("otpExpiresAt");

            if (session == null) {
                message = "Session expired. Please request a new OTP.";
                url = "/forgot-password.jsp";
            }
            else if (expiresAt == null || System.currentTimeMillis() >= expiresAt) {
                message = "OTP expired. Please request a new OTP.";
                session.removeAttribute("otp");
                session.removeAttribute("otpExpiresAt");
                session.removeAttribute("resetEmail");
                session.removeAttribute("resetPassword");
                url = "/forgot-password.jsp";
            }

            else if (otp == null || !otp.equals(session.getAttribute("otp"))) {
                message = "Wrong OTP";
                url = "/verify-otp.jsp";
            }
            else {
                String email = (String) session.getAttribute("resetEmail");
                String password = (String) session.getAttribute("resetPassword");

                if (email == null || password == null) {
                    message = "Please repeat the forgot password step.";
                    url = "/forgot-password.jsp";
                }
                else if (userService.updatePassword(email, password)) {
                    // Đổi thành công thì xóa thông tin dùng để đặt lại mật khẩu
                    session.removeAttribute("otp");
                    session.removeAttribute("resetEmail");
                    session.removeAttribute("resetPassword");
                    session.removeAttribute("otpExpiresAt");

                    message = "Update password successfully";
                    url = "/login.jsp";
                }
                else {
                    message = "Unable to change password. Please try again.";
                    url = "/verify-otp.jsp";
                }
            }
            request.setAttribute("message", message);
        }
        else if (action.equals("resendOTP")) {
            HttpSession session = request.getSession(false);
            String message = null;
            if (session == null) {
                message = "Session expired. Please request a new OTP.";
                url = "/forgot-password.jsp";
            }
            else {
                String email = (String) session.getAttribute("resetEmail");
                String password = (String) session.getAttribute("resetPassword");
                if (email == null || password == null) {
                    message = "Please repeat the forgot password step.";
                    url = "/forgot-password.jsp";
                }
                else {
                    try {
                        MailUtil mailUtil = new MailUtil();
                        mailUtil.sendOtp(request, email);
                        url = "/verify-otp.jsp";
                    }
                    catch (Exception e) {
                        System.out.println(e);
                        message = "Send OTP failed";
                        url = "/forgot-password.jsp";
                    }

                }
            }
            request.setAttribute("message", message);
        }
        else if (action.equals("changePassword")) {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            String currentPassword = request.getParameter("currentPassword");
            String newPassword = request.getParameter("newPassword");
            String confirmPassword = request.getParameter("confirmPassword");

            String message;
            PasswordResult result = userService.changePassword(
                    currentPassword, newPassword, confirmPassword, userId);

            if (result == PasswordResult.USER_NOT_FOUND) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }

            switch (result) {
                case MISSING_FIELDS:
                    message = "Please fill in all password fields.";
                    break;
                case CURRENTPASSWORD_WRONG:
                    message = "Current password is incorrect.";
                    break;
                case CONFIRMPASSWORD_WRONG:
                    message = "Password confirmation does not match.";
                    break;
                case TOO_SHORT:
                    message = "Password must be at least 8 characters long.";
                    break;
                case TOO_LONG:
                    message = "Password must not exceed 64 characters.";
                    break;
                case SUCCESS:
                    request.changeSessionId();
                    message = "Password changed successfully.";
                    break;
                default:
                    message = "Unable to change password. Please try again.";
            }

            request.setAttribute("changePasswordMessage", message);
            url = "/home.jsp";
        }
        else if (action.equals("updateProfile")) {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                return;
            }
            String token = (String) session.getAttribute("profileToken");
            if (token == null || !token.equals(request.getParameter("token"))) {
                session.setAttribute("message", "Invalid request. Please reload the page and try again.");
                response.sendRedirect(request.getContextPath() + "/user?action=profile&edit=true");
                return;
            }
            Long userId = (Long) session.getAttribute("userId");
            String fullName = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            fullName = fullName == null ? "" : fullName.trim();
            phone = phone == null ? "" : phone.trim();

            String message;
            try {
                UpdateProfileResult result = userService.updateProfile(userId, fullName, phone);
                switch (result) {
                    case SUCCESS:
                        session.setAttribute("fullName", fullName);
                        session.setAttribute("phone", phone);
                        session.setAttribute("message", "Profile updated successfully.");
                        response.sendRedirect(request.getContextPath() + "/user?action=profile");
                        return;
                    case FULLNAME_INVALID:
                        message = "Full name must be between 1 and 255 characters.";
                        break;
                    case PHONE_INVALID:
                        message = "Phone number must contain 8–15 digits.";
                        break;
                    case USER_NOT_FOUND:
                        session.invalidate();
                        response.sendRedirect(request.getContextPath() + "/login.jsp");
                        return;
                    default:
                        message = "Unable to update profile. Please try again.";
                }
            }
            catch (Exception e) {
                System.out.println(e);
                message = "Unable to update profile. Please try again.";
            }

            request.setAttribute("tab", "profile");
            request.setAttribute("profileLoaded", true);
            request.setAttribute("profileEditing", true);
            request.setAttribute("profileSubmitted", true);
            request.setAttribute("profileFullName", fullName);
            request.setAttribute("profilePhone", phone);
            request.setAttribute("message", message);
            url = "/user.jsp";
        }
        else if (action.equals("lockAccount")) {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            User user = userService.getUserById(userId);

            if (user == null || !user.isActive()
                    || user.getRole() != UserRole.ADMIN) {
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }
            try {
                Long targetUserId = Long.valueOf(request.getParameter("targetUserId"));
                Boolean result = userService.lockAccount(userId, targetUserId);
                session.setAttribute("accountMessage", result
                        ? "Account locked successfully." : "Unable to lock account.");
                if (!result) {
                    System.out.println("Unable to lock account.");
                }
            }
            catch(Exception e) {
                System.out.println(e);
                session.setAttribute("accountMessage", "Unable to lock account. Please check the user ID and try again.");
            }

            response.sendRedirect(request.getContextPath() + "/user?action=getListUsers");
            return;
        }
        else if (action.equals("unlockAccount")) {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            User user = userService.getUserById(userId);

            if (user == null || !user.isActive()
                    || user.getRole() != UserRole.ADMIN) {
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }

            try {
                Long targetUserId = Long.valueOf(request.getParameter("targetUserId"));
                Boolean result = userService.unlockAccount(userId, targetUserId);
                session.setAttribute("accountMessage", result
                        ? "Account unlocked successfully." : "Unable to unlock account.");
                if (!result) {
                    System.out.println("Unable to unlock account.");
                }
            }
            catch(Exception e) {
                System.out.println(e);
                session.setAttribute("accountMessage", "Unable to unlock account. Please check the user ID and try again.");
            }

            response.sendRedirect(request.getContextPath() + "/user?action=getListUsers");
            return;
        }

        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String url = "/home.jsp";
        String action = request.getParameter("action");

        if (action == null) {
            action = "join";
        }
        if (action.equals("join")) {
            url = "/home.jsp";
        }
        else if (action.equals("profile")) {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                return;
            }
            request.setAttribute("message", session.getAttribute("message"));
            session.removeAttribute("message");
            try {
                Long userId = (Long) session.getAttribute("userId");
                User user = userService.getUserById(userId);
                if (user == null || !user.isActive()) {
                    session.invalidate();
                    response.sendRedirect(request.getContextPath() + "/login.jsp");
                    return;
                }
                request.setAttribute("profile", user);
                request.setAttribute("profileEditing", "true".equals(request.getParameter("edit")));
            }
            catch (Exception e) {
                System.out.println(e);
                request.setAttribute("message", "Unable to load your profile. Please try again.");
            }
            if (session.getAttribute("profileToken") == null) {
                session.setAttribute("profileToken", UUID.randomUUID().toString());
            }
            request.setAttribute("tab", "profile");
            request.setAttribute("profileLoaded", true);
            url = "/user.jsp";
        }
        else if (action.equals("getListUsers")) {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }

            Long userId = (Long) session.getAttribute("userId");
            User user = userService.getUserById(userId);

            if (user == null || !user.isActive()
                    || user.getRole() != UserRole.ADMIN) {
                response.sendRedirect(request.getContextPath() + "/home.jsp");
                return;
            }

            try {
                List<User> users = userService.getListUsers();
                int activeCount = 0;
                int adminCount = 0;
                for (User account : users) {
                    if (account.isActive()) activeCount++;
                    if (account.getRole() == UserRole.ADMIN) adminCount++;
                }
                request.setAttribute("users", users);
                request.setAttribute("totalUsers", users.size());
                request.setAttribute("activeUsers", activeCount);
                request.setAttribute("lockedUsers", users.size() - activeCount);
                request.setAttribute("adminUsers", adminCount);
            } catch (RuntimeException e) {
                log("Unable to load the admin user list", e);
                request.setAttribute("users", List.of());
                request.setAttribute("error", "Không thể tải danh sách người dùng. Vui lòng thử lại sau.");
            }
            request.setAttribute("accountMessage", session.getAttribute("accountMessage"));
            session.removeAttribute("accountMessage");
            url = "/admin/user-manage.jsp";
        }

        request.getRequestDispatcher(url).forward(request, response);
    }
}
