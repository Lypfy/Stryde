package stryde.util;

import com.resend.Resend;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import javax.swing.text.html.HTML;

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
}