package stryde.service;

import stryde.dao.PaymentDAO;
import stryde.enums.PaymentMethod;
import stryde.model.Payment;

import java.math.BigDecimal;

public class PaymentService {
    private final PaymentDAO paymentDAO = new PaymentDAO();
    public Payment createPayment(PaymentMethod paymentMethod, BigDecimal amount) {
        if (paymentMethod == null) {
            return null;
        }
        if  (amount == null || amount.signum() <= 0) {
            return null;
        }
        Payment payment = new Payment();
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(amount);
        return paymentDAO.insertPayment(payment) ? payment : null;
    }
    public Payment getPaymentByOrderId(Long orderId) {
        if (orderId == null ||  orderId <= 0) {
            return null;
        }
        Payment payment = paymentDAO.findByOrderId(orderId);
        if (payment == null) {
            return null;
        }
        return payment;
    }
    public boolean confirmPaymentByOrderId(Long orderId) {
        if (orderId == null ||  orderId <= 0) {
            return false;
        }
        return paymentDAO.confirmPaymentByOrderId(orderId);
    }
}
