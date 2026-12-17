# Stryde — Kế hoạch chức năng theo entity

Ngày khảo sát: 16/12/2026. Đây là roadmap đề xuất dựa trên source hiện tại, chưa phải đặc tả đã chốt hoặc kế hoạch triển khai chi tiết từng bước. Chưa thay đổi source ứng dụng, chưa chạy build hoặc kết nối database.

## 1. Mục tiêu và phạm vi đề xuất

Hoàn thành website bán giày có hai vai trò USER và ADMIN, từ xem sản phẩm đến đặt hàng và xử lý đơn. Giữ Java 21, Servlet 6, JSP/JSTL, JPA/EclipseLink, PostgreSQL và cấu trúc Controller → Service → DAO đang có.

Ưu tiên hoàn thành từng luồng có thể demo từ giao diện đến database. Làm COD trước; chuyển khoản xác nhận thủ công và coupon sau khi đặt hàng hoạt động. Quên mật khẩu, ghi nhớ đăng nhập, cổng thanh toán và thống kê nâng cao là phần mở rộng.

Hai hướng khả thi: hoàn thành CRUD của mọi entity trước, hoặc làm theo luồng nghiệp vụ. Đề xuất hướng thứ hai vì sớm kiểm chứng được quan hệ dữ liệu, giỏ hàng và checkout. Những bảng danh mục nhỏ vẫn có thể dùng dữ liệu seed trước khi có trang quản trị.

## 2. Hiện trạng đọc được từ source

- Có 14 entity: User, Address, Brand, Category, Color, Size, Product, ProductVariant, ProductImage, Cart, LineItem, Order, Payment, Coupon.
- User có Controller, Service và DAO; đăng ký và đăng nhập còn dang dở.
- CartController và CartService đang được comment toàn bộ; chưa có CartDAO.
- Các entity còn lại chưa có DAO/Service/Controller trong source khảo sát.
- Trang danh sách, chi tiết sản phẩm và giỏ hàng chủ yếu dùng dữ liệu mẫu. Một số form đã có action nhưng chưa có servlet tương ứng.
- Có bản giao diện trùng giữa webapp và webapp/view; cần chọn một bộ làm bản chính.
- Không tìm thấy source test trong src/test. README chỉ có tên dự án.
- UserController và UserService có thay đổi local khi khảo sát; cần giữ lại công việc đang viết.

## 3. Các vấn đề cần giải quyết trước

- UserController: switch xử lý LoginResult chưa hoàn chỉnh; import RegisterResult không có class tương ứng trong source hiện tại.
- UserService.validate: điều kiện kiểm tra null của password/phone dùng && khiến vừa có nguy cơ NullPointerException vừa bỏ qua dữ liệu sai. Kiểm tra bắt buộc/null trước rồi kiểm tra độ dài/định dạng.
- UserDAO.login đang so sánh mật khẩu trực tiếp trong truy vấn. Chuyển sang tìm user theo email và kiểm tra password hash bằng thư viện phù hợp; không tự thiết kế thuật toán hash.
- login.html gửi đến /login nhưng servlet hiện khai báo /user. web.xml trỏ welcome file đến register.html đã bị xóa ở thư mục gốc. Chuẩn hóa route và JSP hiển thị lỗi.
- Thêm @Enumerated(EnumType.STRING) cho User.role, Order.status, Payment.paymentMethod và Coupon.CouponDiscountType; nếu DB đã có dữ liệu ordinal thì cần migration tương ứng.
- LineItem.productVariant phải là ManyToOne, bỏ unique toàn cục của variantId; ProductVariant đổi quan hệ ngược thành danh sách hoặc bỏ nếu không cần.
- ProductVariant chưa có tồn kho. Bổ sung stockQuantity, trạng thái hoạt động, ràng buộc duy nhất product/color/size; SKU là phần đề xuất thêm.
- Order thiếu ngày đặt, các khoản tiền và bản chụp thông tin nhận hàng. LineItem thiếu đơn giá tại thời điểm mua.
- Cart chưa có chủ sở hữu. Đề xuất MVP mỗi user có một cart, bắt buộc đăng nhập để mua; giỏ khách bằng session là mở rộng cần quyết định thêm.
- Coupon hiện thuộc một Order nhưng có quantity sử dụng. Đề xuất mỗi Order dùng tối đa một Coupon, một Coupon dùng cho nhiều Order; lưu mã và số tiền giảm tại Order.
- Rà soát CascadeType.ALL trên Brand/Color/Size/User: tránh xóa dây chuyền làm mất sản phẩm và lịch sử đơn. Ưu tiên ngừng hoạt động thay vì xóa bản ghi đã được dùng.
- Chuẩn hóa tên caterogryId, sizevalue, brands, CouponCode khi có kế hoạch migration; không đổi tên tùy tiện trên DB đã dùng.

