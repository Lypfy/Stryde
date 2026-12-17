# Session, cookie JSESSIONID và đăng nhập trong Stryde

## 1. Cách hiểu đúng

Bạn hiểu đúng ý chính, nhưng cần sửa một chỗ: **browser không lấy session hoặc userId từ JSESSIONID. Browser chỉ lưu và gửi lại cookie; Tomcat tìm session trên server, rồi code Java đọc userId từ session đó.**

Diễn đạt đầy đủ:

> Khi ứng dụng tạo session mới, Tomcat quản lý session trên server và gửi mã session cho browser bằng cookie JSESSIONID. Browser nhận response và lưu cookie. Với các request phù hợp phạm vi cookie, browser tự gửi lại JSESSIONID. Tomcat dùng ID đó để tìm session, sau đó controller lấy userId đã lưu trong session để xử lý hoặc truy vấn thông tin người dùng.

| Thành phần | Nằm ở đâu? | Chứa hoặc thực hiện gì? |
|---|---|---|
| Cookie `JSESSIONID` | Browser | Mã nhận diện session |
| Session | Server, do Tomcat quản lý | Các thuộc tính như `userId` |
| Controller | Server | Xác thực đăng nhập, đọc và ghi session |
| Bản ghi người dùng | Database | Email, tên, vai trò và dữ liệu tài khoản |

`JSESSIONID` là khóa tra cứu, không phải chuỗi chứa userId đã mã hóa. Không giải mã nó để lấy userId.

## 2. Luồng đăng nhập và truy cập trang cần bảo vệ

```text
Browser                         Tomcat / ứng dụng                       Database
   |                                    |                                  |
   | POST /user?action=login             |                                  |
   | email + password ----------------->| Kiểm tra thông tin -------------->|
   |                                    |<---------------------- User hoặc null
   |                                    |
   |                                    | Nếu xác thực thành công:
   |                                    | - Lấy hoặc tạo session
   |                                    | - Đổi ID session
   |                                    | - Lưu userId vào session
   |<--- Set-Cookie: JSESSIONID=xyz ------|
   |<--- Redirect đến trang chủ ---------|
   |
   | Browser lưu cookie
   |
   | GET /account                       |
   | Cookie: JSESSIONID=xyz ------------>| Tomcat tìm session có ID xyz
   |                                    | Controller đọc userId từ session
   |                                    | Tìm User theo userId ----------->|
   |                                    |<----------------------------- User
   |<--- Trang thông tin tài khoản ------|
```

Cookie thực sự được browser lưu khi nhận response có header `Set-Cookie`, nếu chính sách của browser cho phép. Gọi `getSession()` trên server chưa có nghĩa browser đã nhận cookie ngay lúc đó.

Session có thể tồn tại trước khi đăng nhập, chẳng hạn để lưu giỏ hàng. JSP cũng mặc định tham gia session và có thể tạo session. Vì vậy, **có JSESSIONID hoặc có session không đồng nghĩa đã đăng nhập**. Ứng dụng phải kiểm tra thuộc tính chỉ được lưu sau khi xác thực thành công.

## 3. Code đăng nhập phù hợp với dự án

Hiện tại `UserService.login(email, password)` trả về `User` khi xác thực thành công và `null` khi thất bại. Model `User` dùng `Long userId`, getter là `getUserId()`.

Thay phần xử lý bên trong nhánh `action.equals("login")` của `UserController.doPost()` bằng:

```java
String email = request.getParameter("email");
String password = request.getParameter("password");

if (email == null || email.isBlank()
        || password == null || password.isEmpty()) {
    request.setAttribute("message", "Vui lòng nhập email và mật khẩu.");
    request.getRequestDispatcher("/login.jsp").forward(request, response);
    return;
}

User user = userService.login(email, password);

if (user == null) {
    request.setAttribute("message", "Email hoặc mật khẩu không đúng.");
    request.getRequestDispatcher("/login.jsp").forward(request, response);
    return;
}

// Lấy session hiện có, hoặc tạo mới nếu chưa có session hợp lệ.
HttpSession session = request.getSession();

// Đổi ID sau khi xác thực thành công; giữ nguyên thuộc tính session.
// Giúp chống session fixation, không thay thế HTTPS hay chống XSS.
request.changeSessionId();

// Lưu Long trực tiếp, thống nhất kiểu khi đọc lại.
session.setAttribute("userId", user.getUserId());

// Hết hạn sau 30 phút không có request được tính là truy cập session.
session.setMaxInactiveInterval(30 * 60);

response.sendRedirect(request.getContextPath() + "/home.jsp");
return;
```

`UserController` đã có các import cần thiết cho đoạn trên. Đường dẫn `/home.jsp` cần tương ứng với trang thực tế của ứng dụng.

Các điểm cần sửa trong code hiện tại:

- Đang lưu `String.valueOf(user.getUserId())`: cách này dùng được nếu luôn đọc lại dưới dạng `String`, nhưng ví dụ này lưu trực tiếp `Long` để tránh chuyển đổi. Không ép một giá trị `String` thành `Long` bằng phép cast.
- Cần `return` sau `sendRedirect()`: nếu không, code vẫn chạy xuống `forward()` ở cuối `doPost()`, có thể gây lỗi vì response đã được commit.
- `request.setAttribute()` không đi theo redirect sang request mới. Khi báo lỗi bằng request attribute, ví dụ dùng `forward()` để trang JSP đọc được thông báo.

