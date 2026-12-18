# Kiểm tra người dùng đã đăng nhập

Trong project Stryde, sau khi đăng nhập thành công, `UserController` lưu ID người dùng vào session:

```java
HttpSession session = request.getSession();
request.changeSessionId();
session.setAttribute("userId", user.getUserId());
```

Vì vậy, kiểm tra đăng nhập bằng cách kiểm tra `userId` trong session.

## 1. Kiểm tra trong JSP

Dùng để hiển thị nội dung khác nhau cho người đã đăng nhập và chưa đăng nhập.

Thêm khai báo này ở đầu trang nếu chưa có:

```jsp
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
```

Sau đó dùng:

```jsp
<c:choose>
    <c:when test="${not empty sessionScope.userId}">
        <p>Bạn đã đăng nhập.</p>
    </c:when>

    <c:otherwise>
        <a href="${pageContext.request.contextPath}/login.jsp">Đăng nhập</a>
    </c:otherwise>
</c:choose>
```

- Có `userId`: hiển thị nội dung cho người đã đăng nhập.
- Không có `userId`: hiển thị link đăng nhập.

Ví dụ áp dụng: menu tài khoản trong `header.jsp`.

## 2. Kiểm tra trong controller

Đặt đoạn này ở đầu `doGet()` hoặc `doPost()` của chức năng yêu cầu đăng nhập, trước khi lấy hoặc cập nhật dữ liệu:

```java
HttpSession session = request.getSession(false);

if (session == null || session.getAttribute("userId") == null) {
    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
}

Long userId = (Long) session.getAttribute("userId");

// Dùng userId để lấy dữ liệu của người đang đăng nhập.
```

Nếu controller chưa import các lớp này, thêm:

```java
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
```

Hàm chứa đoạn code trên cần khai báo `throws IOException`, như các hàm controller hiện tại.

Giải thích:

- `getSession(false)`: lấy session hiện có, không tạo session mới.
- `session == null`: không có session hợp lệ.
- `session.getAttribute("userId") == null`: session chưa chứa thông tin đăng nhập.
- `sendRedirect(...)`: chuyển người dùng đến trang đăng nhập.
- `return`: dừng xử lý, không chạy tiếp phần dữ liệu cần đăng nhập.

Nếu một controller xử lý nhiều action công khai và riêng tư, chỉ đặt kiểm tra ở các action cần đăng nhập. Không chặn action đăng nhập, đăng ký hoặc quên mật khẩu.

## 3. Lưu và đọc cùng kiểu dữ liệu

Trong model `User`, `userId` có kiểu `Long`. Lưu trực tiếp:

```java
session.setAttribute("userId", user.getUserId());
```

Khi đọc cũng dùng `Long`:

```java
Long userId = (Long) session.getAttribute("userId");
```

Không chuyển thành `String` khi lưu nếu chỗ đọc đang ép kiểu về `Long`.

## 4. Các điểm cần nhớ

- Có session chưa có nghĩa là đã đăng nhập. Người dùng có thể có session khi mở trang JSP hoặc yêu cầu OTP.
- JSP thay đổi giao diện; controller phải kiểm tra đăng nhập trước khi xử lý chức năng riêng tư.
- Lấy ID người đang thao tác từ session, không tin `userId` do form gửi lên.
- Với giỏ hàng, đơn hàng hoặc thông tin cá nhân, cần kiểm tra dữ liệu thuộc người dùng đó trước khi cập nhật.
- Khi triển khai đăng xuất, gọi `session.invalidate()` để hủy session.

## 5. Tự kiểm tra

1. Mở cửa sổ ẩn danh, truy cập chức năng yêu cầu đăng nhập: phải chuyển đến `login.jsp`.
2. Đăng nhập thành công: header hiển thị menu tài khoản.
3. Truy cập lại chức năng: controller lấy được `userId` từ session.
4. Sau khi chức năng đăng xuất được triển khai, đăng xuất rồi truy cập lại: phải yêu cầu đăng nhập.
