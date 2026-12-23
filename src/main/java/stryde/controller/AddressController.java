package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import stryde.model.Address;
import stryde.service.AddressService;

import java.io.IOException;
import java.util.List;

@WebServlet("/address")
public class AddressController extends HttpServlet {
    private final AddressService addressService = new AddressService();

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getUserId(request);
        if (userId == null) {
            request.setAttribute("message", "Please log in to manage your addresses.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String message = (String) session.getAttribute("message");
        session.removeAttribute("message");
        try {
            String action = request.getParameter("action");
            if ("edit".equals(action)) {
                Long addressId = Long.valueOf(request.getParameter("addressId"));
                Address address = addressService.getAddressById(userId, addressId);
                if (address == null) message = "Address not found.";
                else request.setAttribute("formAddress", address);
            }
            else if (action != null && !action.equals("list")) {
                message = "Invalid address action.";
            }
        }
        catch (Exception e) {
            System.out.println(e);
            message = "Unable to load the address. Please check the address ID and try again.";
        }
        request.setAttribute("message", message);
        showAddresses(request, response, userId);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Long userId = getUserId(request);
        if (userId == null) {
            request.setAttribute("message", "Please log in to manage your addresses.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(false);

        String message;
        boolean success = false;
        try {
            String action = request.getParameter("action");
            if ("insert".equals(action) || "update".equals(action)) {
                
                String street = request.getParameter("street");
                String district = request.getParameter("district");
                String city = request.getParameter("city");
                Boolean isDefault = "true".equals(request.getParameter("isDefault"));
                Address address = new Address(street, district, city, isDefault);
                if (action.equals("update")) {
                    String addressId = request.getParameter("addressId");
                    if (addressId != null && !addressId.isBlank()) {
                        address.setAddressId(Long.parseLong(addressId));
                    }
                    
                }
                request.setAttribute("formAddress", address);
                message = addressService.validate(address);
                if (message == null) {
                    success = action.equals("insert")
                            ? addressService.insert(userId, address) : addressService.update(userId, address);
                    message = success ? "Address saved successfully." : "Unable to save the address. Please try again.";
                }
            }
            else if ("delete".equals(action)) {
                Long addressId = Long.valueOf(request.getParameter("addressId"));
                success = addressService.delete(userId, addressId);
                message = success ? "Address deleted successfully." : "Unable to delete the address. Please try again.";
            }
            else if ("setDefault".equals(action)) {
                Long addressId = Long.valueOf(request.getParameter("addressId"));
                success = addressService.setDefault(userId, addressId);
                message = success ? "Default address updated successfully." : "Unable to set the default address. Please try again.";
            }
            else {
                message = "Invalid address action.";
            }
        }
        catch (Exception e) {
            System.out.println(e);
            message = "Unable to process the address. Please check your information and try again.";
        }

        if (success) {
            session.setAttribute("message", message);
            response.sendRedirect(request.getContextPath() + "/address");
        }
        else {
            request.setAttribute("message", message);
            showAddresses(request, response, userId);
        }
    }

    private Long getUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        
        // Nếu có userId thuộc kiểu Long thì gán vào biến userId, ko thì trả về false - tránh lỗi null
        if (session != null && session.getAttribute("userId") instanceof Long userId && userId > 0) {
            return userId;
        }
        return null;
    }

    private void showAddresses(HttpServletRequest request, HttpServletResponse response, Long userId)
            throws ServletException, IOException {
        List<Address> addresses = null;
        try {
            addresses = addressService.getListAddresses(userId);
        }
        catch (Exception e) {
            System.out.println(e);
        }
        if (addresses == null) {
            request.setAttribute("message", "Unable to load addresses. Please try again.");
            addresses = List.of();
        }
        request.setAttribute("addresses", addresses);
        request.setAttribute("addressLoaded", true);
        request.setAttribute("tab", "addresses");
        request.getRequestDispatcher("/user.jsp").forward(request, response);
    }
}
