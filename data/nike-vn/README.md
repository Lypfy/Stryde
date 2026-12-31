# Dữ liệu Nike VN

Xuất ngày 31/12/2026 từ `scripts/export_nike_vn.py`, dừng theo yêu cầu để lưu dữ liệu đã lấy được. Đây là kết quả cào một phần danh mục.

- `stryde-variants.csv`: 6.526 biến thể của 510 sản phẩm, dùng với `scripts/import_nike_vn.sql`.
- `catalog.json`: 1.945 mẫu theo kiểu/màu đã thu thập, gồm cả dữ liệu không được chọn vào CSV.
- `validation.json`: kết quả kiểm tra dữ liệu theo giới hạn model và khóa sản phẩm–màu–size của SQL import.
- `errors.csv`: 6 trang trả về HTTP 404 và 1 bản ghi đánh dấu chủ động dừng bộ cào.

CSV chỉ chứa giày/dép có giá VND và size EU nguyên để khớp model hiện tại. Tồn kho là 0 vì nguồn không cung cấp số lượng thực tế. Các cột `sourceUrl`, `sourceProductKey` và `sourceStyleCode` dùng để đối chiếu nguồn.

Thư mục này nằm ngoài `target/` để không bị xóa bởi `mvn clean`. Để import, sao chép CSV vào `target/nike-vn/stryde-variants.csv` theo hướng dẫn ở README gốc.
