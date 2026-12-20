package stryde.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.*;
import org.junit.Before;
import org.junit.Test;
import stryde.model.Address;
import stryde.service.AddressService;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class AddressControllerTest {
    private final Map<String, Object> sessionValues = new HashMap<>();
    private final Map<String, Object> attributes = new HashMap<>();
    private final Map<String, String> parameters = new HashMap<>();
    private final TestService service = new TestService();
    private AddressController controller;
    private HttpSession session;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private String forwarded;
    private String redirect;

    @Before
    public void setUp() throws Exception {
        sessionValues.put("userId", 7L);
        sessionValues.put("addressToken", "test-token");
        parameters.put("token", "test-token");
        parameters.put("street", "Street");
        parameters.put("district", "District");
        parameters.put("city", "City");
        parameters.put("userId", "999");
        session = proxy(HttpSession.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getAttribute": return sessionValues.get(args[0]);
                case "setAttribute": sessionValues.put((String) args[0], args[1]); return null;
                case "removeAttribute": sessionValues.remove(args[0]); return null;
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
                    forwarded = (String) args[0];
                    return proxy(RequestDispatcher.class, (d, operation, values) -> null);
                default: return null;
            }
        });
        response = proxy(HttpServletResponse.class, (p, method, args) -> {
            if (method.getName().equals("sendRedirect")) redirect = (String) args[0];
            return null;
        });
        controller = new AddressController();
        Field field = AddressController.class.getDeclaredField("addressService");
        field.setAccessible(true);
        field.set(controller, service);
    }

    @Test
    public void listLoadsIntoUserPageAndConsumesFlashMessage() throws Exception {
        sessionValues.put("message", "Address added successfully.");
        controller.doGet(request, response);
        assertEquals("/user.jsp", forwarded);
        assertEquals("addresses", attributes.get("tab"));
        assertEquals(List.of(), attributes.get("addresses"));
        assertEquals("Address added successfully.", attributes.get("message"));
        assertNull(sessionValues.get("message"));
        assertEquals(Long.valueOf(7), service.owner);
    }

    @Test
    public void allWritesUseSessionOwnerAndRedirectAfterSuccess() throws Exception {
        for (String action : new String[]{"insert", "update", "delete", "setDefault"}) {
            parameters.put("action", action);
            parameters.put("addressId", "2");
            controller.doPost(request, response);
            assertEquals(Long.valueOf(7), service.owner);
            assertEquals("/stryde/address", redirect);
            assertNotNull(sessionValues.get("message"));
        }
        assertEquals(4, service.writes);
    }

    @Test
    public void anonymousGetAndPostRequireLogin() throws Exception {
        session = null;
        controller.doGet(request, response);
        assertEquals("/login.jsp", forwarded);
        assertNotNull(attributes.get("message"));
        controller.doPost(request, response);
        assertEquals("/login.jsp", forwarded);
        assertEquals(0, service.writes);
    }

    @Test
    public void missingTokenRejectsWrite() throws Exception {
        parameters.remove("token");
        parameters.put("action", "delete");
        parameters.put("addressId", "2");
        controller.doPost(request, response);
        assertEquals(0, service.writes);
        assertNotNull(attributes.get("message"));
        assertEquals("/user.jsp", forwarded);
    }

    @Test
    public void invalidIdsAndActionsNeverWrite() throws Exception {
        for (String id : new String[]{"abc", "", "9223372036854775808"}) {
            parameters.put("action", "delete");
            parameters.put("addressId", id);
            controller.doPost(request, response);
            assertNotNull(attributes.get("message"));
        }
        parameters.put("action", "unknown");
        controller.doPost(request, response);
        assertEquals(0, service.writes);
    }

    @Test
    public void validationFailurePreservesSubmittedFields() throws Exception {
        parameters.put("action", "insert");
        parameters.put("street", "   ");
        controller.doPost(request, response);
        assertEquals(0, service.writes);
        assertNotNull(attributes.get("formAddress"));
        assertNotNull(attributes.get("message"));
        assertEquals("/user.jsp", forwarded);
    }

    @Test
    public void listFailureIsNotReportedAsEmptySuccess() throws Exception {
        service.failList = true;
        controller.doGet(request, response);
        assertNotNull(attributes.get("message"));
        assertEquals(List.of(), attributes.get("addresses"));
    }

    @Test
    public void editCannotLoadAnotherUsersAddressAndGetCannotDelete() throws Exception {
        parameters.put("action", "edit");
        parameters.put("addressId", "99");
        controller.doGet(request, response);
        assertNull(attributes.get("formAddress"));
        assertNotNull(attributes.get("message"));
        parameters.put("action", "delete");
        controller.doGet(request, response);
        assertEquals(0, service.writes);
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, handler);
    }

    private static class TestService extends AddressService {
        Long owner;
        int writes;
        boolean failList;
        @Override public List<Address> getListAddresses(Long userId) {
            owner = userId;
            return failList ? null : List.of();
        }
        @Override public Address getAddressById(Long userId, Long addressId) {
            owner = userId;
            return null;
        }
        @Override public boolean insert(Long userId, Address address) { owner = userId; writes++; return true; }
        @Override public boolean update(Long userId, Address address) { owner = userId; writes++; return true; }
        @Override public boolean delete(Long userId, Long addressId) { owner = userId; writes++; return true; }
        @Override public boolean setDefault(Long userId, Long addressId) { owner = userId; writes++; return true; }
    }
}
