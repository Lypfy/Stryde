# Khóa bản ghi user khi cập nhật địa chỉ

## Dòng code này làm gì?

```java
User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
```

- `User.class`: entity cần tìm, ánh xạ đến bảng `users`.
- `userId`: giá trị khóa chính của bản ghi cần tìm.
- `LockModeType.PESSIMISTIC_WRITE`: yêu cầu khóa bản ghi để xử lý cập nhật trong transaction.

Ví dụ `userId = 7` thì bản ghi được khóa là dòng trong bảng `users` có `userId = 7`. Không phải khóa toàn bộ bảng `users` hay tự động khóa toàn bộ địa chỉ của user đó.

Nếu tìm thấy, `find()` trả về đối tượng `User`; nếu không tìm thấy, trả về `null`. Yêu cầu khóa cũng có thể phát sinh exception, chẳng hạn khi hết thời gian chờ khóa.

## Tại sao chức năng địa chỉ cần khóa dòng user?

Hai request của cùng tài khoản có thể chạy đồng thời. Ví dụ người dùng mở hai tab và đặt hai địa chỉ khác nhau làm mặc định. Nếu không có cách phối hợp, các thao tác đọc và cập nhật có thể xen kẽ, làm sai trạng thái địa chỉ mặc định.

Trong `AddressDAO`, các thao tác thêm, sửa, xóa và đặt mặc định đều khóa dòng user trước khi đọc danh sách và cập nhật địa chỉ. Dòng user đóng vai trò là điểm xếp hàng chung của các thao tác này.

Chọn dòng user cũng xử lý được trường hợp thêm địa chỉ đầu tiên: lúc đó chưa có bản ghi địa chỉ nào để khóa, nhưng đã có bản ghi user.

## Vì sao khóa bảng users lại phối hợp được thao tác trên bảng addresses?

Không phải khóa bảng `users`, mà là khóa một dòng user cụ thể. Nó không tự ngăn mọi thao tác sửa bảng `addresses`.

Cơ chế này có tác dụng vì mọi đoạn code ghi địa chỉ trong luồng này đều tuân theo cùng thứ tự:

1. Bắt đầu transaction.
2. Xin khóa dòng user.
3. Sau khi lấy được khóa, mới đọc và sửa địa chỉ.
4. Commit hoặc rollback để kết thúc transaction và nhả khóa.

Ví dụ hai request cùng thuộc `userId = 7`:

```text
Request A                         Request B
Lấy được khóa dòng user 7          Xin khóa dòng user 7 → chờ
Đọc và cập nhật địa chỉ
Commit → nhả khóa
                                  Lấy được khóa
                                  Đọc dữ liệu đã cập nhật rồi xử lý
                                  Commit → nhả khóa
```

Ví dụ code rút gọn khi xử lý thành công:

```java
trans.begin();

User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);

// Chỉ đọc và cập nhật địa chỉ sau khi đã lấy được khóa.
List<Address> addresses = getAddresses(em, userId);

// Xử lý cập nhật địa chỉ...

trans.commit();
```

Trong code đầy đủ cần kiểm tra user có tồn tại, bắt `Exception`, rollback khi transaction còn hoạt động và đóng `EntityManager` trong `finally`.

## Giới hạn cần nhớ

- Đoạn code khác bỏ qua bước khóa user vẫn có thể sửa địa chỉ; vì vậy các luồng ghi địa chỉ phải dùng chung quy tắc.
- User khác có dòng khóa khác, nên không phải chờ cùng khóa user này. Các loại tranh chấp khác trong database vẫn có thể xảy ra.
- Khóa được giữ đến khi transaction commit hoặc rollback, không phải chỉ đến khi `find()` chạy xong.
- Với mức cô lập `READ COMMITTED` của PostgreSQL, câu truy vấn địa chỉ chạy sau khi lấy được khóa sẽ đọc dữ liệu đã commit trước câu truy vấn đó. Nếu thay đổi mức cô lập, cần xem lại hành vi đọc và xử lý xung đột transaction.
- Không giữ transaction mở trong lúc chờ người dùng nhập form hoặc gọi dịch vụ bên ngoài.

Nếu chỉ cần tìm user thông thường, không yêu cầu khóa, dùng:

```java
User user = em.find(User.class, userId);
```
