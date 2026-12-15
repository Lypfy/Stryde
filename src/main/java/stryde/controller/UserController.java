//package stryde.controller;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import stryde.dto.request.UserRegisterRequest;
//import stryde.model.User;
//import stryde.service.UserService;
//
//import java.io.IOException;
//
//@WebServlet("/user")
//public class UserController extends HttpServlet {
//    private UserService userService;
//
//    @Override
//    public void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        String action = request.getParameter("action");
//        String url = "/home.jsp";
//        if (action == null) {
//            action = "join";
//        }
//
//        if (action.equals("join")) {
//            url = "/home.jsp";
//        }
//        else if (action.equals("register")) {
//            String userName = request.getParameter("userName");
//            String email = request.getParameter("email");
//            String password = request.getParameter("password");
//
//            UserRegisterRequest userRegisterRequest = new UserRegisterRequest(userName, email, password);
//
//        }
//    }
//}
