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
            throw new IllegalArgumentException("Id người dùng không hợp lệ");
        }
        return orderDAO.findByUserId(userId);
    }
//    Admin xem chi tiết đơn hàng
    public Order getOrderById(Long orderId) {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Id đơn hàng không hợp lệ!");
        }
        Order order = orderDAO.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng!");
        }
        return order;
    }
//    user xem chi tiết đơn
    public Order getOrderByIdAndUserId(Long orderId, Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Id người dùng không hợp lệ!");
        }
        Order order = getOrderById(orderId);
        if (order.getUser() == null
                || !userId.equals(order.getUser().getUserId())) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng!");
        }
        return order;
    }
//    Cập nhật trạng thái đơn hàng
    public void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Thiếu trạng thái mới của đơn hàng!");
        }
        if (newStatus == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Trạng thái không được chấp nhận");
        }
        Order order = getOrderById(orderId);
        if (!isValidStatusTransition(order.getStatus(), newStatus)) {
            throw new IllegalStateException(
                    "Không thể chuyển trạng thái từ " + order.getStatus() + " sang " + newStatus
            );
        }
        boolean updated = orderDAO.updateOrderStatus(orderId, order.getStatus(), newStatus);
        if (!updated) {
            throw new IllegalStateException("Đơn hàng có thể đã thay đổi. Vui lòng tải lại trang!");
        }
    }
//    Huỷ đơn hàng
    public void cancelOrder(Long orderId, Long userId) {
        Order order = getOrderByIdAndUserId(orderId, userId);
        if (!isValidStatusTransition(order.getStatus(), OrderStatus.CANCELLED)) {
            throw new IllegalStateException("Chỉ có thể hủy đơn hàng đang chờ xác nhận!");
        }
        boolean updated = orderDAO.updateOrderStatus(orderId, order.getStatus(), OrderStatus.CANCELLED);
        if (!updated) {
            throw new IllegalStateException("Đơn hàng có thể đã thay đổi. Vui lòng tải lại trang!");
        }
    }
}
