package stryde.service;

import jakarta.persistence.NoResultException;
import stryde.dao.OrderDAO;
import stryde.enums.OrderStatus;
import stryde.enums.PaymentMethod;
import stryde.model.Order;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
//    Method phụ ktr chuyển trạng thái đơn hàng
    private boolean isValidStatusTransition (OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }
        return switch (currentStatus){
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.SHIPPING;
            case SHIPPING -> newStatus == OrderStatus.DELIVERED;
            default -> false;
        };
    }
//    Admin xem DS đơn
    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }
//    Lấy DS đơn theo filter
    public List<Order> getFilteredOrder(String key, OrderStatus status, PaymentMethod paymentMethod, String paymentStatus) {
        Long orderId = null;
        String phone = null;
        if (key != null) {
            String clean = key.trim();
            if (!clean.isEmpty()) {
                if (clean.startsWith("#")) {
                    String idPart = clean.substring(1).trim();
                    try {
                        orderId = Long.parseLong(idPart);
                        if (orderId <= 0) {
                            return List.of();
                        }
                    } catch (NumberFormatException e) {
                        return List.of();
                    }
                } else {
                    phone = clean;
                }
            }
        }
        String cleanPaymentStatus = null;
        if (paymentStatus != null) {
            String upper = paymentStatus.trim().toUpperCase();
            if ("PAID".equals(upper) || "UNPAID".equals(upper)) {
                cleanPaymentStatus = upper;
            }
        }
        return orderDAO.findWithFilter(orderId, phone, status, paymentMethod, cleanPaymentStatus);
    }
//    User xem lịch sử đơn hàng
    public List<Order> getOrdersByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            return List.of();
        }
        return orderDAO.findByUserId(userId);
    }
//    Admin xem chi tiết đơn hàng
    public Order getOrderById(Long orderId) {
        if (orderId == null || orderId <= 0) {
            return  null;
        }
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            return  null;
        }
        return order;
    }
//    user xem chi tiết đơn
    public Order getOrderByIdAndUserId(Long orderId, Long userId) {
        if (userId == null || userId <= 0) {
            return   null;
        }
        Order order = getOrderById(orderId);
        if (order == null || order.getUser() == null
                || !userId.equals(order.getUser().getUserId())) {
            return null;
        }
        return order;
    }
//    Cập nhật trạng thái đơn hàng
    public boolean updateOrderStatus(Long orderId, OrderStatus newStatus) {
        if (newStatus == null ||  newStatus == OrderStatus.CANCELLED) {
            return false;
        }
        Order order = getOrderById(orderId);
        if (order == null || !isValidStatusTransition(order.getStatus(), newStatus)) {
            return false;
        }
        if (order.getStatus() == OrderStatus.PENDING
                && newStatus == OrderStatus.CONFIRMED
                && order.getPayment() != null
                && order.getPayment().getPaymentMethod() == PaymentMethod.BANK_TRANSFER
                && order.getPayment().getPaymentDate() == null) {
            return false;
        }
        return orderDAO.updateOrderStatus(orderId, order.getStatus(), newStatus);
    }
//    Huỷ đơn hàng
    public boolean cancelOrder(Long orderId, Long userId) {
        Order order = getOrderByIdAndUserId(orderId, userId);
        if (order == null || !isValidStatusTransition(order.getStatus(), OrderStatus.CANCELLED)) {
            return false;
        }
        return orderDAO.updateOrderStatus(orderId, order.getStatus(), OrderStatus.CANCELLED);
    }
//    Tạo đơn hàng
    public Order createOrder(Long userId, List<Long> itemIds, Long addressId, Long couponId, PaymentMethod paymentMethod, String note) {
        if  (userId == null || userId <= 0) {
            return  null;
        }
        if (itemIds == null || itemIds.isEmpty()) {
            return  null;
        }
        for (Long id : itemIds) {
            if (id == null || id <= 0) return null;
        }
        List<Long> uniqueItemIds = new ArrayList<>(new LinkedHashSet<>(itemIds));
        if (addressId == null || addressId <= 0) {
            return  null;
        }
        if (paymentMethod == null) {
            return  null;
        }
        if (note != null) {
            note = note.trim();
            if (note.isEmpty()) {
                note = null;
            } else if (note.length() > 255) {
                note = note.substring(0, 255);
            }
        }
        if (couponId != null && couponId <= 0) return null;
        return orderDAO.createOrder(userId, uniqueItemIds, addressId, couponId, paymentMethod, note);
    }
}
