package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import stryde.enums.user.LoginResult;
import stryde.enums.user.RegisterResult;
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
            LoginResult result = userService.login(email, password);
            String message = null;
            switch (result) {
                case SUCCESS -> {
                    url = "/home.jsp";
                    message = "Login successfully";
                }
                case EMAIL_NOT_EXIST -> {
                    url = "/login.jsp";
                    message = "Email not found";
                }
                case FAILED -> {
                    url = "/login.jsp";
                    message = "Login failed";
                }
            }
            request.setAttribute("message", message);
        }
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }
}
