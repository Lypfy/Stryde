package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import stryde.enums.user.PasswordResult;
import stryde.enums.user.UpdateProfileResult;
import stryde.model.User;
import stryde.service.UserService;
import stryde.util.CookieUtil;
import stryde.util.MailUtil;

import java.io.IOException;
import java.util.Map;

@WebServlet("/user")
public class UserController extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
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
                String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
                CookieUtil.addCookie(response, "JSESSIONID", "", 0, cookiePath, true, request.isSecure());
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

                    boolean rememberMe = "true".equals(request.getParameter("rememberMe"));
                    String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
                    int rememberMaxAge = 60 * 60 * 24 * 7; // 7 ngày

                    if (rememberMe) {
                        session.setMaxInactiveInterval(rememberMaxAge);
                        CookieUtil.addCookie(response, "JSESSIONID", session.getId(),
                                rememberMaxAge, cookiePath, true, request.isSecure());
                        CookieUtil.addCookie(response, "rememberEmail", user.getEmail(),
                                rememberMaxAge, cookiePath, true, request.isSecure());
                    }
                    else {
                        // Hết hạn sau 30 phút không hoạt động và tự xóa cookie khi đóng trình duyệt.
                        session.setMaxInactiveInterval(60 * 30);
                        CookieUtil.addCookie(response, "JSESSIONID", session.getId(),
                                -1, cookiePath, true, request.isSecure());
                        CookieUtil.addCookie(response, "rememberEmail", "",
                                0, cookiePath, true, request.isSecure());
                    }

                    String redirectUrl = user.isAdmin()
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
                        session.setAttribute("resetPasswordHash", userService.hashPassword(password));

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
                    session.removeAttribute("resetPasswordHash");
                    url = "/forgot-password.jsp";
                }

                else if (otp == null || !otp.equals(session.getAttribute("otp"))) {
                    message = "Wrong OTP";
                    url = "/verify-otp.jsp";
                }
                else {
                    String email = (String) session.getAttribute("resetEmail");
                    String passwordHash = (String) session.getAttribute("resetPasswordHash");

                    if (email == null || passwordHash == null) {
                        message = "Please repeat the forgot password step.";
                        url = "/forgot-password.jsp";
                    }
                    else if (userService.updatePasswordHash(email, passwordHash)) {
                        // Đổi thành công thì xóa thông tin dùng để đặt lại mật khẩu
                        session.removeAttribute("otp");
                        session.removeAttribute("resetEmail");
                        session.removeAttribute("resetPasswordHash");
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
                    String passwordHash = (String) session.getAttribute("resetPasswordHash");
                    if (email == null || passwordHash == null) {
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
                    response.sendRedirect(request.getContextPath() + "/login.jsp");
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
                    response.sendRedirect(request.getContextPath() + "/login.jsp");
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

                request.setAttribute("tab", "password");
                request.setAttribute("message", message);
                url = "/user.jsp";
            }
            else if (action.equals("updateProfile")) {
                HttpSession session = request.getSession(false);

                if (session == null || session.getAttribute("userId") == null) {
                    response.sendRedirect(request.getContextPath() + "/login.jsp");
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
            getServletContext()
                    .getRequestDispatcher(url)
                    .forward(request, response);
        }
        catch (Exception e) {
            String action = request.getParameter("action");
            System.out.println(e);
            String url = switch (action == null ? "" : action) {
                case "register" -> "/register.jsp";
                case "login" -> "/login.jsp";
                case "forgotPassword" -> "/forgot-password.jsp";
                case "verifyOTP" -> "/verify-otp.jsp";
                case "changePassword" -> {
                    request.setAttribute("tab", "password");
                    yield "/user.jsp";
                }
                case "updateProfile" -> {
                    request.setAttribute("tab", "profile");
                    request.setAttribute("profileLoaded", true);
                    yield "/user.jsp";
                }
                default -> "/home.jsp";
            };
            request.setAttribute("message", "System error. Please try again later.");
            request.getRequestDispatcher(url).forward(request, response);
        }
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
            request.setAttribute("tab", "profile");
            request.setAttribute("profileLoaded", true);
            url = "/user.jsp";
        }

        request.getRequestDispatcher(url).forward(request, response);
    }
}
