package stryde.service;

import jakarta.persistence.NoResultException;
import stryde.dao.CouponDao;
import stryde.dao.CouponOfUserDao;
import stryde.dao.OrderDAO;
import stryde.dao.ProductVariantDAO;
import stryde.enums.CouponDiscountType;
import stryde.enums.OrderStatus;
import stryde.enums.PaymentMethod;
import stryde.model.LineItem;
import stryde.model.Coupon;
import stryde.model.Order;
import stryde.model.ProductVariant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductVariantDAO productVariantDAO = new ProductVariantDAO();
    private final CouponDao couponDAO = new CouponDao();
    private final CouponOfUserDao couponOfUserDAO = new CouponOfUserDao();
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
        if (orderId == null || orderId <= 0 || userId == null || userId <= 0) {
            return false;
        }
        return orderDAO.cancelOrder(orderId, userId);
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
//    Tạo LineItem tạm thời cho chức năng mua hàng từ trang sản phẩm
    public LineItem prepareBuyNowItem(Long variantId, int quantity) {
        if (variantId == null ||  variantId <= 0  || quantity <= 0) return null;
        ProductVariant variant = productVariantDAO.getVariantForAdmin(variantId);
        if (variant == null || !variant.isActive()) {
            return null;
        }
        if (variant.getProduct() == null
                || !variant.getProduct().isActive()) {
            return null;
        }
        if (variant.getColor() == null
                || !variant.getColor().isActive()) {
            return null;
        }
        if (variant.getSize() == null
                || !variant.getSize().isActive()) {
            return null;
        }
        if (quantity > variant.getStockQuantity()) {
            return null;
        }
        LineItem lineItem = new LineItem();
        lineItem.setQuantity(quantity);
        lineItem.setProductVariant(variant);
        return lineItem;
    }

    public BigDecimal totalPrice(Long variantId, int quantity, Long couponId, Long userId) {
        BigDecimal total = BigDecimal.ZERO;
        total = orderDAO.totalPrice(variantId, quantity);
        if(couponId != null && couponId <= 0){
            return total ;
        }

        if(!couponDAO.checkCouponValid(couponId) || !couponOfUserDAO.ckeckCouponValid(userId, couponId)){
            throw new IllegalArgumentException(
                    "Mã giảm giá không tồn tại");
        }

        Coupon coupon = couponDAO.findById(couponId) ;

        BigDecimal discount = BigDecimal.ZERO;

        if(coupon.getCouponDiscountType() == CouponDiscountType.PERCENTAGE){
            discount = total.multiply(coupon.getDiscountValue());
            discount = discount.divide(BigDecimal.valueOf(100));
        }else {
            discount = coupon.getDiscountValue();
        }

        BigDecimal result = total.subtract(discount);

        if (result.compareTo(BigDecimal.ZERO) < 0) {
            result = BigDecimal.ZERO;
        }

        return result;


    }
}
