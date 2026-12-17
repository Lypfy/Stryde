# Chức năng Entity

Danh sách chức năng đề xuất cho dự án Stryde, phân theo Admin và Customer. Đây là phạm vi cần phát triển, không phải danh sách chức năng đã hoàn thành.

## 1. User — Tài khoản

### Admin

- Xem danh sách tài khoản: Tìm kiếm và phân trang tài khoản khách hàng.
- Xem chi tiết tài khoản: Xem hồ sơ và lịch sử đơn hàng của khách hàng.
- Khóa/mở khóa tài khoản: Kiểm soát tài khoản được phép đăng nhập.
- Quản lý quyền: Cấp hoặc thu hồi quyền quản trị theo quyền được cho phép.

### Customer

- Đăng ký: Tạo tài khoản bằng thông tin cá nhân và email chưa được sử dụng.
- Đăng nhập: Xác thực tài khoản và tạo phiên đăng nhập.
- Đăng xuất: Kết thúc phiên đăng nhập hiện tại.
- Xem hồ sơ: Xem thông tin tài khoản cá nhân.
- Cập nhật hồ sơ: Sửa họ tên và số điện thoại của mình.
- Đổi mật khẩu: Đặt mật khẩu mới sau khi xác nhận mật khẩu hiện tại.
- Quên mật khẩu (mở rộng): Đặt lại mật khẩu qua liên kết xác thực có thời hạn.

## 2. Address — Địa chỉ

### Admin

- Xem địa chỉ giao hàng của đơn: Xem thông tin nhận hàng phục vụ xử lý đơn hàng.

### Customer

- Xem danh sách địa chỉ: Xem các địa chỉ đã lưu trong tài khoản.
- Thêm địa chỉ: Lưu địa chỉ cùng tên và số điện thoại người nhận.
- Sửa địa chỉ: Cập nhật địa chỉ thuộc tài khoản của mình.
- Xóa địa chỉ: Xóa địa chỉ không còn sử dụng khỏi sổ địa chỉ.
- Đặt địa chỉ mặc định: Chọn một địa chỉ được ưu tiên khi đặt hàng.
- Chọn địa chỉ nhận hàng: Sử dụng địa chỉ đã lưu khi checkout.

## 3. Brand — Thương hiệu

### Admin

- Xem danh sách thương hiệu: Tra cứu các thương hiệu đang quản lý.
- Thêm thương hiệu: Tạo thương hiệu với tên và logo.
- Sửa thương hiệu: Cập nhật tên và logo thương hiệu.
- Ngừng sử dụng thương hiệu: Ẩn thương hiệu khỏi lựa chọn kinh doanh mới.
- Xóa thương hiệu: Xóa thương hiệu chưa có sản phẩm liên quan.

### Customer

- Xem thương hiệu: Xem tên và logo thương hiệu của sản phẩm.
- Lọc theo thương hiệu: Xem sản phẩm thuộc các thương hiệu được chọn.

## 4. Category — Danh mục

### Admin

- Xem danh sách danh mục: Tra cứu các nhóm sản phẩm.
- Thêm danh mục: Tạo danh mục với tên và mô tả.
- Sửa danh mục: Cập nhật thông tin danh mục.
- Gán sản phẩm vào danh mục: Thêm hoặc bỏ liên kết giữa sản phẩm và danh mục.
- Ngừng sử dụng danh mục: Ẩn danh mục không còn kinh doanh.
- Xóa danh mục: Xóa danh mục khi không còn liên kết sản phẩm.

### Customer

- Xem danh mục: Xem các nhóm sản phẩm trên website.
- Lọc theo danh mục: Xem sản phẩm thuộc danh mục được chọn.

## 5. Color — Màu sắc

### Admin

- Xem danh sách màu: Tra cứu các màu dùng cho biến thể sản phẩm.
- Thêm màu: Tạo màu với tên và mã màu hợp lệ.
- Sửa màu: Cập nhật tên và mã màu.
- Ngừng sử dụng màu: Không cho chọn màu này khi tạo biến thể mới.
- Xóa màu: Xóa màu chưa được biến thể nào sử dụng.

### Customer

- Xem màu sản phẩm: Xem các màu có trong sản phẩm.
- Chọn màu: Chọn màu để xác định biến thể muốn mua.
- Lọc theo màu (mở rộng): Tìm sản phẩm theo màu mong muốn.

## 6. Size — Kích cỡ

### Admin

- Xem danh sách size: Tra cứu các kích cỡ giày đang quản lý.
- Thêm size: Tạo kích cỡ mới và kiểm tra trùng giá trị.
- Sửa size: Cập nhật giá trị kích cỡ.
- Ngừng sử dụng size: Không cho chọn size này khi tạo biến thể mới.
- Xóa size: Xóa size chưa được biến thể nào sử dụng.

