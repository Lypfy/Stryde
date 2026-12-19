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
    private UserController controller;
    private HttpSession session;
    private Long userId = 1L;
    private String action = "getListUsers";
    private String forwarded;
    private String redirect;

    @Before
    public void setUp() throws Exception {
        session = proxy(HttpSession.class, (p, method, args) -> {
            if (method.getName().equals("getAttribute")) {
                return "userId".equals(args[0]) ? userId : sessionAttributes.get(args[0]);
            }
            if (method.getName().equals("removeAttribute")) sessionAttributes.remove(args[0]);
            return null;
        });
        controller = new UserController();
        Field field = UserController.class.getDeclaredField("userService");
        field.setAccessible(true);
        field.set(controller, service);
        ServletContext context = proxy(ServletContext.class, (p, method, args) -> null);
        controller.init(proxy(ServletConfig.class, (p, method, args) ->
                method.getName().equals("getServletContext") ? context : null));
    }

    private void submit() throws Exception {
        HttpServletRequest request = proxy(HttpServletRequest.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getParameter": return action;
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
        controller.doGet(request, response);
    }

    @Test public void accountMessageSurvivesRedirectAndIsShownOnlyOnce() throws Exception {
        sessionAttributes.put("accountMessage", "Unable to unlock account.");
        submit();
        assertEquals("Unable to unlock account.", attributes.get("accountMessage"));
        assertFalse(sessionAttributes.containsKey("accountMessage"));
        attributes.clear();
        submit();
        assertNull(attributes.get("accountMessage"));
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
        assertFalse(attributes.containsKey("error"));
    }
    @Test public void databaseFailureShowsError() throws Exception {
        service.fail = true; submit();
        assertNotNull(attributes.get("error"));
        assertEquals("/admin/user-manage.jsp", forwarded);
    }
    @Test public void defaultGetStillOpensHome() throws Exception {
        action = null; submit();
        assertEquals("/home.jsp", forwarded);
        assertEquals(0, service.calls);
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
        ListService() {
            admin.setRole(UserRole.ADMIN);
            User locked = new User("Customer", "customer@example.test", "unused", "0912345678");
            locked.setActive(false);
            users = List.of(admin, locked);
        }
        @Override public User getUserById(Long id) { return admin; }
        @Override public List<User> getListUsers() {
            calls++;
            if (fail) throw new IllegalStateException("Test database unavailable");
            return users;
        }
    }
}