## 4. Chức năng cho từng entity

### User

- Khách: đăng ký; đăng nhập; đăng xuất.
- Thành viên: xem/sửa hồ sơ; đổi mật khẩu có kiểm tra mật khẩu hiện tại.
- Admin: tìm kiếm/phân trang danh sách tài khoản; xem chi tiết; khóa/mở khóa. Thay đổi quyền là chức năng riêng cần giới hạn chặt.
- Quy tắc: email chuẩn hóa và unique trong DB; validate phía server; hash mật khẩu; session chỉ lưu thông tin cần thiết; đổi session ID sau đăng nhập; không cho client tự chọn role.
- Files: hoàn thiện UserController, UserService, UserDAO; tạo AuthFilter/AdminFilter, login.jsp, profile.jsp và màn hình admin tương ứng. Trạng thái khóa cần thêm field.
- Hoàn thành khi: đăng ký hợp lệ thành công; email trùng bị chặn kể cả ghi đồng thời; sai mật khẩu không tạo session; USER không truy cập được chức năng ADMIN.
- Sau MVP: quên mật khẩu bằng token hết hạn, ghi nhớ đăng nhập bằng token có thể thu hồi.

### Address

- Thành viên: danh sách địa chỉ; thêm/sửa/xóa; đặt mặc định; chọn khi checkout.
- Bổ sung tên và điện thoại người nhận; thống nhất các trường địa chỉ phù hợp phạm vi giao hàng.
- Quy tắc: chỉ chủ sở hữu được thao tác; tối đa một địa chỉ mặc định/user, cập nhật trong transaction; quy định lại mặc định khi xóa địa chỉ mặc định.
- Files: AddressDAO, AddressService, AddressController, addresses.jsp.
- Hoàn thành khi: người dùng khác không sửa được địa chỉ; sửa địa chỉ cá nhân không thay đổi địa chỉ đã lưu trong đơn cũ.

### Brand

- Khách: xem thương hiệu và lọc sản phẩm theo thương hiệu.
- Admin: danh sách, thêm/sửa tên và logo, ngừng hoạt động; xóa khi chưa có sản phẩm liên quan.
- Quy tắc: tên không rỗng; không cascade xóa sản phẩm khi xóa thương hiệu.
- Files: BrandDAO; quản trị qua CatalogAdminController/CatalogAdminService hoặc controller riêng khi đủ lớn.

### Category

- Khách: xem danh mục và lọc sản phẩm.
- Admin: thêm/sửa tên, mô tả; gán/bỏ danh mục của sản phẩm; ngừng hoạt động hoặc xóa khi không còn tham chiếu.
- Quy tắc: giữ quan hệ ManyToMany đang có; bỏ liên kết không được xóa Product.
- Files: CategoryDAO; dùng chung nhóm quản trị danh mục.
- Danh mục cha/con là mở rộng, chưa cần cho luồng mua hàng đầu tiên.

### Color

- Khách: chọn màu hợp lệ trên trang chi tiết; có thể bổ sung lọc theo màu.
- Admin: thêm/sửa tên, mã màu; ngừng sử dụng màu; không xóa màu đã được dùng tùy tiện.
- Quy tắc: hexCode đúng định dạng; kiểm tra trùng theo quy ước đã chọn.
- Files: ColorDAO; dùng chung nhóm quản trị danh mục.

### Size

- Khách: chọn size có trong biến thể và xem tình trạng còn hàng.
- Admin: thêm/sửa giá trị size; ngừng sử dụng; không xóa size đang được tham chiếu.
- Quy tắc: giá trị size không trùng; MVP dùng hệ size số nguyên đang có, chỉ đổi kiểu nếu yêu cầu size lẻ.
- Files: SizeDAO; dùng chung nhóm quản trị danh mục.

