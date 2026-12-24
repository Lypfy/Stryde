package stryde.controller;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.junit.Before;
import org.junit.Test;
import stryde.enums.UserRole;
import stryde.model.User;
import stryde.service.UserService;

import java.lang.reflect.*;
import java.util.*;
import static org.junit.Assert.*;

public class UserListControllerTest {
    private final Map<String, Object> attributes = new HashMap<>();
    private final Map<String, Object> sessionAttributes = new HashMap<>();
    private final ListService service = new ListService();
    private AminUserController controller;
    private HttpSession session;
    private Long userId = 1L;
    private String action = "getListUsers";
    private String forwarded;
    private String redirect;
    private boolean post;
    private String targetUserId = "2";

    @Before
    public void setUp() throws Exception {
        session = proxy(HttpSession.class, (p, method, args) -> {
            if (method.getName().equals("getAttribute")) {
                return "userId".equals(args[0]) ? userId : sessionAttributes.get(args[0]);
            }
            if (method.getName().equals("removeAttribute")) sessionAttributes.remove(args[0]);
            if (method.getName().equals("setAttribute")) sessionAttributes.put((String) args[0], args[1]);
            return null;
        });
        controller = new AminUserController();
        Field field = AminUserController.class.getDeclaredField("userService");
        field.setAccessible(true);
        field.set(controller, service);
        ServletContext context = proxy(ServletContext.class, (p, method, args) -> null);
        controller.init(proxy(ServletConfig.class, (p, method, args) ->
                method.getName().equals("getServletContext") ? context : null));
    }

