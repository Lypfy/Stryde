# Phong cách viết chức năng User trong Stryde

Dùng tài liệu này khi thêm hoặc sửa chức năng Jakarta Servlet trong Stryde. Đọc các lớp của luồng User trước khi viết và giữ đúng hợp đồng giữa servlet, JSP, service và DAO.

## Các lớp tham chiếu

| Lớp | Trách nhiệm |
| --- | --- |
| [User](../src/main/java/stryde/model/User.java) | Entity JPA chứa thuộc tính, quan hệ và trạng thái mặc định của tài khoản. |
| [UserController](../src/main/java/stryde/controller/UserController.java) | Điều hướng theo `action`, đọc request, kiểm tra session và quyền, gọi service rồi forward hoặc redirect. |
| [UserService](../src/main/java/stryde/service/UserService.java) | Chuẩn hóa dữ liệu, kiểm tra nghiệp vụ và gọi DAO. Trả kết quả để controller chọn thông báo. |
| [UserDAO](../src/main/java/stryde/dao/UserDAO.java) | Truy vấn JPA, quản lý `EntityManager` và transaction. |
| [UpdateProfileResult](../src/main/java/stryde/enums/user/UpdateProfileResult.java) | Ví dụ enum kết quả theo nghiệp vụ. Enum dùng chung như `UserRole` nằm trong `stryde.enums`. |

Các helper dùng chung nằm trong `stryde.util`. Tái sử dụng `DBUtil` khi mở `EntityManager`.

## UserController

- Đặt servlet trong `stryde.controller`, dùng `@WebServlet("/user")`. Với tài nguyên mới, dùng một đường dẫn tương ứng như `@WebServlet("/ten-resource")`.
- Khai báo service trực tiếp ở đầu lớp theo mẫu `private final UserService userService = new UserService();`.
- Trong `doPost`, đặt `request.setCharacterEncoding("UTF-8");` làm câu lệnh đầu tiên. Trong cả `doGet` và `doPost`, đọc `action` bằng `request.getParameter("action")`, dùng `"join"` khi giá trị là `null` và đặt `url` mặc định là `"/home.jsp"`.
- Dùng chuỗi `if (action.equals("..."))` và `else if (action.equals("..."))`. Khai báo `url` trong phương thức vì lệnh forward cuối hàm cần dùng nó. Khai báo `message` và các biến chỉ dùng cho một action bên trong nhánh tương ứng.
- Với action yêu cầu đăng nhập, lấy `HttpSession session = request.getSession(false);` rồi kiểm tra `session == null || session.getAttribute("userId") == null`. Lấy `userId` kiểu `Long` từ session. Action hồ sơ đưa khách về `/login.jsp`. Action quản trị dùng đích `/home.jsp` như `getListUsers`.
- Với action quản trị, sau khi kiểm tra session, gọi `userService.isAdmin(userId)`. Nếu kết quả là `false`, redirect về `/home.jsp` và `return` trước khi truy vấn dữ liệu hoặc thay đổi trạng thái.
- Dùng GET để tải danh sách hay mở biểu mẫu. Dùng POST cho các thao tác ghi như `updateProfile`, `lockAccount` và `unlockAccount`.
- Khi service trả enum, dùng `switch (result)` để chọn thông báo và hướng xử lý. Khi thao tác ghi thành công, lưu thông báo vào session, gọi `response.sendRedirect(request.getContextPath() + "...")` rồi `return`. Đây là luồng POST–Redirect–GET, giúp tránh gửi lại form khi tải lại trang.
- Trong GET sau redirect, chuyển thông báo sang request bằng `request.setAttribute(...)` rồi xóa khóa đó bằng `session.removeAttribute(...)`. Ví dụ luồng khóa tài khoản dùng `accountMessage`.
- Khi cần hiện lại form, truyền thông báo và các giá trị người dùng đã nhập bằng request attribute. Gán đường dẫn JSP cho `url` rồi dùng `request.getRequestDispatcher(url).forward(request, response);` ở cuối phương thức.
- Dùng `request.getContextPath()` khi redirect. Dùng đường dẫn JSP bắt đầu bằng `/` khi forward nội bộ.

Trong JSP, tên trường `action` phải khớp chuỗi ở servlet. Tên thuộc tính mà JSP đọc, chẳng hạn `${requestScope.message}`, phải khớp tên controller đặt. Dùng `<c:out>` khi hiển thị dữ liệu người dùng.

## UserService