### Product

- Khách: danh sách; chi tiết; tìm theo tên; lọc kết hợp thương hiệu/danh mục/khoảng giá; sắp xếp; phân trang.
- Admin: tạo/sửa tên, mô tả, giá cơ bản, thương hiệu, danh mục; ẩn/hiện sản phẩm.
- Quy tắc: giá không âm; dữ liệu lọc/sắp xếp được kiểm tra; trang chi tiết xử lý ID không tồn tại. Thống nhất lọc/sắp giá theo giá cơ bản hay giá biến thể thấp nhất; đề xuất giá biến thể đang bán thấp nhất.
- Bổ sung active và createdAt nếu dùng hiển thị/ẩn và sắp xếp mới nhất. Tìm theo mã giày cần thêm mã sản phẩm hoặc SKU, vì model hiện chưa có.
- Files: ProductDAO, ProductService, ProductController, ProductAdminController; sửa product-branch.jsp; tạo product-details.jsp.
- Hoàn thành khi: tìm/lọc/sắp xếp/phân trang kết hợp đúng; danh sách và chi tiết lấy dữ liệu DB; sản phẩm ẩn không thể được thêm vào giỏ.

### ProductVariant

- Khách: chọn đúng tổ hợp màu/size; xem giá thực tế và tồn kho; gửi variantId khi thêm giỏ.
- Admin: thêm/sửa biến thể, phụ thu giá, tồn kho; bật/tắt bán; ngăn tổ hợp trùng.
- Quy tắc: giá bán = Product.basePrice + priceAdjustment, kết quả không âm; tồn kho không âm; kiểm tra tồn kho lại khi checkout; chống hai đơn cùng mua vượt tồn bằng khóa hoặc cập nhật có điều kiện trong transaction.
- Files: ProductVariantDAO; nghiệp vụ nằm trong ProductService và CheckoutService, quản trị chung màn hình sản phẩm.
- Hoàn thành khi: không chọn được tổ hợp không tồn tại; hai người mua sản phẩm cuối cùng không tạo tồn kho âm.

### ProductImage

- Khách: xem ảnh sản phẩm/biến thể và ảnh thay thế khi thiếu.
- Admin: thêm/thay/xóa URL ảnh; kiểm tra URL. Upload file là bước mở rộng có kiểm tra kích thước và loại file.
- Model hiện chỉ có một ảnh riêng cho mỗi variant. MVP có thể giữ giới hạn này; nếu cần gallery hoặc dùng chung ảnh giữa nhiều size thì đổi quan hệ trước khi triển khai gallery.
- Files: ProductImageDAO; quản lý qua ProductAdminController/ProductService; không cần controller công khai riêng cho bảng ảnh.

### Cart

- Thành viên: xem giỏ; thêm biến thể; đổi số lượng; xóa dòng; xóa toàn bộ; xem tổng tiền và số lượng trên header.
- Quy tắc: thêm lại cùng variant gộp số lượng; chỉ thao tác giỏ của mình; giá/tồn kho đọc lại phía server, không tin giá từ form; xử lý hàng ngừng bán.
- Files: CartDAO, hoàn thiện CartService/CartController, tạo cart.jsp từ giao diện hiện có.
- Hoàn thành khi: giỏ tồn tại sau đăng nhập lại; không sửa được giỏ người khác; số lượng sai hoặc vượt tồn bị từ chối; tổng tiền dùng BigDecimal.

### LineItem

- Dòng giỏ: lưu variant và số lượng; tính thành tiền theo giá hiện tại phía server.
- Dòng đơn: lưu bản chụp tên sản phẩm/SKU nếu có, màu, size, đơn giá và số lượng tại thời điểm đặt.
- Với MVP giữ một entity: mỗi dòng phải thuộc đúng một Cart hoặc một Order; checkout tạo dòng đơn mới từ dòng giỏ, không chia sẻ cùng một bản ghi.
- Quy tắc: quantity > 0; không cho khách sửa dòng đơn sau khi đặt; đổi giá sản phẩm không đổi tổng đơn cũ. Cân nhắc tách CartItem/OrderItem khi phát triển lâu dài.
- Không cần LineItemController công khai riêng; thao tác thông qua CartService/CheckoutService/OrderService.

