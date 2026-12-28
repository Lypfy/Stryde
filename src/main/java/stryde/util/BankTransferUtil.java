package stryde.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class BankTransferUtil {
    private static final String DEFAULT_BANK_ID = "MB";
    private static final String DEFAULT_BANK_NAME = "MB Bank";
    private static final String DEFAULT_ACCOUNT_NO = "0123456789";
    private static final String DEFAULT_ACCOUNT_NAME = "STRYDE STORE";
    private BankTransferUtil() {}
    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ?  defaultValue : value.trim();
    }
    public static String getBankId() {
        return getEnvOrDefault("STRYDE_BANK_ID", DEFAULT_BANK_ID);
    }

    public static String getBankName() {
        return getEnvOrDefault("STRYDE_BANK_NAME", DEFAULT_BANK_NAME);
    }

    public static String getAccountNo() {
        return getEnvOrDefault("STRYDE_BANK_ACCOUNT_NO", DEFAULT_ACCOUNT_NO);
    }

    public static String getAccountName() {
        return getEnvOrDefault("STRYDE_BANK_ACCOUNT_NAME", DEFAULT_ACCOUNT_NAME);
    }
    public static String buildTransferContent(Long orderId) {
        if (orderId == null || orderId <= 0) {
            return "";
        }
        return "STRYDE" + orderId;
    }
    public static String buildQrUrl(BigDecimal amount, Long orderId) {
        if (amount == null || amount.signum() <= 0 || orderId == null || orderId <= 0) {
            return "";
        }
        String amountStr = amount.setScale(0, RoundingMode.HALF_UP).toPlainString();
        String addInfo = URLEncoder.encode(buildTransferContent(orderId), StandardCharsets.UTF_8)
                .replace("+", "%20");
        String accountName = URLEncoder.encode(getAccountName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        return "https://img.vietqr.io/image/"
                + getBankId() + "-" + getAccountNo() + "-compact2.png"
                + "?amount=" + amountStr
                + "&addInfo=" + addInfo
                + "&accountName=" + accountName;
    }
}