## 4. Đọc session ở controller cần đăng nhập

Ví dụ một servlet riêng cho trang tài khoản. Đoạn này kiểm tra danh tính trên mỗi request, rồi truy vấn User để lấy thông tin hiện tại.

```java
package stryde.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import stryde.dao.UserDAO;
import stryde.model.User;

import java.io.IOException;

@WebServlet("/account")
public class AccountController extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Tomcat dùng ID trong request để tìm session.
        // false: không tạo session mới nếu chưa có hoặc đã hết hạn.
        HttpSession session = request.getSession(false);
        Long userId = session == null
                ? null
                : (Long) session.getAttribute("userId");

        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        User user = userDAO.findById(userId);
        if (user == null) {
            // Tài khoản có thể đã bị xóa trong thời gian session còn sống.
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/view/account.jsp")
                .forward(request, response);
    }
}
```

Để dùng ví dụ này, cần tạo JSP tại `/WEB-INF/view/account.jsp` và thêm phương thức sau vào `UserDAO` vì DAO hiện chưa có `findById`:

```java
public User findById(Long userId) {
    EntityManager em = DBUtil.getEmFactory().createEntityManager();
    try {
        return em.find(User.class, userId);
    } finally {
        em.close();
    }
}
```

Các import cho phương thức này đã có trong `UserDAO` hiện tại. Đặt JSP dưới `WEB-INF` giúp browser không truy cập trực tiếp JSP để bỏ qua controller. Không hiển thị password hoặc bản băm password trong trang tài khoản.

Chỉ kiểm tra đăng nhập ở những chức năng cần bảo vệ. Không chặn trang đăng nhập, đăng ký hoặc danh sách sản phẩm công khai. Nếu có nhiều controller cần kiểm tra, chuyển phần kiểm tra chung sang Servlet Filter. Cả GET và POST của chức năng cần bảo vệ đều phải được kiểm tra.

## 5. Đọc JSESSIONID thủ công để hiểu cơ chế

Trong servlet, có thể đọc cookie như sau:

```java
String jsessionId = null;
jakarta.servlet.http.Cookie[] cookies = request.getCookies();

if (cookies != null) {
    for (jakarta.servlet.http.Cookie cookie : cookies) {
        if ("JSESSIONID".equals(cookie.getName())) {
            jsessionId = cookie.getValue();
            break;
        }
    }
}

// ID do Tomcat nhận diện có thể đến từ cookie hoặc URL rewriting.
String requestedId = request.getRequestedSessionId();
boolean fromCookie = request.isRequestedSessionIdFromCookie();
boolean valid = request.isRequestedSessionIdValid();

// Đây mới là đối tượng session trên server.
HttpSession session = request.getSession(false);
```

Đọc cookie chỉ cho bạn một chuỗi ID. Servlet không có API chuẩn `getSession(jsessionId)` để lấy session theo ID tùy ý. Tomcat thực hiện tra cứu cho request hiện tại; ứng dụng lấy kết quả qua `getSession(false)`.

Trong code đăng nhập thông thường, không cần đọc cookie thủ công. Kiểm tra session và `userId` như phần 4 là đủ. Không ghi JSESSIONID đầy đủ vào log, URL hoặc thông báo lỗi.

## 6. Đăng xuất

Thêm nhánh sau vào chuỗi xử lý action trong `UserController.doPost()`, trước đoạn `forward()` chung:

```java
else if ("logout".equals(action)) {
    HttpSession session = request.getSession(false);
    if (session != null) {
        session.invalidate();
    }

    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
}
```

Sau `invalidate()`, ID cũ không còn truy cập được session vừa hủy trên server, kể cả khi cookie cũ vẫn còn ở browser. Nếu trang tiếp theo tạo session mới, session mới chưa có `userId` nên người dùng vẫn chưa đăng nhập.

## 7. Các giới hạn và lưu ý bảo mật

- `userId` trong session nằm trên server. Không lấy cookie `userId` hoặc tham số request làm bằng chứng danh tính.
- Nếu bị đánh cắp, JSESSIONID còn hiệu lực có thể bị dùng để chiếm phiên. Khi triển khai, dùng HTTPS, cookie `Secure`, `HttpOnly`, cấu hình `SameSite` phù hợp và chống XSS. Các request thay đổi dữ liệu cũng cần bảo vệ CSRF; `HttpOnly` không ngăn CSRF.
- Session timeout là thời gian không hoạt động, không phải giới hạn cố định kể từ lúc đăng nhập. Đóng browser cũng không bảo đảm session trên server bị hủy ngay.
- Đăng nhập khác với phân quyền: khi xem đơn hàng, phải kiểm tra đơn hàng thuộc userId trong session; trang admin phải kiểm tra quyền admin.
- DAO hiện xác thực bằng cách so sánh trực tiếp password trong truy vấn. Đây là hạn chế riêng của code hiện tại. Khi triển khai thực tế, cần lưu bản băm mật khẩu chuyên dụng như Argon2id hoặc bcrypt và xác minh bằng thư viện phù hợp.

Tài liệu này cung cấp ví dụ để áp dụng; chưa thay đổi các file Java của dự án.
