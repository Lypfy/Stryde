package stryde.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.Before;
import org.junit.Test;
import stryde.enums.review.InsertReviewResult;
import stryde.model.Product;
import stryde.model.Review;
import stryde.service.ReviewService;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReviewControllerTest {
    private final Map<String, Object> sessionValues = new HashMap<>();
    private final Map<String, Object> attributes = new HashMap<>();
    private final Map<String, String> parameters = new HashMap<>();
    private final TestService service = new TestService();
    private ReviewController controller;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private boolean noSession;
    private String redirect;
    private String forwarded;
    private String encoding;

    @Before
    public void setUp() throws Exception {
        sessionValues.put("userId", 7L);
        parameters.put("action", "insert");
        parameters.put("productId", "19");
        parameters.put("rating", "4");
        parameters.put("comment", "Sản phẩm tốt");
        parameters.put("userId", "999");
        HttpSession session = proxy(HttpSession.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getAttribute": return sessionValues.get(args[0]);
                case "setAttribute": sessionValues.put((String) args[0], args[1]); return null;
                case "removeAttribute": sessionValues.remove(args[0]); return null;
                default: return null;
            }
        });
        request = proxy(HttpServletRequest.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getSession":
                    return noSession && args != null && Boolean.FALSE.equals(args[0]) ? null : session;
                case "getParameter": return parameters.get(args[0]);
                case "getContextPath": return "/stryde";
                case "getAttribute": return attributes.get(args[0]);
                case "setAttribute": attributes.put((String) args[0], args[1]); return null;
                case "setCharacterEncoding": encoding = (String) args[0]; return null;
                case "getRequestDispatcher":
                    String path = (String) args[0];
                    return proxy(RequestDispatcher.class, (d, operation, values) -> {
                        if (operation.getName().equals("forward")) forwarded = path;
                        return null;
                    });
                default: return null;
            }
        });
        response = proxy(HttpServletResponse.class, (p, method, args) -> {
            if (method.getName().equals("sendRedirect")) redirect = (String) args[0];
            if (method.getName().equals("sendError")) fail("Use message instead of sendError");
            return null;
        });
        controller = new ReviewController();
        Field field = ReviewController.class.getDeclaredField("reviewService");
        field.setAccessible(true);
        field.set(controller, service);
    }

    @Test
    public void insertsAsSessionUserAndRedirectsToReviewedProduct() throws Exception {
        controller.doPost(request, response);
        assertEquals(Long.valueOf(7), service.userId);
        assertEquals(Long.valueOf(19), service.productId);
        assertEquals("Sản phẩm tốt", service.comment);
        assertEquals(4, service.rating);
        assertEquals("UTF-8", encoding);
        assertEquals("/stryde/product-detail?productId=19#reviews", redirect);
        assertEquals("Your review has been submitted successfully.", sessionValues.get("message"));
        assertNull(forwarded);
    }

    @Test
    public void acceptsProductIdAboveIntegerRangeInPost() throws Exception {
        parameters.put("productId", "4294967299");
        controller.doPost(request, response);
        assertEquals(Long.valueOf(4294967299L), service.productId);
        assertEquals(1, service.inserts);
        assertEquals("/stryde/product-detail?productId=4294967299#reviews", redirect);
    }

    @Test
    public void requiresLoginWhenSessionIsMissing() throws Exception {
        noSession = true;
        controller.doPost(request, response);
        assertEquals(0, service.inserts);
        assertEquals("/stryde/login.jsp", redirect);
        assertEquals("Please log in to submit a review.", sessionValues.get("message"));
    }

    @Test
    public void rejectsMalformedProductIdWithoutWriting() throws Exception {
        parameters.put("productId", "invalid");
        controller.doPost(request, response);
        assertEquals(0, service.inserts);
        assertNotNull(attributes.get("message"));
        assertEquals("/product-details.jsp", forwarded);
        assertNull(redirect);
    }

    @Test
    public void rejectsMalformedRatingWithoutWriting() throws Exception {
        parameters.put("rating", "invalid");
        controller.doPost(request, response);
        assertEquals(0, service.inserts);
        assertNotNull(sessionValues.get("message"));
        assertEquals("/stryde/product-detail?productId=19#reviews", redirect);
    }

    @Test
    public void rejectsUnsupportedActionWithoutWriting() throws Exception {
        parameters.put("action", "delete");
        controller.doPost(request, response);
        assertEquals(0, service.inserts);
        assertEquals("Invalid review action.", sessionValues.get("message"));
    }

    @Test
    public void reportsDuplicateAndDatabaseFailureWithoutSuccessMessage() throws Exception {
        service.result = InsertReviewResult.ALREADY_REVIEWED;
        controller.doPost(request, response);
        assertEquals("You have already reviewed this product.", sessionValues.get("message"));
        service.failInsert = true;
        controller.doPost(request, response);
        assertEquals("Unable to submit your review. Please check your input and try again.",
                sessionValues.get("message"));
    }

    @Test
    public void getLoadsReviewsForLoadedProductAndConsumesFlashMessage() throws Exception {
        Product product = new Product();
        product.setProductId(19L);
        attributes.put("product", product);
        parameters.put("productId", "999");
        sessionValues.put("message", "Your review has been submitted successfully.");
        controller.doGet(request, response);
        assertEquals(Long.valueOf(19), service.productId);
        assertEquals(Long.valueOf(7), service.userId);
        assertSame(service.reviews, attributes.get("reviews"));
        assertSame(service.myReview, attributes.get("myReview"));
        assertEquals(4.0, (Double) attributes.get("averageRating"), 0.0);
        assertNotNull(attributes.get("message"));
        assertNull(sessionValues.get("message"));
        assertEquals("/product-details.jsp", forwarded);
    }

    @Test
    public void directReviewGetLoadsProductFirst() throws Exception {
        controller.doGet(request, response);
        assertEquals("/product-detail", forwarded);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private static class TestService extends ReviewService {
        private Long userId;
        private Long productId;
        private int rating;
        private String comment;
        private int inserts;
        private boolean failInsert;
        private InsertReviewResult result = InsertReviewResult.SUCCESS;
        private final Review myReview = new Review();
        private final List<Review> reviews = List.of(myReview);

        @Override
        public InsertReviewResult insertReview(Long userId, Long productId, int rating, String comment) {
            inserts++;
            if (failInsert) throw new IllegalStateException("Database unavailable");
            this.userId = userId;
            this.productId = productId;
            this.rating = rating;
            this.comment = comment;
            return result;
        }

        @Override
        public List<Review> getReviews(Long productId) {
            this.productId = productId;
            return reviews;
        }

        @Override
        public double getAverageRating(Long productId) {
            this.productId = productId;
            return 4.0;
        }

        @Override
        public Review getReviewByUserId(Long userId, Long productId) {
            this.userId = userId;
            this.productId = productId;
            return myReview;
        }
    }
}