- Đặt service trong `stryde.service` và khởi tạo DAO ở đầu lớp theo mẫu `private final UserDAO userDAO = new UserDAO();`. Giữ API của service độc lập với HTTP để controller và test gọi được cùng một luồng nghiệp vụ.
- Kiểm tra đối tượng tồn tại và trạng thái tài khoản trước khi ghi. `isAdmin(Long userId)` xác nhận tài khoản tồn tại, đang hoạt động và có vai trò admin. Luồng khóa hoặc mở khóa còn kiểm tra ID mục tiêu và trạng thái hiện tại.
- Chuẩn hóa và kiểm tra dữ liệu ở service trước khi gọi DAO. Ví dụ `updateProfile` xử lý họ tên và số điện thoại rồi trả `UpdateProfileResult`.
- Dùng enum ở `stryde.enums.<nghiep-vu>` khi có nhiều kết quả mà controller phải xử lý riêng. Ví dụ `SUCCESS`, `FULLNAME_INVALID`, `PHONE_INVALID`, `USER_NOT_FOUND` và `FAILED`. Với phương thức đọc đơn giản, `getListUsers()` minh họa cách trả trực tiếp `List<User>`.

## UserDAO

- Đặt DAO trong `stryde.dao`. Mở `EntityManager` cho từng thao tác bằng `DBUtil.getEmFactory().createEntityManager()` và đóng bằng `finally`.
- Dùng JPQL theo tên entity và tên thuộc tính Java. Truyền giá trị qua tham số như `:userId` và `setParameter("userId", userId)`. Dùng `TypedQuery<User>` cho truy vấn trả về User.
- Truy vấn đọc dùng `getResultList()` hoặc `getSingleResult()` tùy hợp đồng của phương thức. Giữ riêng hai trường hợp danh sách rỗng và lỗi truy vấn để controller hiển thị đúng.
- Khi ghi, lấy `EntityTransaction`, gọi `begin()`, thực hiện thay đổi và gọi `commit()`. Nếu có lỗi và transaction còn hoạt động, gọi `rollback()`. Với `executeUpdate()`, kiểm tra số dòng bị ảnh hưởng trước khi báo thành công. Xem `UserDAO.updateProfile()` để tham chiếu.

## User model

- Đặt entity trong `stryde.model`. `User` dùng `@Entity`, `@Table(name = "users")`, Lombok `@Getter` và `@Setter`, cùng khóa chính `Long userId` tạo bằng `GenerationType.IDENTITY`.
- Giữ constructor không tham số cho JPA. Khai báo giá trị mặc định cùng thuộc tính, chẳng hạn `role = USER` và `active = true`. Đặt ánh xạ JPA của các quan hệ ngay trên trường tương ứng.
- Dùng phương thức ngắn cho thông tin suy ra từ entity, như `isAdmin()` kiểm tra vai trò. Việc kiểm tra cả vai trò và trạng thái tài khoản do `UserService.isAdmin(userId)` đảm nhiệm.

## Format Java

- Thụt lề bốn dấu cách. Đặt `{` cùng dòng với khai báo phương thức, `if` và `try`. Đặt `else if`, `else`, `catch` và `finally` ở dòng kế tiếp sau `}`.
- Dùng tên theo nghiệp vụ như `userId`, `targetUserId` và `accountMessage`. Viết comment ngắn bằng tiếng Việt ở các chỗ cần giải thích quy tắc nghiệp vụ.
- Dùng một ngôn ngữ nhất quán cho thông báo của một chức năng. Các nhánh cập nhật hồ sơ dùng tiếng Anh. Giữ chi tiết lỗi kỹ thuật trong log và hiển thị thông báo dễ hiểu trên JSP.

## Luồng mẫu để đối chiếu

| Chức năng | Action | Luồng |
| --- | --- | --- |
| Xem hồ sơ | GET `profile` | Kiểm tra phiên, nạp tài khoản, đưa `profile` vào request, forward `/user.jsp`. |
| Lưu hồ sơ | POST `updateProfile` | Gọi service, đọc `UpdateProfileResult`. Thành công redirect sang GET `profile`. Lỗi dữ liệu giữ lại giá trị form và forward `/user.jsp`. |
| Xem danh sách người dùng | GET `getListUsers` | Kiểm tra phiên và quyền admin, nạp `users`, đọc `accountMessage`, forward `/admin/user-manage.jsp`. |
| Khóa hoặc mở khóa | POST `lockAccount` hoặc `unlockAccount` | Lấy ID admin từ session, đọc ID mục tiêu từ form, gọi service rồi redirect sang GET `getListUsers` kèm thông báo một lần. |