    private void submit() throws Exception {
        HttpServletRequest request = proxy(HttpServletRequest.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getParameter": return "targetUserId".equals(args[0]) ? targetUserId : action;
                case "getSession": return session;
                case "getContextPath": return "/stryde";
                case "setAttribute": attributes.put((String) args[0], args[1]); return null;
                case "getRequestDispatcher":
                    String path = (String) args[0];
                    return proxy(RequestDispatcher.class, (d, operation, values) -> {
                        if (operation.getName().equals("forward")) forwarded = path;
                        return null;
                    });
                default: return null;
            }
        });
        HttpServletResponse response = proxy(HttpServletResponse.class, (p, method, args) -> {
            if (method.getName().equals("sendRedirect")) redirect = (String) args[0];
            return null;
        });
        if (post) controller.doPost(request, response);
        else controller.doGet(request, response);
    }

    @Test public void accountMessageSurvivesRedirectAndIsShownOnlyOnce() throws Exception {
        sessionAttributes.put("message", "Unable to unlock account.");
        submit();
        assertEquals("Unable to unlock account.", attributes.get("message"));
        assertFalse(sessionAttributes.containsKey("message"));
        attributes.clear();
        submit();
        assertNull(attributes.get("message"));
        assertEquals("/admin/user-manage.jsp", forwarded);
    }

    @Test public void adminGetsRequestListAndRealStatistics() throws Exception {
        submit();
        assertSame(service.users, attributes.get("users"));
        assertEquals("/admin/user-manage.jsp", forwarded);
        assertEquals(2, attributes.get("totalUsers"));
        assertEquals(1, attributes.get("activeUsers"));
        assertEquals(1, attributes.get("lockedUsers"));
        assertEquals(1, attributes.get("adminUsers"));
    }
    @Test public void expiredSessionNeverLoadsList() throws Exception {
        session = null; submit(); assertRejected();
    }
    @Test public void anonymousSessionNeverLoadsList() throws Exception {
        userId = null; submit(); assertRejected();
    }
    @Test public void customerNeverLoadsList() throws Exception {
        service.admin.setRole(UserRole.USER); submit(); assertRejected();
    }
    @Test public void inactiveAdminNeverLoadsList() throws Exception {
        service.admin.setActive(false); submit(); assertRejected();
    }
    @Test public void missingUserNeverLoadsList() throws Exception {
        service.admin = null; submit(); assertRejected();
    }
    @Test public void emptyListShowsZeroStatistics() throws Exception {
        service.users = List.of(); submit();
        assertEquals(0, attributes.get("totalUsers"));
        assertEquals(0, attributes.get("activeUsers"));
        assertEquals(0, attributes.get("lockedUsers"));
        assertEquals(0, attributes.get("adminUsers"));
        assertNull(attributes.get("message"));
    }
    @Test public void databaseFailureShowsError() throws Exception {
        service.fail = true; submit();
        assertNotNull(attributes.get("message"));
        assertEquals("/admin/user-manage.jsp", forwarded);
    }
    @Test public void adminLookupFailureShowsErrorWithoutRedirect() throws Exception {
        service.failAdminLookup = true;
        submit();
        assertNotNull(attributes.get("message"));
        assertEquals("/admin/user-manage.jsp", forwarded);
        assertNull(redirect);
        assertEquals(0, service.calls);
    }
    @Test public void defaultGetLoadsUsers() throws Exception {
        action = null; submit();
        assertEquals("/admin/user-manage.jsp", forwarded);
        assertEquals(1, service.calls);
    }
    @Test public void lockAndUnlockUseAdminControllerAndFlashMessage() throws Exception {
        for (String operation : new String[]{"lockAccount", "unlockAccount"}) {
            action = operation;
            post = true;
            submit();
            assertEquals("/stryde/admin/user?action=getListUsers", redirect);
            assertEquals(Long.valueOf(1), service.writeAdminId);
            assertEquals(Long.valueOf(2), service.writeTargetId);
            assertEquals(operation, service.writeAction);
            assertNotNull(sessionAttributes.get("message"));
            action = "getListUsers";
            post = false;
            submit();
            assertNotNull(attributes.get("message"));
            assertFalse(sessionAttributes.containsKey("message"));
        }
    }
    @Test public void customerCannotPostAccountChanges() throws Exception {
        service.admin.setRole(UserRole.USER);
        post = true;
        action = "lockAccount";
        submit();
        assertRejected();
        assertEquals(0, service.writes);
    }
    @Test public void malformedTargetIdShowsMessageWithoutWrite() throws Exception {
        post = true;
        action = "unlockAccount";
        targetUserId = "invalid";
        submit();
        assertEquals(0, service.writes);
        assertNotNull(attributes.get("message"));
        assertEquals("/admin/user-manage.jsp", forwarded);
        assertNull(redirect);
    }
    @Test public void invalidPostActionDoesNotWrite() throws Exception {
        post = true;
        action = "invalid";
        submit();
        assertEquals(0, service.writes);
        assertEquals("Invalid user management action.", sessionAttributes.get("message"));
        assertEquals("/stryde/admin/user?action=getListUsers", redirect);
    }
    private void assertRejected() {
        assertEquals("/stryde/home.jsp", redirect);
        assertEquals(0, service.calls);
        assertNull(forwarded);
    }
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
    private static class ListService extends UserService {
        User admin = new User("Admin", "admin@example.test", "unused", "0912345678");
        List<User> users;
        int calls;
        boolean fail;
        boolean failAdminLookup;
        int writes;
        Long writeAdminId;
        Long writeTargetId;
        String writeAction;

        @Override public boolean lockAccount(Long adminId, Long targetId) {
            writes++;
            writeAdminId = adminId;
            writeTargetId = targetId;
            writeAction = "lockAccount";
            return true;
        }
        @Override public boolean unlockAccount(Long adminId, Long targetId) {
            writes++;
            writeAdminId = adminId;
            writeTargetId = targetId;
            writeAction = "unlockAccount";
            return true;
        }
        ListService() {
            admin.setRole(UserRole.ADMIN);
            User locked = new User("Customer", "customer@example.test", "unused", "0912345678");
            locked.setActive(false);
            users = List.of(admin, locked);
        }
        @Override public User getUserById(Long id) {
            if (failAdminLookup) throw new jakarta.persistence.PersistenceException("Database unavailable");
            return admin;
        }
        @Override public List<User> getListUsers() {
            calls++;
            if (fail) throw new IllegalStateException("Test database unavailable");
            return users;
        }
    }
}
