package stryde.controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.persistence.PersistenceException;
import org.junit.Before;
import org.junit.Test;
import stryde.enums.user.UpdateProfileResult;
import stryde.service.UserService;
import stryde.model.User;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class UpdateProfileControllerTest {
    private final Map<String, Object> sessionValues = new HashMap<>();
    private final Map<String, Object> attributes = new HashMap<>();
    private final Map<String, String> parameters = new HashMap<>();
    private final ProfileService service = new ProfileService();
    private UserController controller;
    private HttpSession session;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private String redirect;
    private String forwarded;
    private boolean invalidated;

    @Before
    public void setUp() throws Exception {
        sessionValues.put("userId", 7L);
        sessionValues.put("fullName", "Old Name");
        sessionValues.put("phone", "0123456789");
        parameters.put("action", "updateProfile");
        parameters.put("fullName", "  Nguyễn Văn An  ");
        parameters.put("phone", " 0912345678 ");
        parameters.put("userId", "999");
        session = proxy(HttpSession.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getAttribute": return sessionValues.get(args[0]);
                case "removeAttribute": sessionValues.remove(args[0]); return null;
                case "setAttribute": sessionValues.put((String) args[0], args[1]); return null;
                case "invalidate": invalidated = true; sessionValues.clear(); return null;
                default: return null;
            }
        });
        request = proxy(HttpServletRequest.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getParameter": return parameters.get(args[0]);
                case "getSession": return session;
                case "getContextPath": return "/stryde";
                case "setAttribute": attributes.put((String) args[0], args[1]); return null;
                case "getAttribute": return attributes.get(args[0]);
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
            return null;
        });
        ServletContext context = proxy(ServletContext.class, (p, method, args) -> {
            if (!method.getName().equals("getRequestDispatcher")) return null;
            String path = (String) args[0];
            return proxy(RequestDispatcher.class, (d, operation, values) -> {
                if (operation.getName().equals("forward")) forwarded = path;
                return null;
            });
        });
        controller = new UserController();
        Field serviceField = UserController.class.getDeclaredField("userService");
        serviceField.setAccessible(true);
        serviceField.set(controller, service);
        controller.init(proxy(ServletConfig.class, (p, method, args) ->
                method.getName().equals("getServletContext") ? context : null));
    }

    @Test
    public void successUsesSessionIdAndUpdatesSessionWithTrimmedValues() throws Exception {
        controller.doPost(request, response);
        assertEquals(Long.valueOf(7), service.userId);
        assertEquals("Nguyễn Văn An", service.name);
        assertEquals("0912345678", service.phone);
        assertEquals(service.name, sessionValues.get("fullName"));
        assertEquals(service.phone, sessionValues.get("phone"));
        assertEquals("/stryde/user?action=profile", redirect);
        assertEquals("Profile updated successfully.", sessionValues.get("message"));
        assertNull(forwarded);
    }

    @Test
    public void queryFailuresShowSystemErrorOnRelevantForms() throws Exception {
        service.failQuery = true;
        parameters.put("email", "user@example.com");
        parameters.put("password", "12345678");
        for (String action : new String[]{"register", "login", "forgotPassword"}) {
            parameters.put("action", action);
            controller.doPost(request, response);
            String expectedPage = "forgotPassword".equals(action) ? "/forgot-password.jsp" : "/" + action + ".jsp";
            assertEquals(expectedPage, forwarded);
            assertEquals("System error. Please try again later.", attributes.get("message"));
            assertUnchangedSession();
            assertNull(redirect);
        }
    }

    @Test
    public void expiredSessionRedirectsWithoutCallingService() throws Exception {
        session = null;
        controller.doPost(request, response);
        assertLoginRedirect();
        assertEquals(0, service.calls);
    }

    @Test
    public void anonymousSessionRedirectsWithoutCallingService() throws Exception {
        sessionValues.remove("userId");
        controller.doPost(request, response);
        assertLoginRedirect();
        assertEquals(0, service.calls);
    }

    @Test
    public void failedUpdatePreservesSessionAndSubmittedValues() throws Exception {
        service.result = UpdateProfileResult.FAILED;
        controller.doPost(request, response);
        assertUnchangedSession();
        assertEquals("Nguyễn Văn An", attributes.get("profileFullName"));
        assertEquals("0912345678", attributes.get("profilePhone"));
        assertEquals(Boolean.TRUE, attributes.get("profileSubmitted"));
        assertNotNull(attributes.get("message"));
        assertEquals(Boolean.TRUE, attributes.get("profileEditing"));
        assertEquals("/user.jsp", forwarded);
    }

    @Test
    public void validationErrorsDoNotOverwriteSession() throws Exception {
        for (UpdateProfileResult result : new UpdateProfileResult[]{
                UpdateProfileResult.FULLNAME_INVALID, UpdateProfileResult.PHONE_INVALID}) {
            service.result = result;
            controller.doPost(request, response);
            assertUnchangedSession();
            assertNotNull(attributes.get("message"));
        }
    }

    @Test
    public void deletedUserInvalidatesSessionAndRedirects() throws Exception {
        service.result = UpdateProfileResult.USER_NOT_FOUND;
        controller.doPost(request, response);
        assertTrue(invalidated);
        assertLoginRedirect();
    }

    @Test
    public void profileGetLoadsLoggedInUserAndDefaultsToReadOnly() throws Exception {
        parameters.put("action", "profile");
        controller.doGet(request, response);
        assertEquals(Long.valueOf(7), service.profileUserId);
        assertSame(service.profile, attributes.get("profile"));
        assertEquals(Boolean.FALSE, attributes.get("profileEditing"));
        assertEquals(Boolean.TRUE, attributes.get("profileLoaded"));
        assertEquals("profile", attributes.get("tab"));
        assertEquals("/user.jsp", forwarded);
    }

    @Test
    public void editGetLoadsCurrentValuesAndConsumesMessage() throws Exception {
        parameters.put("action", "profile");
        parameters.put("edit", "true");
        sessionValues.put("message", "Profile updated successfully.");
        controller.doGet(request, response);
        assertEquals(Boolean.TRUE, attributes.get("profileEditing"));
        assertEquals("Profile updated successfully.", attributes.get("message"));
        assertNull(sessionValues.get("message"));
    }

    @Test
    public void profileGetRequiresLogin() throws Exception {
        parameters.put("action", "profile");
        session = null;
        controller.doGet(request, response);
        assertLoginRedirect();
        assertNull(service.profileUserId);
    }

    @Test
    public void inactiveProfileRequiresLogin() throws Exception {
        parameters.put("action", "profile");
        service.profile.setActive(false);
        controller.doGet(request, response);
        assertTrue(invalidated);
        assertLoginRedirect();
    }

    @Test
    public void serviceExceptionKeepsEditFormAndEnglishMessage() throws Exception {
        service.failUpdate = true;
        controller.doPost(request, response);
        assertEquals("Unable to update profile. Please try again.", attributes.get("message"));
        assertEquals(Boolean.TRUE, attributes.get("profileEditing"));
        assertEquals("/user.jsp", forwarded);
        assertUnchangedSession();
    }

    @Test
    public void logoutClearsEntireSessionAndRedirects() throws Exception {
        parameters.put("action", "logout");
        sessionValues.put("otp", "123456");
        sessionValues.put("resetEmail", "user@example.com");
        controller.doPost(request, response);
        assertTrue(invalidated);
        assertTrue(sessionValues.isEmpty());
        assertLoginRedirect();
        assertEquals(0, service.calls);
    }

    @Test
    public void logoutWithoutSessionStillRedirects() throws Exception {
        parameters.put("action", "logout");
        session = null;
        controller.doPost(request, response);
        assertLoginRedirect();
        assertEquals(0, service.calls);
    }

    @Test
    public void expiredOtpShowsMessageAndClearsResetData() throws Exception {
        parameters.put("action", "verifyOTP");
        parameters.put("otpValue", "123456");
        sessionValues.put("otp", "123456");
        sessionValues.put("otpExpiresAt", System.currentTimeMillis() - 1000);
        sessionValues.put("resetEmail", "user@example.com");
        sessionValues.put("resetPassword", "LocalReset-2026!");
        controller.doPost(request, response);
        assertEquals("/forgot-password.jsp", forwarded);
        assertEquals("OTP expired. Please request a new OTP.", attributes.get("message"));
        for (String key : new String[]{"otp", "otpExpiresAt", "resetEmail", "resetPassword"}) {
            assertFalse(sessionValues.containsKey(key));
        }
        assertEquals(Long.valueOf(7), sessionValues.get("userId"));
    }

    @Test
    public void missingOtpExpiryShowsMessage() throws Exception {
        parameters.put("action", "verifyOTP");
        controller.doPost(request, response);
        assertEquals("OTP expired. Please request a new OTP.", attributes.get("message"));
    }

    @Test
    public void resendWithoutResetContextShowsInstruction() throws Exception {
        parameters.put("action", "resendOTP");
        controller.doPost(request, response);
        assertEquals("/forgot-password.jsp", forwarded);
        assertEquals("Please repeat the forgot password step.", attributes.get("message"));
    }

    @Test
    public void resendWithoutSessionShowsExpiry() throws Exception {
        parameters.put("action", "resendOTP");
        session = null;
        controller.doPost(request, response);
        assertEquals("/forgot-password.jsp", forwarded);
        assertEquals("Session expired. Please request a new OTP.", attributes.get("message"));
    }

    private void assertUnchangedSession() {
        assertEquals("Old Name", sessionValues.get("fullName"));
        assertEquals("0123456789", sessionValues.get("phone"));
    }

    private void assertLoginRedirect() {
        assertEquals("/stryde/login.jsp", redirect);
        assertNull(forwarded);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private static class ProfileService extends UserService {
        boolean failQuery;

        @Override
        public java.util.Map<String, String> validate(User user) {
            if (failQuery) throw new PersistenceException("Database unavailable");
            return super.validate(user);
        }

        @Override
        public User login(String email, String password) {
            if (failQuery) throw new PersistenceException("Database unavailable");
            return super.login(email, password);
        }

        @Override
        public boolean existEmail(String email) {
            if (failQuery) throw new PersistenceException("Database unavailable");
            return super.existEmail(email);
        }
        User profile = new User("Old Name", "user@example.com", "unused", "0123456789");
        Long profileUserId;
        boolean failUpdate;
        UpdateProfileResult result = UpdateProfileResult.SUCCESS;
        int calls;
        Long userId;
        String name;
        String phone;

        @Override
        public UpdateProfileResult updateProfile(Long userId, String fullName, String phone) {
            if (failUpdate) throw new IllegalStateException("Database unavailable");
            calls++;
            this.userId = userId;
            this.name = fullName;
            this.phone = phone;
            return result;
        }

        @Override
        public User getUserById(Long userId) {
            profileUserId = userId;
            return profile;
        }
    }
}
