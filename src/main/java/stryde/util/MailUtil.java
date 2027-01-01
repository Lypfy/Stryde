package stryde.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import stryde.enums.PaymentMethod;
import stryde.model.LineItem;
import stryde.model.Order;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;

public class MailUtil {
    private final String webhookUrl;
    private final String webhookToken;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL) // Bắt buộc vì Apps Script trả 302
            .build();

    public MailUtil() {
        this.webhookUrl = System.getenv("MAIL_WEBHOOK_URL");
        this.webhookToken = System.getenv("MAIL_WEBHOOK_TOKEN");

        if (webhookUrl == null || webhookUrl.isBlank()
                || webhookToken == null || webhookToken.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình MAIL_WEBHOOK_URL hoặc MAIL_WEBHOOK_TOKEN cho tiến trình Java"
            );
        }
    }

    private void sendEmail(String to, String subject, String body) throws Exception {
        String json = "{"
                + "\"token\":\"" + escapeJson(webhookToken) + "\","
                + "\"to\":\"" + escapeJson(to) + "\","
                + "\"subject\":\"" + escapeJson(subject) + "\","
                + "\"body\":\"" + escapeJson(body) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
        );
        if (response.statusCode() != 200 || !"OK".equals(response.body().trim())) {
            throw new IOException("Gửi mail thất bại (" + response.statusCode() + "): " + response.body());
        }
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"': sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    public void sendOtp(HttpServletRequest request, String recipient) throws Exception {
        String otp = OtpUtil.generateOtp(6);
        String subject = "Mã xác nhận đặt lại mật khẩu Stryde";
        String body = "Mã xác nhận của bạn là: " + otp
                + "\nMã có hiệu lực trong 5 phút."
                + "\nKhông chia sẻ mã này với người khác.";

        sendEmail(recipient, subject, body);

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
        String subject = "Xác nhận đơn hàng #" + order.getOrderId() + " - Stryde";
        String body = "Xin chào " + fullName + ","
                + "\n\nCảm ơn bạn đã đặt hàng tại Stryde! Đơn hàng của bạn đã được tiếp nhận."
                + "\n\nMã đơn hàng: #" + order.getOrderId()
                + "\nĐịa chỉ giao hàng: " + order.getShippingAddress()
                + "\nPhương thức thanh toán: " + methodText
                + noteLine
                + bankTransferInfo
                + "\n\nDanh sách sản phẩm:\n" + itemsText
                + "\nTổng thanh toán: " + amountText
                + "\n\nChúng tôi sẽ sớm xác nhận và giao hàng đến bạn."
                + "\nTrân trọng,\nStryde";

        sendEmail(order.getUser().getEmail(), subject, body);
    }
}
