package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.enums.review.DeleteReviewResult;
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
            String message;
            if ("delete".equals(action)) {
                message = "Please log in to delete a review.";
            } else if ("update".equals(action)) {
                message = "Please log in to update a review.";
            } else {
                message = "Please log in to submit a review.";
            }
            request.getSession().setAttribute("message", message);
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
            } else if ("update".equals(action)) {
                message = updateReview(request, session, productId);
            } else if ("delete".equals(action)) {
                message = deleteReview(request, session, productId);
            } else if (!"insert".equals(action)) {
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
                    case COMMENT_TOO_LONG -> "Comment must not exceed " + ReviewService.MAX_COMMENT_LENGTH + " characters.";
                    case NOT_PURCHASED -> "You can only review products you have purchased and received.";
                    case ALREADY_REVIEWED -> "You have already reviewed this product.";
                    case FAILED -> "Unable to submit your review. Please try again.";
                };
            }
        } catch (Exception e) {
            System.out.println(e);
            if ("delete".equals(action)) {
                message = "Unable to delete your review. Please check your input and try again.";
            } else if ("update".equals(action)) {
                message = "Unable to update your review. Please check your input and try again.";
            } else {
                message = "Unable to submit your review. Please check your input and try again.";
            }
        }

        if (productId == null) {
            session.setAttribute("message", message);
            response.sendRedirect(request.getContextPath() + "/product");
            return;
        }
        session.setAttribute("message", message);
        response.sendRedirect(request.getContextPath()
                + "/product-detail?productId=" + productId + "#reviews");
    }

    private String deleteReview(HttpServletRequest request, HttpSession session, Long productId) {
        Long reviewId;
        try {
            reviewId = Long.parseLong(request.getParameter("reviewId"));
        } catch (Exception e) {
            return "Invalid review ID.";
        }

        Long userId = (Long) session.getAttribute("userId");
        DeleteReviewResult result = reviewService.deleteReview(userId, productId, reviewId);

        String message;
        switch (result) {
            case SUCCESS:
                message = "Your review has been deleted successfully.";
                break;
            case LOGIN_REQUIRED:
                message = "Please log in to delete a review.";
                break;
            case PRODUCT_INVALID:
                message = "Invalid product ID.";
                break;
            case REVIEW_INVALID:
                message = "Invalid review ID.";
                break;
            case NOT_FOUND:
                message = "Review not found or you do not have permission to delete it.";
                break;
            case FAILED:
            default:
                message = "Unable to delete your review. Please try again.";
                break;
        }
        return message;
    }

    private String updateReview(HttpServletRequest request, HttpSession session, Long productId) {
        Long reviewId;
        try {
            reviewId = Long.parseLong(request.getParameter("reviewId"));
        } catch (Exception e) {
            return "Invalid review ID.";
        }
        int rating;
        try {
            rating = Integer.parseInt(request.getParameter("rating"));
        } catch (Exception e) {
            return "Please choose a rating from 1 to 5.";
        }
        Long userId = (Long) session.getAttribute("userId");
        String comment = request.getParameter("comment");
        return switch (reviewService.updateReview(userId, productId, reviewId, rating, comment)) {
            case SUCCESS -> "Your review has been updated successfully.";
            case LOGIN_REQUIRED -> "Please log in to update a review.";
            case PRODUCT_INVALID -> "Invalid product ID.";
            case REVIEW_INVALID -> "Invalid review ID.";
            case RATING_INVALID -> "Please choose a rating from 1 to 5.";
            case COMMENT_TOO_LONG -> "Comment must not exceed " + ReviewService.MAX_COMMENT_LENGTH + " characters.";
            case NOT_FOUND -> "Review not found or you do not have permission to edit it.";
            case FAILED -> "Unable to update your review. Please try again.";
        };
    }
}
