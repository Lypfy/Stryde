package stryde.service;

import jakarta.persistence.NoResultException;
import stryde.dao.OrderDAO;
import stryde.enums.OrderStatus;
import stryde.model.Order;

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
}
