package stryde.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.*;
import org.junit.Before;
import org.junit.Test;
import stryde.dao.UserDAO;
import stryde.enums.UserRole;
import stryde.model.User;
import stryde.service.UserService;

import java.lang.reflect.*;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class LockAccountControllerTest {
    private final MemoryUsers dao = new MemoryUsers();
    private final UserService service = new UserService();
    private final AminUserController controller = new AminUserController();
    private String targetId = "2";
    private String action = "lockAccount";
    private Long actorId = 1L;
    private String redirect;
    private String forwarded;
    private int status;
    private boolean hasSession = true;
    private final Map<String, Object> sessionAttributes = new HashMap<>();
    private final Map<String, Object> requestAttributes = new HashMap<>();

    @Before public void setUp() throws Exception {
        inject(service, "userDAO", dao);
        inject(controller, "userService", service);
    }

    @Test public void locksSelectedUserAndReturnsToList() throws Exception {
        submit();
        assertFalse(dao.customer.isActive());
        assertTrue(dao.admin.isActive());
        assertEquals(UserRole.USER, dao.customer.getRole());
        assertEquals("Account locked successfully.", sessionAttributes.get("message"));
        assertEquals("/stryde/admin/user?action=getListUsers", redirect);
    }

    @Test public void malformedTargetDoesNotLockAnyone() throws Exception {
        for (String value : new String[]{null, "", "abc", "9223372036854775808"}) {
            targetId = value;
            submit();
            assertEquals(0, status);
            assertNull(redirect);
            assertEquals("/admin/user-manage.jsp", forwarded);
            assertEquals("Unable to update account. Please try again later.", requestAttributes.get("message"));
            assertEquals(Boolean.TRUE, requestAttributes.get("userListLoaded"));
            assertTrue(dao.admin.isActive());
            assertTrue(dao.customer.isActive());
            assertNull(sessionAttributes.get("message"));
        }
    }

    @Test public void nonPositiveTargetDoesNotLockAnyone() throws Exception {
        for (String value : new String[]{"0", "-1"}) {
            targetId = value;
            submit();
            assertEquals("/stryde/admin/user?action=getListUsers", redirect);
            assertEquals("Unable to lock account.", sessionAttributes.get("message"));
            assertNull(forwarded);
            assertTrue(dao.admin.isActive());
            assertTrue(dao.customer.isActive());
        }
    }

    @Test public void selfLockIsRejected() throws Exception {
        targetId = "1";
        submit();
        assertTrue(dao.admin.isActive());
        assertEquals(0, status);
    }

    @Test public void missingSessionIsRejected() throws Exception {
        hasSession = false;
        submit();
        assertEquals("/stryde/home.jsp", redirect);
        assertTrue(dao.customer.isActive());
    }

    @Test public void customerCannotLockAccounts() throws Exception {
        actorId = 2L;
        targetId = "1";
        submit();
        assertEquals("/stryde/home.jsp", redirect);
        assertTrue(dao.admin.isActive());
    }

    @Test public void inactiveAdminCannotLockAccounts() throws Exception {
        dao.admin.setActive(false);
        submit();
        assertEquals("/stryde/home.jsp", redirect);
        assertTrue(dao.customer.isActive());
    }

    @Test public void failedUpdateIsReported() throws Exception {
        dao.updateSucceeds = false;
        submit();
        assertTrue(dao.customer.isActive());
        assertEquals(0, status);
        assertEquals("/stryde/admin/user?action=getListUsers", redirect);
        assertEquals("Unable to lock account.", sessionAttributes.get("message"));
    }

    @Test public void unlocksSelectedAccount() throws Exception {
        action = "unlockAccount";
        dao.customer.setActive(false);
        submit();
        assertTrue(dao.customer.isActive());
        assertEquals(UserRole.USER, dao.customer.getRole());
        assertEquals("/stryde/admin/user?action=getListUsers", redirect);
        assertEquals("Account unlocked successfully.", sessionAttributes.get("message"));
    }

    @Test public void unlockRejectsUnauthorizedAndInvalidRequests() throws Exception {
        dao.customer.setActive(false);
        action = "unlockAccount";
        actorId = 2L;
        submit();
        assertFalse(dao.customer.isActive());
        assertEquals("/stryde/home.jsp", redirect);
        actorId = 1L;
        targetId = "invalid";
        submit();
        assertFalse(dao.customer.isActive());
        assertEquals(0, status);
        assertNull(redirect);
        assertEquals("/admin/user-manage.jsp", forwarded);
        assertEquals("Unable to update account. Please try again later.", requestAttributes.get("message"));
    }

    @Test public void unlockRejectsMissingOrAlreadyActiveAccounts() {
        assertFalse(service.unlockAccount(1L, null));
        assertFalse(service.unlockAccount(1L, 99L));
        assertFalse(service.unlockAccount(1L, 2L));
        dao.customer.setActive(false);
        dao.updateSucceeds = false;
        assertFalse(service.unlockAccount(1L, 2L));
        assertFalse(dao.customer.isActive());
    }

    @Test public void serviceRejectsInvalidOrMissingTarget() {
        assertFalse(service.lockAccount(1L, null));
        assertFalse(service.lockAccount(1L, -1L));
        assertFalse(service.lockAccount(1L, 99L));
        assertFalse(service.lockAccount(1L, 1L));
        assertFalse(service.lockAccount(2L, 1L));
        assertTrue(dao.admin.isActive());
        assertTrue(dao.customer.isActive());
    }

    @Test public void lockedUserCannotLogIn() {
        assertNotNull(service.login("customer@example.test", "password"));
        assertTrue(service.lockAccount(1L, 2L));
        assertNull(service.login("customer@example.test", "password"));
    }

    private void submit() throws Exception {
        redirect = null;
        forwarded = null;
        status = 0;
        requestAttributes.clear();
        HttpSession session = proxy(HttpSession.class, (p, m, a) -> {
            if (m.getName().equals("getAttribute")) {
                return "userId".equals(a[0]) ? actorId : sessionAttributes.get(a[0]);
            }
            if (m.getName().equals("setAttribute")) sessionAttributes.put((String) a[0], a[1]);
            return null;
        });
        HttpServletRequest request = proxy(HttpServletRequest.class, (p, m, a) -> {
            switch (m.getName()) {
                case "getParameter":
                    return switch ((String) a[0]) {
                        case "action" -> action;
                        case "targetUserId" -> targetId;
                        default -> null;
                    };
                case "getSession": return hasSession ? session : null;
                case "getContextPath": return "/stryde";
                case "setAttribute": requestAttributes.put((String) a[0], a[1]); return null;
                case "getAttribute": return requestAttributes.get(a[0]);
                case "getRequestDispatcher":
                    String path = (String) a[0];
                    return proxy(RequestDispatcher.class, (dispatcher, method, args) -> {
                        if (method.getName().equals("forward")) forwarded = path;
                        return null;
                    });
                default: return null;
            }
        });
        HttpServletResponse response = proxy(HttpServletResponse.class, (p, m, a) -> {
            if (m.getName().equals("sendRedirect")) redirect = (String) a[0];
            if (m.getName().equals("sendError")) status = (Integer) a[0];
            return null;
        });
        controller.doPost(request, response);
    }

    private static void inject(Object object, String name, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(object, value);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private static class MemoryUsers extends UserDAO {
        final User admin = account(1L, UserRole.ADMIN);
        final User customer = account(2L, UserRole.USER);
        boolean updateSucceeds = true;

        private static User account(Long id, UserRole role) {
            User user = new User("Test", "customer@example.test", "password", "0912345678");
            user.setUserId(id);
            user.setRole(role);
            user.setActive(true);
            return user;
        }
        @Override public User getUserById(Long id) {
            return Long.valueOf(1L).equals(id) ? admin : Long.valueOf(2L).equals(id) ? customer : null;
        }
        @Override public boolean lockAccount(Long id) {
            User user = getUserById(id);
            if (!updateSucceeds || user == null || !user.isActive()) return false;
            user.setActive(false);
            return true;
        }
        @Override public User login(String email, String password) { return customer; }
        @Override public boolean unlockAccount(Long id) {
            User user = getUserById(id);
            if (!updateSucceeds || user == null || user.isActive()) return false;
            user.setActive(true);
            return true;
        }
    }
}
