package stryde.service;

import org.junit.Before;
import org.junit.Test;
import stryde.dao.ReviewDAO;
import stryde.enums.review.InsertReviewResult;
import stryde.model.Review;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReviewServiceTest {
    private ReviewService service;
    private TestDAO dao;

    @Before
    public void setUp() throws Exception {
        service = new ReviewService();
        dao = new TestDAO();
        Field field = ReviewService.class.getDeclaredField("reviewDAO");
        field.setAccessible(true);
        field.set(service, dao);
    }

    @Test
    public void rejectsAnonymousSubmissionWithoutDatabaseAccess() {
        assertEquals(InsertReviewResult.LOGIN_REQUIRED,
                service.insertReview(null, 19L, 5, "Good"));
        assertEquals(0, dao.reads);
        assertEquals(0, dao.inserts);
    }

    @Test
    public void rejectsInvalidProductIdsWithoutDatabaseAccess() {
        for (Long productId : new Long[]{null, 0L, -1L, Long.MIN_VALUE}) {
            assertEquals(InsertReviewResult.PRODUCT_INVALID,
                    service.insertReview(7L, productId, 5, "Good"));
        }
        assertEquals(0, dao.reads);
        assertEquals(0, dao.inserts);
    }

    @Test
    public void rejectsRatingsOutsideOneToFive() {
        for (int rating : new int[]{0, -1, 6}) {
            assertEquals(InsertReviewResult.RATING_INVALID,
                    service.insertReview(7L, 19L, rating, "Good"));
        }
        assertEquals(0, dao.reads);
        assertEquals(0, dao.inserts);
    }

    @Test
    public void preventsDuplicateReviewForSameUserAndProduct() {
        dao.existing = new Review();
        assertEquals(InsertReviewResult.ALREADY_REVIEWED,
                service.insertReview(7L, 19L, 4, "Good"));
        assertEquals(Long.valueOf(7), dao.userId);
        assertEquals(Long.valueOf(19), dao.productId);
        assertEquals(0, dao.inserts);
    }

    @Test
    public void savesCorrectIdsRatingAndTrimmedComment() {
        assertEquals(InsertReviewResult.SUCCESS,
                service.insertReview(7L, 19L, 4, "  Good product  "));
        assertEquals(Long.valueOf(7), dao.userId);
        assertEquals(Long.valueOf(19), dao.productId);
        assertEquals(4, dao.rating);
        assertEquals("Good product", dao.comment);
        assertEquals(1, dao.inserts);
    }

    @Test
    public void acceptsProductIdAboveIntegerRangeWithoutTruncation() {
        Long productId = 4294967299L;
        assertEquals(InsertReviewResult.SUCCESS,
                service.insertReview(7L, productId, 5, "Good"));
        assertEquals(productId, dao.productId);
        assertEquals(1, dao.inserts);
    }

    @Test
    public void acceptsOptionalCommentAndReportsPersistenceFailure() {
        dao.saved = false;
        assertEquals(InsertReviewResult.FAILED,
                service.insertReview(7L, 19L, 5, null));
        assertEquals("", dao.comment);
        assertEquals(1, dao.inserts);
    }

    private static class TestDAO extends ReviewDAO {
        private Review existing;
        private Long userId;
        private Long productId;
        private int rating;
        private String comment;
        private int reads;
        private int inserts;
        private boolean saved = true;

        @Override
        public Review getReviewByUserId(Long userId, Long productId) {
            reads++;
            this.userId = userId;
            this.productId = productId;
            return existing;
        }

        @Override
        public boolean insert(Long userId, Long productId, int rating, String comment) {
            inserts++;
            this.userId = userId;
            this.productId = productId;
            this.rating = rating;
            this.comment = comment;
            return saved;
        }
    }
}
