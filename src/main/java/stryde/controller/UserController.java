package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import stryde.enums.user.LoginResult;

import stryde.model.User;
import stryde.service.UserService;

import java.io.IOException;
import java.util.Map;

@WebServlet("/user")
public class UserController extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String url = "/home.jsp";
        if (action == null) {
            action = "join";
        }

        if (action.equals("join")) {
            url = "/home.jsp";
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
                session.setAttribute("userId", String.valueOf(user.getUserId()));
                // Hết hạn sau 1 tuần không có request được tính là truy cập session.
                session.setMaxInactiveInterval(60 * 60 * 24 * 7);
                response.sendRedirect(request.getContextPath()+ "/home.jsp");

            }
            else {
                request.setAttribute("message", "Login Failed");
                url = "/login.jsp";
            }
        }
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }
}
