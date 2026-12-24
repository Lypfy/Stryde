package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.model.Review;
import stryde.model.User;
import stryde.service.ReviewService;
import stryde.service.UserService;

import java.io.IOException;
import java.util.List;

@WebServlet("/review")
public class ReviewController extends HttpServlet {
    private final ReviewService reviewServie = new ReviewService();
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        Long userId = null;
        if (session != null) {
            userId = (Long) session.getAttribute("userId");

            String message = (String) session.getAttribute("message");
            session.removeAttribute("message");
            request.setAttribute("message", message);
        }

        Long productId = Long.parseLong(request.getParameter("productId"));
        List<Review> reviews = reviewServie.getReviews(productId);

        Review myReview = null;
        if (userId != null) {
            myReview = reviewServie.getReviewByUserId(userId, productId);
        }

        request.setAttribute("reviews", reviews);
        request.setAttribute("myReview", myReview);
        request.getRequestDispatcher("/product-details.jsp")
                .forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

    }
}
