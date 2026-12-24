package stryde.service;

import stryde.dao.ReviewDAO;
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

    public boolean validProductId(Long productId) {
        return productId != null && productId > 0;
    }
}
