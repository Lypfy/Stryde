# Stryde

## Import dữ liệu Nike vào PostgreSQL

Chạy các lệnh tại thư mục gốc dự án. Ứng dụng cần tạo sẵn các bảng trong database trước khi import.

File CSV được tạo bởi `scripts/export_nike_vn.py` nằm mặc định tại `target/nike-vn/stryde-variants.csv`. Nếu đã xuất vào thư mục khác (ví dụ `target/nike-vn-full`), sao chép file CSV vào đường dẫn mặc định này.

Bản dữ liệu đã cào được lưu thêm tại `data/nike-vn/`, ngoài thư mục build. Nếu `target/` bị xóa, khôi phục CSV để import bằng:

```powershell
New-Item -ItemType Directory -Path target/nike-vn -Force
Copy-Item data/nike-vn/stryde-variants.csv target/nike-vn/stryde-variants.csv
```

Import toàn bộ sản phẩm và lưu dữ liệu (thay tên database, tài khoản và cổng nếu cần):

```powershell
psql -X -h localhost -p 5432 -U postgres -d stryde -f scripts/import_nike_vn.sql
```

Chạy thử để kiểm tra, tự động rollback và không lưu dữ liệu:

```powershell
psql -X -h localhost -p 5432 -U postgres -d stryde -v commit_import=false -f scripts/import_nike_vn.sql
```

Chỉ import một sản phẩm theo `sourceProductKey` trong CSV:

```powershell
psql -X -h localhost -p 5432 -U postgres -d stryde -v source_key=XJpVEVLa -f scripts/import_nike_vn.sql
```

Script dừng khi gặp lỗi và thực hiện import trong một transaction. Chạy lại không thêm trùng sản phẩm, biến thể đã được script import trước đó; script không cập nhật lại giá hoặc tồn kho của các biến thể đã có. Dữ liệu xuất có `stockQuantity=0`, nên cần cập nhật tồn kho trước khi bán.
