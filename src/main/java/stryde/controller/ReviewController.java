package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.model.Review;
import stryde.model.Product;
import stryde.service.ReviewService;

import java.io.IOException;
import java.util.List;

@WebServlet("/review")
public class ReviewController extends HttpServlet {
    private final ReviewService reviewService = new ReviewService();
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getAttribute("product") == null) {
            request.getRequestDispatcher("/product-detail").forward(request, response);
            return;
        }
        HttpSession session = request.getSession(false);

        Long userId = null;
        if (session != null) {
            userId = (Long) session.getAttribute("userId");

            String message = (String) session.getAttribute("message");
            session.removeAttribute("message");
            if (message != null) {
                request.setAttribute("message", message);
            }
        }

        try {
            Product product = (Product) request.getAttribute("product");
            Long productId = product.getProductId();
            List<Review> reviews = reviewService.getReviews(productId);
            double averageRating = reviewService.getAverageRating(productId);
            Review myReview = reviewService.getReviewByUserId(userId, productId);

            request.setAttribute("reviews", reviews);
            request.setAttribute("averageRating", averageRating);
            request.setAttribute("myReview", myReview);
        } catch (Exception e) {
            System.out.println(e);
            request.setAttribute("message", "Unable to load reviews. Please try again.");
        }
        request.getRequestDispatcher("/product-details.jsp")
                .forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            request.getSession().setAttribute("message", "Please log in to submit a review.");
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Long productId = null;
        String message;
        try {
            productId = Long.parseLong(request.getParameter("productId"));
            if (!reviewService.validProductId(productId)) {
                productId = null;
                message = "Invalid product ID.";
            } else if (!action.equals("insert")) {
                message = "Invalid review action.";
            } else {
                int rating = Integer.parseInt(request.getParameter("rating"));
                Long userId = (Long) session.getAttribute("userId");
                message = switch (reviewService.insertReview(
                        userId, productId, rating, request.getParameter("comment"))) {
                    case SUCCESS -> "Your review has been submitted successfully.";
                    case LOGIN_REQUIRED -> "Please log in to submit a review.";
                    case PRODUCT_INVALID -> "Invalid product ID.";
                    case RATING_INVALID -> "Please choose a rating from 1 to 5.";
                    case ALREADY_REVIEWED -> "You have already reviewed this product.";
                    case FAILED -> "Unable to submit your review. Please try again.";
                };
            }
        } catch (Exception e) {
            System.out.println(e);
            message = "Unable to submit your review. Please check your input and try again.";
        }

        if (productId == null) {
            request.setAttribute("message", message);
            request.getRequestDispatcher("/product-details.jsp").forward(request, response);
            return;
        }
        session.setAttribute("message", message);
        response.sendRedirect(request.getContextPath()
                + "/product-detail?productId=" + productId + "#reviews");
    }
}
