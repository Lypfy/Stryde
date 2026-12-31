package stryde.service;

import stryde.dao.ReviewDAO;
import stryde.enums.review.DeleteReviewResult;
import stryde.enums.review.InsertReviewResult;
import stryde.enums.review.UpdateReviewResult;
import stryde.model.Review;

import java.util.Collections;
import java.util.List;

public class ReviewService {
    public static final int MAX_COMMENT_LENGTH = 1000;
    private final ReviewDAO reviewDAO = new ReviewDAO();

    public DeleteReviewResult deleteReview(Long userId, Long productId, Long reviewId) {
        if (userId == null || userId <= 0) {
            return DeleteReviewResult.LOGIN_REQUIRED;
        }
        if (!validProductId(productId)) {
            return DeleteReviewResult.PRODUCT_INVALID;
        }
        if (reviewId == null || reviewId <= 0) {
            return DeleteReviewResult.REVIEW_INVALID;
        }

        Review review = reviewDAO.getReviewByUserId(userId, productId);
        if (review == null || !reviewId.equals(review.getReviewId())) {
            return DeleteReviewResult.NOT_FOUND;
        }

        boolean deleted = reviewDAO.delete(userId, productId, reviewId);
        if (deleted) {
            return DeleteReviewResult.SUCCESS;
        }
        return DeleteReviewResult.FAILED;
    }

    public UpdateReviewResult updateReview(Long userId, Long productId, Long reviewId, int rating, String comment) {
        if (userId == null || userId <= 0) {
            return UpdateReviewResult.LOGIN_REQUIRED;
        }
        if (!validProductId(productId)) {
            return UpdateReviewResult.PRODUCT_INVALID;
        }
        if (reviewId == null || reviewId <= 0) {
            return UpdateReviewResult.REVIEW_INVALID;
        }
        if (rating < 1 || rating > 5) {
            return UpdateReviewResult.RATING_INVALID;
        }
        comment = comment == null ? "" : comment.trim();
        if (comment.length() > MAX_COMMENT_LENGTH) {
            return UpdateReviewResult.COMMENT_TOO_LONG;
        }
        Review review = reviewDAO.getReviewByUserId(userId, productId);
        if (review == null || !reviewId.equals(review.getReviewId())) {
            return UpdateReviewResult.NOT_FOUND;
        }
        return reviewDAO.update(userId, productId, reviewId, rating, comment)
                ? UpdateReviewResult.SUCCESS : UpdateReviewResult.FAILED;
    }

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
        comment = comment == null ? "" : comment.trim();
        if (comment.length() > MAX_COMMENT_LENGTH) {
            return InsertReviewResult.COMMENT_TOO_LONG;
        }
        if (reviewDAO.getReviewByUserId(userId, productId) != null) {
            return InsertReviewResult.ALREADY_REVIEWED;
        }
        if (!reviewDAO.hasPurchasedProduct(userId, productId)) {
            return InsertReviewResult.NOT_PURCHASED;
        }
        return reviewDAO.insert(userId, productId, rating, comment)
                ? InsertReviewResult.SUCCESS : InsertReviewResult.FAILED;
    }
}