### Customer

- Xem size sản phẩm: Xem các kích cỡ có trong sản phẩm.
- Chọn size: Chọn kích cỡ tương ứng với màu muốn mua.
- Xem tình trạng còn hàng: Biết size đã chọn còn hàng hay đã hết.

## 7. Product — Sản phẩm

### Admin

- Xem danh sách sản phẩm: Tìm kiếm, lọc và phân trang sản phẩm.
- Thêm sản phẩm: Nhập tên, mô tả, giá cơ bản, thương hiệu và danh mục.
- Sửa sản phẩm: Cập nhật thông tin và các liên kết danh mục, thương hiệu.
- Ẩn/hiện sản phẩm: Kiểm soát sản phẩm được hiển thị và bán trên website.
- Xóa sản phẩm: Chỉ xóa khi không ảnh hưởng dữ liệu liên quan và lịch sử mua hàng.

### Customer

- Xem danh sách sản phẩm: Duyệt sản phẩm đang được bán.
- Xem chi tiết sản phẩm: Xem mô tả, giá, ảnh và các biến thể.
- Tìm kiếm sản phẩm: Tìm sản phẩm theo tên.
- Lọc sản phẩm: Kết hợp danh mục, thương hiệu và khoảng giá.
- Sắp xếp sản phẩm: Sắp theo giá hoặc thời gian tạo.
- Chuyển trang: Duyệt danh sách sản phẩm theo từng trang.

## 8. ProductVariant — Biến thể sản phẩm

### Admin

- Xem danh sách biến thể: Xem các tổ hợp màu và size của một sản phẩm.
- Thêm biến thể: Tạo tổ hợp sản phẩm, màu và size chưa tồn tại.
- Sửa biến thể: Cập nhật phụ thu giá và thông tin biến thể.
- Cập nhật tồn kho: Điều chỉnh số lượng hàng của từng biến thể.
- Bật/tắt bán biến thể: Kiểm soát biến thể được phép mua.
- Xóa biến thể: Chỉ xóa biến thể chưa phát sinh dữ liệu liên quan.

### Customer

- Chọn biến thể: Xác định đôi giày bằng tổ hợp màu và size.
- Xem giá biến thể: Xem giá cơ bản cộng phần điều chỉnh của biến thể.
- Xem tồn hàng: Biết biến thể còn hàng hay hết hàng.
- Thêm biến thể vào giỏ: Chọn số lượng và thêm đúng biến thể muốn mua.

## 9. ProductImage — Hình ảnh sản phẩm

### Admin

- Thêm ảnh: Gán URL hình ảnh cho biến thể sản phẩm.
- Thay ảnh: Cập nhật hình ảnh của biến thể.
- Xóa ảnh: Bỏ hình ảnh không còn sử dụng.
- Upload ảnh (mở rộng): Tải ảnh lên với kiểm tra loại và kích thước file.
- Quản lý bộ ảnh (mở rộng): Thêm nhiều ảnh và chọn ảnh đại diện sau khi mở rộng quan hệ dữ liệu.

### Customer

- Xem ảnh sản phẩm: Xem hình ảnh trong danh sách và trang chi tiết.
- Xem ảnh theo biến thể: Xem ảnh tương ứng với biến thể được chọn.
- Xem bộ ảnh (mở rộng): Chuyển giữa nhiều ảnh của sản phẩm.

## 10. Cart — Giỏ hàng

### Admin

- Không có chức năng quản lý trực tiếp: Giỏ hàng do khách hàng sở hữu và thao tác.

### Customer

- Xem giỏ hàng: Xem sản phẩm, biến thể, số lượng và giá hiện tại.
- Thêm hàng: Thêm biến thể vào giỏ, gộp số lượng nếu đã có.
- Cập nhật số lượng: Tăng, giảm hoặc nhập số lượng trong giới hạn tồn kho.
- Xóa sản phẩm khỏi giỏ: Bỏ một dòng hàng khỏi giỏ.
- Xóa toàn bộ giỏ: Bỏ tất cả dòng hàng trong giỏ của mình.
- Xem tổng tiền: Xem tiền hàng và số tiền dự kiến thanh toán.
- Chuyển sang đặt hàng: Bắt đầu checkout từ giỏ hiện tại.

## 11. LineItem — Dòng hàng

### Admin

- Xem dòng hàng trong đơn: Xem sản phẩm, màu, size, số lượng và đơn giá đã chốt.
- Xem thành tiền: Xem tổng tiền của từng dòng phục vụ xử lý đơn.

### Customer

