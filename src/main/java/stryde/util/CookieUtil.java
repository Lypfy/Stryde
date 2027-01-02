package stryde.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CookieUtil {
    public static void addCookie(HttpServletResponse response, String name, String value,
                                 int maxAge, String path, boolean httpOnly, boolean secure) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(maxAge);
        cookie.setPath(path == null || path.isEmpty() ? "/" : path);
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(secure);
        response.addCookie(cookie);
    }

    public static void deleteCookie(HttpServletRequest request, HttpServletResponse response,
                                    String name, boolean httpOnly) {
        String path = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        addCookie(response, name, "", 0, path, httpOnly, request.isSecure());
    }
}
