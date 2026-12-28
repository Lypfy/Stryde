package stryde.util;

import com.resend.Resend;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import stryde.enums.PaymentMethod;
import stryde.model.LineItem;
import stryde.model.Order;

import javax.swing.text.html.HTML;
import java.text.NumberFormat;
import java.util.Locale;

public class MailUtil {
    private final Resend resend;

    public MailUtil() {
        String apiKey = System.getenv("RESEND_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình RESEND_API_KEY cho tiến trình Java"
            );
        }

        resend = new Resend(apiKey);
    }

    public void sendOtp(HttpServletRequest request, String recipient) throws Exception {
        String otp = OtpUtil.generateOtp(6);

        CreateEmailOptions options = CreateEmailOptions.builder()
                .from("Stryde <onboarding@resend.dev>")
                .to(recipient)
                .subject("Mã xác nhận đặt lại mật khẩu Stryde")
                .text(
                        "Mã xác nhận của bạn là: " + otp
                                + "\nMã có hiệu lực trong 5 phút."
                                + "\nKhông chia sẻ mã này với người khác."
                )
                .build();
        CreateEmailResponse result = resend.emails().send(options);
        HttpSession session = request.getSession();
        session.setAttribute("otp", otp);
        long expiresAt = System.currentTimeMillis() + 5 * 60 * 1000L;
        session.setAttribute("otpExpiresAt", expiresAt);
    }
    public void sendOrderConfirm(Order order) throws Exception {
        if (order == null || order.getUser() == null || order.getUser().getEmail() == null) {
            return;
        }
        String fullName = order.getUser().getFullName() != null ? order.getUser().getFullName() : "Quý khách";
        String methodText = order.getPayment() != null && order.getPayment().getPaymentMethod() == PaymentMethod.BANK_TRANSFER
                ? "Chuyển khoản ngân hàng"
                : "Thanh toán khi nhận hàng (COD)";
        String amountText = order.getPayment() != null && order.getPayment().getAmount() != null
                ? NumberFormat.getInstance(Locale.of("vi", "VN")).format(order.getPayment().getAmount()) + " đ"
                : "0 đ";
        String noteLine = (order.getNote() != null && !order.getNote().isBlank())
                ? "\nGhi chú: " + order.getNote()
                : "";
        String bankTransferInfo = "";
        if (order.getPayment() != null && order.getPayment().getPaymentMethod() == PaymentMethod.BANK_TRANSFER) {
            bankTransferInfo = "\n\nThông tin chuyển khoản:"
                    + "\n- Ngân hàng: " + BankTransferUtil.getBankName()
                    + "\n- Số tài khoản: " + BankTransferUtil.getAccountNo()
                    + "\n- Chủ tài khoản: " + BankTransferUtil.getAccountName()
                    + "\n- Số tiền: " + amountText
                    + "\n- Nội dung chuyển khoản: " + BankTransferUtil.buildTransferContent(order.getOrderId())
                    + "\nVui lòng hoàn tất chuyển khoản trong vòng 24 giờ và ghi đúng nội dung để cửa hàng đối soát.";
        }

        String itemsText = "";
        if (order.getLineItems() != null) {
            for (LineItem item : order.getLineItems()) {
                itemsText += "- " + item.getProductVariant().getProduct().getName()
                        + " (" + item.getProductVariant().getColor().getName()
                        + " - Size " + item.getProductVariant().getSize().getSizeValue() + ")"
                        + " x" + item.getQuantity() + "\n";
            }
        }
        CreateEmailOptions options = CreateEmailOptions.builder()
                .from("Stryde <onboarding@resend.dev>")
                .to(order.getUser().getEmail())
                .subject("Xác nhận đơn hàng #" + order.getOrderId() + " - Stryde")
                .text(
                        "Xin chào " + fullName + ","
                                + "\n\nCảm ơn bạn đã đặt hàng tại Stryde! Đơn hàng của bạn đã được tiếp nhận."
                                + "\n\nMã đơn hàng: #" + order.getOrderId()
                                + "\nĐịa chỉ giao hàng: " + order.getShippingAddress()
                                + "\nPhương thức thanh toán: " + methodText
                                + noteLine
                                + bankTransferInfo
                                + "\n\nDanh sách sản phẩm:\n" + itemsText
                                + "\nTổng thanh toán: " + amountText
                                + "\n\nChúng tôi sẽ sớm xác nhận và giao hàng đến bạn."
                                + "\nTrân trọng,\nStryde"
                )
                .build();
        resend.emails().send(options);
    }
}