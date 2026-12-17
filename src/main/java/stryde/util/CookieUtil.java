package stryde.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

public class CookieUtil {
    public static void deleteCookie(HttpServletResponse response, Cookie[] cookies, String name){
        if (cookies == null) return;
        for (Cookie cookie: cookies) {
            if (cookie.getName().equals(name)) {
                cookie.setMaxAge(0);
                cookie.setPath("/");
                response.addCookie(cookie);
                return;
            }
        }
    }
}
