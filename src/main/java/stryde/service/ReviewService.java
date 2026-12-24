package stryde.service;

import stryde.dao.ReviewDAO;
import stryde.enums.review.InsertReviewResult;
import stryde.model.Review;

import java.util.Collections;
import java.util.List;

public class ReviewService {
    private final ReviewDAO reviewDAO = new ReviewDAO();

    public List<Review> getReviews(Long productId) {
        if (!validProductId(productId)) {
            return Collections.emptyList();
        }
        return reviewDAO.getReviews(productId);
    }

    public Review getReviewByUserId(Long userId, Long productId) {
        if (userId == null || userId <= 0 || !validProductId(productId)) {
            return null;
        }
        return reviewDAO.getReviewByUserId(userId, productId);
    }

    public double getAverageRating(Long productId) {
        if (!validProductId(productId)) {
            return 0.0;
        }
        return reviewDAO.getAverageRating(productId);
    }

    public boolean validProductId(Long productId) {
        return productId != null && productId > 0;
    }

    public InsertReviewResult insertReview(Long userId, Long productId, int rating, String comment) {
        if (userId == null || userId <= 0) {
            return InsertReviewResult.LOGIN_REQUIRED;
        }
        if (!validProductId(productId)) {
            return InsertReviewResult.PRODUCT_INVALID;
        }
        if (rating < 1 || rating > 5) {
            return InsertReviewResult.RATING_INVALID;
        }
        if (reviewDAO.getReviewByUserId(userId, productId) != null) {
            return InsertReviewResult.ALREADY_REVIEWED;
        }
        comment = comment == null ? "" : comment.trim();
        return reviewDAO.insert(userId, productId, rating, comment)
                ? InsertReviewResult.SUCCESS : InsertReviewResult.FAILED;
    }
}