### Order

- Thành viên: checkout từ giỏ; chọn địa chỉ/phương thức trả; nhập ghi chú; xem danh sách/chi tiết đơn của mình; hủy khi PENDING.
- Admin: tìm kiếm/phân trang/lọc đơn; xem chi tiết; xác nhận, giao hàng, hoàn tất, hủy theo quy tắc.
- Đề xuất trạng thái: PENDING → CONFIRMED → SHIPPING → DELIVERED; hủy từ PENDING hoặc CONFIRMED, nhánh CONFIRMED chỉ admin. Không hủy đơn đang giao theo luồng thông thường.
- Bổ sung createdAt, thông tin nhận hàng dạng snapshot, subtotal, discountAmount, shippingFee, totalAmount; tất cả tiền dùng BigDecimal.
- Checkout thực hiện trong một transaction: kiểm tra giỏ và chủ sở hữu, kiểm tra giá/tồn/coupon, tạo Order và dòng snapshot, trừ tồn/lượt coupon, tạo Payment, xóa dòng giỏ; lỗi thì rollback toàn bộ.
- Trừ tồn khi tạo đơn; hủy đơn hợp lệ hoàn tồn và lượt coupon đúng một lần. Chống gửi checkout lặp bằng token duy nhất hoặc cơ chế idempotency tương đương.
- Files: OrderDAO, OrderService, CheckoutService, OrderController, OrderAdminController, checkout.jsp, orders.jsp, order-details.jsp và trang admin.
- Hoàn thành khi: đặt đơn không mất giỏ nếu transaction lỗi; gửi lặp không tạo hai đơn; người khác không xem được đơn; không chuyển trạng thái ngược tùy ý.

### Payment

- Thành viên: chọn COD ở MVP; xem phương thức, số tiền và trạng thái thanh toán của đơn.
- Admin: ghi nhận đã thu tiền COD; với chuyển khoản thủ công, xác nhận đối soát trước khi ghi nhận đã trả.
- Bổ sung PaymentStatus tối thiểu UNPAID/PAID; paymentDate chỉ có khi đã thanh toán. Mở rộng trạng thái FAILED/REFUNDED khi có luồng tương ứng.
- Quy tắc: số tiền khớp totalAmount của Order; trạng thái thanh toán độc lập trạng thái giao hàng; không nhận số tiền/trạng thái từ client làm nguồn tin cậy.
- MVP giữ một Payment/Order; nhiều lần thử thanh toán cần thiết kế lịch sử giao dịch riêng khi tích hợp cổng thanh toán.
- Files: PaymentDAO, PaymentService; thao tác qua checkout và trang quản trị đơn, không cần CRUD xóa lịch sử thanh toán.

### Coupon

- Thành viên: nhập/bỏ mã ở giỏ hoặc checkout; xem lý do mã không hợp lệ và số tiền được giảm.
- Admin: tạo/sửa/vô hiệu hóa mã; cấu hình loại giảm, giá trị, thời hạn, số lượt, mức đơn tối thiểu, mức giảm tối đa nếu dùng phần trăm.
- Quy tắc: code unique, chuẩn hóa; phần trăm trong (0,100]; tiền giảm cố định > 0; giảm không vượt tiền hàng; đề xuất không giảm phí giao hàng; một mã/đơn cho MVP.
- Bổ sung active, startAt/endAt, minOrderAmount, maxDiscountAmount và ngữ nghĩa rõ cho quantity còn lại. Kiểm tra lại ở checkout; trừ lượt nguyên tử, không trừ khi chỉ thử áp mã.
- Files: CouponDAO, CouponService, CouponAdminController; áp mã qua CartController/CheckoutService.
- Hoàn thành khi: mã hết hạn/hết lượt/không đủ mức đơn bị từ chối; sử dụng đồng thời không vượt lượt; đơn cũ giữ số tiền giảm dù admin sửa mã.

## 5. Thứ tự triển khai và điều kiện nghiệm thu

