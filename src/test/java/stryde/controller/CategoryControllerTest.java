package stryde.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.*;
import org.junit.Before;
import org.junit.Test;
import stryde.enums.CategoryResult;
import stryde.enums.UserRole;
import stryde.model.Category;
import stryde.model.User;
import stryde.service.CategoryService;
import stryde.service.UserService;

import java.lang.reflect.*;
import java.util.*;

import static org.junit.Assert.*;

public class CategoryControllerTest {
    private final Map<String, Object> attributes = new HashMap<>();
    private final Map<String, Object> sessionValues = new HashMap<>();
    private final Map<String, String> parameters = new HashMap<>();
    private final TestService service = new TestService();
    private final User admin = new User();
    private CategoryController controller;
    private HttpSession session;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private String forwarded, redirect;
    private int status;

    @Before public void setUp() throws Exception {
        admin.setUserId(7L);
        admin.setRole(UserRole.ADMIN);
        sessionValues.put("userId", 7L);
        sessionValues.put("categoryToken", "test-token");
        parameters.put("token", "test-token");
        parameters.put("categoryId", "1");
        parameters.put("name", "Shoes");
        parameters.put("description", "Daily shoes");
        session = newSession();
        request = proxy(HttpServletRequest.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getParameter": return parameters.get(args[0]);
                case "getSession":
                    if (session == null && (args == null || args.length == 0 || Boolean.TRUE.equals(args[0]))) {
                        sessionValues.clear();
                        session = newSession();
                    }
                    return session;
                case "getContextPath": return "/stryde";
                case "setAttribute": attributes.put((String) args[0], args[1]); return null;
                case "getAttribute": return attributes.get(args[0]);
                case "getRequestDispatcher":
                    forwarded = (String) args[0];
                    return proxy(RequestDispatcher.class, (d, operation, values) -> null);
                default: return null;
            }
        });
        response = proxy(HttpServletResponse.class, (p, method, args) -> {
            if (method.getName().equals("sendRedirect")) redirect = (String) args[0];
            if (method.getName().equals("setStatus")) status = (int) args[0];
            if (method.getName().equals("sendError")) status = (int) args[0];
            return null;
        });
        controller = new CategoryController();
        replace("categoryService", service);
        replace("userService", new UserService() {
            @Override public User getUserById(Long id) { return Long.valueOf(7).equals(id) ? admin : null; }
        });
    }

    @Test public void adminCanListAndConsumesFlashMessage() throws Exception {
        sessionValues.put("message", "Category saved successfully.");
        controller.doGet(request, response);
        assertEquals("/admin/category-manage.jsp", forwarded);
        assertEquals(Boolean.TRUE, attributes.get("categoryLoaded"));
        assertEquals("Category saved successfully.", attributes.get("message"));
        assertNull(sessionValues.get("message"));
        assertEquals(List.of(), attributes.get("categories"));
    }

    @Test public void allFiveMutationsRedirectAfterSuccess() throws Exception {
        for (String action : new String[]{"insert", "update", "deactivate", "activate", "delete"}) {
            parameters.put("action", action);
            controller.doPost(request, response);
            assertEquals("/stryde/admin/categories", redirect);
            assertNotNull(sessionValues.get("message"));
            if (action.equals("activate")) assertEquals("Category activated successfully.", sessionValues.get("message"));
        }
        assertEquals(5, service.writes);
    }

    @Test public void anonymousRequestsCannotReadOrWrite() throws Exception {
        session = null;
        controller.doGet(request, response);
        assertEquals("/stryde/login.jsp", redirect);
        assertEquals("Please log in to manage categories.", sessionValues.get("message"));
        controller.doPost(request, response);
        assertEquals(0, service.writes + service.reads);
    }

    @Test public void customersAndInactiveAdminsCannotReadOrWrite() throws Exception {
        for (boolean inactive : new boolean[]{false, true}) {
            admin.setRole(inactive ? UserRole.ADMIN : UserRole.USER);
            admin.setActive(!inactive);
            controller.doGet(request, response);
            controller.doPost(request, response);
            assertEquals(403, status);
        }
        assertEquals(0, service.writes + service.reads);
    }

    @Test public void missingTokenAndGetDeleteNeverMutate() throws Exception {
        parameters.put("action", "delete");
        controller.doGet(request, response);
        parameters.remove("token");
        controller.doPost(request, response);
        assertEquals(0, service.writes);
        assertNotNull(attributes.get("message"));
    }

    @Test public void invalidIdsAndUnknownActionsNeverMutate() throws Exception {
        parameters.put("action", "delete");
        parameters.put("categoryId", "abc");
        controller.doPost(request, response);
        assertNotNull(attributes.get("message"));
        parameters.put("action", "unknown");
        controller.doPost(request, response);
        assertEquals(0, service.writes);
    }

    @Test public void editLoadsCategoryAndSaveFailurePreservesForm() throws Exception {
        parameters.put("action", "edit");
        controller.doGet(request, response);
        assertSame(service.category, attributes.get("formCategory"));
        service.result = CategoryResult.NAME_EXISTS;
        parameters.put("action", "update");
        controller.doPost(request, response);
        assertEquals("Shoes", ((Category) attributes.get("formCategory")).getName());
        assertNotNull(attributes.get("message"));
        assertNull(redirect);
    }

    @Test public void listAndWriteExceptionsUseMessageWithoutLeakingDetails() throws Exception {
        service.fail = true;
        controller.doGet(request, response);
        assertNotNull(attributes.get("message"));
        assertEquals(List.of(), attributes.get("categories"));
        parameters.put("action", "insert");
        controller.doPost(request, response);
        assertFalse(attributes.get("message").toString().contains("private database details"));
    }

    private void replace(String name, Object value) throws Exception {
        Field field = CategoryController.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(controller, value);
    }

    private HttpSession newSession() {
        return proxy(HttpSession.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getAttribute": return sessionValues.get(args[0]);
                case "setAttribute": sessionValues.put((String) args[0], args[1]); return null;
                case "removeAttribute": sessionValues.remove(args[0]); return null;
                default: return null;
            }
        });
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private static class TestService extends CategoryService {
        int reads, writes;
        boolean fail;
        CategoryResult result = CategoryResult.SUCCESS;
        Category category = new Category();
        @Override public List<Category> getListCategories() {
            reads++;
            if (fail) throw new IllegalStateException("private database details");
            return List.of();
        }
        @Override public Category getCategoryById(Long id) { return category; }
        private CategoryResult write() {
            if (fail) throw new IllegalStateException("private database details");
            writes++;
            return result;
        }
        @Override public CategoryResult insert(Category category) { return write(); }
        @Override public CategoryResult update(Category category) { return write(); }
        @Override public CategoryResult deactivate(Long id) { return write(); }
        @Override public CategoryResult activate(Long id) { return write(); }
        @Override public CategoryResult delete(Long id) { return write(); }
    }
}
