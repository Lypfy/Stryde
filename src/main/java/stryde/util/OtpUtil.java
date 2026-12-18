package stryde.util;

import java.security.SecureRandom;

public class OtpUtil {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static String generateOtp(int digits) {
        int max = (int) Math.pow(10, digits);
        int otp = SECURE_RANDOM.nextInt(max);
        return String.format("%0" + digits + "d", otp);
    }
}