- [ ] Giai đoạn 0 — Sửa lỗi cú pháp/import, route và validation; thống nhất JSP chính; chốt quan hệ entity và migration DB. Kiểm tra build WAR bằng `.\mvnw.cmd clean package`, sau đó kiểm tra JPA khởi tạo với DB kiểm thử riêng.
- [ ] Giai đoạn 1 — User và phân quyền: đăng ký → đăng nhập → hồ sơ → đăng xuất; seed admin bằng cách kiểm soát; kiểm tra khách/USER không vào được admin, kiểm tra CSRF cho thao tác thay đổi dữ liệu.
- [ ] Giai đoạn 2 — Danh mục và sản phẩm: seed Brand/Category/Color/Size/Product/Variant/Image; hoàn thành danh sách → lọc → chi tiết → chọn variant; sau đó thêm màn hình admin sản phẩm và danh mục.
- [ ] Giai đoạn 3 — Giỏ hàng: thêm → gộp → tăng/giảm → xóa → tính tổng; kiểm tra quyền sở hữu, ID/số lượng sai, hàng thiếu tồn.
- [ ] Giai đoạn 4 — Address, checkout COD, Order, Payment: hoàn thành một lần mua thực tế; kiểm tra snapshot, rollback, checkout lặp, cạnh tranh tồn kho và hủy hoàn tồn đúng một lần.
- [ ] Giai đoạn 5 — Admin đơn hàng và Coupon: quản lý trạng thái đơn/thanh toán, áp mã, kiểm tra hết lượt đồng thời và tính tiền; bổ sung chuyển khoản thủ công nếu cần.
- [ ] Giai đoạn 6 — Hoàn thiện: dữ liệu seed demo, thông báo lỗi/404, điều hướng, responsive, kiểm thử toàn luồng; bổ sung test nghiệp vụ tiền/trạng thái/quyền sở hữu và test tích hợp transaction/constraint với DB kiểm thử. Sau đó mới xét dashboard, quên mật khẩu, giỏ khách, gallery, cổng thanh toán.

## 6. Nguyên tắc triển khai chung

- Entity mô tả dữ liệu và quan hệ; DAO truy cập DB; Service chứa quy tắc và transaction nghiệp vụ; Controller đọc request và điều hướng; JSP hiển thị.
- Không tạo bộ CRUD độc lập cho mọi bảng: LineItem, ProductVariant, ProductImage, Payment thường được thao tác qua chức năng cha.
- Checkout cần dùng chung một EntityManager/transaction giữa các DAO liên quan; không để mỗi DAO tự commit độc lập cho từng bước checkout.
- GET dùng cho đọc; POST cho thao tác thay đổi, có CSRF protection; redirect sau POST thành công để tránh submit lại do refresh.
- Kiểm tra quyền sở hữu ở server cho Address/Cart/Order; escape nội dung người dùng trên JSP; truy vấn có tham số và allowlist trường sắp xếp.
- Không xóa cứng User/Product/Variant đã gắn lịch sử đơn; cân nhắc ràng buộc khóa ngoại và trạng thái hoạt động.
- Mọi thay đổi schema trên DB có sẵn cần script migration và dữ liệu kiểm thử; không dựa vào tự tạo lại schema trên dữ liệu thật.

## 7. Những giả định cần xác nhận trước khi code

1. Website phục vụ đồ án bán giày với USER và ADMIN, không có vai trò nhân viên riêng.
2. MVP yêu cầu đăng nhập để lưu giỏ và đặt hàng; chưa hỗ trợ giỏ khách.
3. COD trước; chuyển khoản xác nhận thủ công sau; chưa tích hợp cổng thanh toán.
4. Một mã giảm giá mỗi đơn; chưa có đổi trả/hoàn tiền tự động hoặc giao hàng qua API.
5. Trừ tồn khi tạo đơn; cần bổ sung cơ chế hết hạn đơn giữ hàng nếu phạm vi yêu cầu xử lý đơn bỏ dở.

Các giả định là đề xuất để chia việc, không phải yêu cầu đã được người dùng xác nhận. Bước tiếp theo là chọn phạm vi MVP rồi viết kế hoạch triển khai chi tiết cho giai đoạn đầu.