- Xem dòng hàng trong giỏ: Xem thông tin và thành tiền của từng biến thể.
- Đổi số lượng dòng giỏ: Cập nhật số lượng thông qua chức năng giỏ hàng.
- Xóa dòng giỏ: Loại bỏ một biến thể khỏi giỏ hàng.
- Xem dòng hàng trong đơn: Xem thông tin và đơn giá được lưu tại thời điểm đặt.

## 12. Order — Đơn hàng

### Admin

- Xem danh sách đơn: Tìm kiếm, lọc trạng thái và phân trang đơn hàng.
- Xem chi tiết đơn: Xem người nhận, địa chỉ, dòng hàng và các khoản tiền.
- Xác nhận đơn: Chuyển đơn chờ xử lý sang đã xác nhận.
- Cập nhật giao hàng: Chuyển đơn đã xác nhận sang đang giao.
- Hoàn tất đơn: Ghi nhận đơn đã giao thành công.
- Hủy đơn hợp lệ: Hủy đơn chưa giao theo quy tắc và hoàn tồn kho, lượt mã giảm giá đúng một lần.

### Customer

- Đặt hàng: Tạo đơn từ giỏ với địa chỉ nhận hàng và phương thức thanh toán.
- Nhập ghi chú: Gửi yêu cầu bổ sung kèm đơn hàng.
- Xem lịch sử đơn: Xem và phân trang các đơn thuộc tài khoản của mình.
- Xem chi tiết đơn: Xem thông tin nhận hàng, sản phẩm và tổng tiền đã chốt.
- Theo dõi trạng thái: Xem tiến độ xử lý đơn hàng.
- Hủy đơn chờ xử lý: Hủy đơn của mình khi đơn còn ở trạng thái PENDING.

## 13. Payment — Thanh toán

### Admin

- Xem thông tin thanh toán: Xem phương thức, số tiền và trạng thái thanh toán của đơn.
- Xác nhận thu tiền COD: Ghi nhận tiền đã thu khi giao hàng.
- Xác nhận chuyển khoản: Đối soát và ghi nhận khoản thanh toán chuyển khoản thủ công.
- Tra cứu thời điểm thanh toán: Xem thời điểm đơn được ghi nhận đã trả tiền.

### Customer

- Chọn phương thức thanh toán: Chọn COD hoặc chuyển khoản khi phương thức đó được hỗ trợ.
- Xem số tiền thanh toán: Kiểm tra số tiền phải trả trước khi xác nhận đơn.
- Xem hướng dẫn chuyển khoản: Xem thông tin nhận tiền và nội dung chuyển khoản.
- Xem trạng thái thanh toán: Biết đơn chưa thanh toán hay đã được xác nhận thanh toán.

## 14. Coupon — Mã giảm giá

### Admin

- Xem danh sách mã: Tra cứu các mã giảm giá đang quản lý.
- Tạo mã giảm giá: Tạo mã giảm theo phần trăm hoặc số tiền cố định.
- Sửa mã giảm giá: Cập nhật điều kiện cho các lần sử dụng tiếp theo.
- Thiết lập thời hạn: Quy định thời gian bắt đầu và hết hạn của mã.
- Thiết lập lượt dùng: Giới hạn tổng số lượt sử dụng mã.
- Thiết lập mức đơn tối thiểu: Quy định giá trị tiền hàng tối thiểu để áp mã.
- Thiết lập mức giảm tối đa: Giới hạn số tiền giảm đối với mã phần trăm.
- Bật/tắt mã: Cho phép hoặc ngừng áp dụng mã.

### Customer

- Áp dụng mã: Nhập mã vào giỏ hoặc checkout để kiểm tra ưu đãi.
- Xem kết quả áp mã: Nhận thông báo mã hợp lệ hoặc lý do bị từ chối.
- Xem số tiền giảm: Kiểm tra tiền giảm và tổng tiền sau ưu đãi.
- Bỏ mã giảm giá: Hủy mã đang áp dụng trước khi đặt hàng.

## Ghi chú phạm vi

- Đề xuất làm trước: Đăng nhập, xem sản phẩm, giỏ hàng, địa chỉ, đặt hàng COD và quản trị đơn hàng.
- Chuyển khoản thủ công và coupon triển khai sau khi luồng đặt hàng cơ bản hoạt động.
- Customer thao tác địa chỉ, giỏ và đơn thuộc tài khoản của mình; khách chưa đăng nhập có thể xem và tìm sản phẩm.
- LineItem, ProductVariant, ProductImage và Payment có thể được quản lý trong màn hình giỏ, sản phẩm hoặc đơn hàng; không cần mỗi entity một màn hình CRUD riêng.
- Những chức năng cần thêm trường dữ liệu hoặc sửa quan hệ entity được phân tích trong [kế hoạch theo entity](superpowers/plans/2026-12-16-entity-roadmap.md).
