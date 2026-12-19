# Cách liên kết các trang JSP

Dùng thẻ `<a>` để chuyển từ trang JSP này sang trang JSP khác.

## 1. Liên kết từ admin đến trang khác

Thêm vào menu trong `src/main/webapp/admin.jsp`:

```jsp
<a href="${pageContext.request.contextPath}/ten-trang.jsp">
  Tên trang
</a>
```

Thay `ten-trang.jsp` bằng tên file JSP cần mở.

## 2. Liên kết đến trang nằm trong thư mục con

Ví dụ file ở `src/main/webapp/admin/brand-manage.jsp`:

```jsp
<a href="${pageContext.request.contextPath}/admin/brand-manage.jsp">
  Thương hiệu
</a>
```

Đường dẫn sau `${pageContext.request.contextPath}` được tính từ thư mục `src/main/webapp`, không ghi `src/main/webapp` vào `href`.

Lưu ý: mở trực tiếp JSP chỉ chuyển trang. Với `brand-manage.jsp` hiện tại, muốn tải danh sách từ database thì dùng liên kết `/admin/brands` đang có trong menu.

## 3. Liên kết quay về admin

Thêm vào trang JSP cần quay về:

```jsp
<a href="${pageContext.request.contextPath}/admin.jsp">
  Về trang admin
</a>
```

## 4. Mở để kiểm tra

Chạy ứng dụng trên Tomcat, mở `admin.jsp` qua địa chỉ ứng dụng rồi bấm liên kết. Không mở file JSP trực tiếp từ máy.
