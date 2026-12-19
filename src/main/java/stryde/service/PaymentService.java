package stryde.service;

import stryde.dao.PaymentDAO;
import stryde.enums.PaymentMethod;
import stryde.model.Payment;

import java.math.BigDecimal;

public class PaymentService {
    private final PaymentDAO paymentDAO = new PaymentDAO();
    public Payment createPayment(PaymentMethod paymentMethod, BigDecimal amount) {
        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn phương thức thanh toán."
            );
        }
        if  (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Số tiền thanh toán không hợp lệ."
            );
        }
        Payment payment = new Payment();
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(amount);
        paymentDAO.insertPayment(payment);
        return payment;
    }
    public Payment getPaymentByOrderId(Long orderId) {
        if (orderId == null ||  orderId <= 0) {
            throw new IllegalArgumentException(
                    "Mã đơn hàng không hợp lệ."
            );
        }
        Payment payment = paymentDAO.findByOrderId(orderId);
        if (payment == null) {
            throw new IllegalArgumentException(
                    "Không tìm thấy thông tin thanh toán của đơn hàng này."
            );
        }
        return payment;
    }
    public void confirmPayment(Long paymentId) {
        if  (paymentId == null || paymentId <= 0) {
            throw new IllegalArgumentException(
                    "Mã thanh toán không hợp lệ."
            );
        }
        boolean success = paymentDAO.confirmPayment(paymentId);
        if (!success) {
            throw new IllegalArgumentException(
                    "Thanh toán không tồn tại hoặc đã được xác nhận."
            );
        }
    }
}
