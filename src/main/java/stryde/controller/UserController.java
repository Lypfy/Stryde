package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import stryde.model.User;
import stryde.service.UserService;

import java.io.IOException;

@WebServlet("/user")
public class UserController extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String url = "/home.html";
        if (action == null) {
            action = "join";
        }

        if (action.equals("join")) {
            url = "/home.html";
        }
        else if (action.equals("register")) {
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String phone = request.getParameter("phone");

            User user = new User(fullName, email, password, phone);
            userService.insert(user);
            request.setAttribute("user", user);

        }
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }
}
