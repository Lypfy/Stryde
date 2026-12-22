<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="admin" tagdir="/WEB-INF/tags" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Stryde - Quản lý mã giảm giá</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/admin.css">
</head>
<body>
  <header>
    <a href="${pageContext.request.contextPath}/admin.jsp">STRYDE <small>ADMIN</small></a>
    <a href="${pageContext.request.contextPath}/home.jsp">Xem website</a>
    <span>Quản trị viên</span>
  </header>

  <div>
    <admin:adminSidebar activePage="coupons" />

    <main>
      <h1>Quản lý mã giảm giá</h1>
      <p>Bản xem trước với dữ liệu mẫu. Các nút thao tác đang tắt.</p>

      <details open>
        <summary>Thêm mã giảm giá</summary>
        <div class="coupon-admin-fields">
          <label>Mã giảm giá
            <input type="text" name="couponCode" placeholder="Ví dụ STRYDE10">
          </label>
          <label>Loại giảm giá
            <select name="discountType">
              <option value="PERCENTAGE">Phần trăm (%)</option>
              <option value="FIXED_AMOUNT">Số tiền cố định (₫)</option>
            </select>
          </label>
          <label>Giá trị giảm
            <input type="number" name="discountValue" min="0" step="0.01" placeholder="Ví dụ 10">
          </label>
          <label>Số lượng
            <input type="number" name="quantity" min="0" step="1" placeholder="Ví dụ 100">
          </label>
        </div>
        <button type="button" disabled>Thêm mã</button>
      </details>

      <section aria-labelledby="couponListTitle">
        <h2 id="couponListTitle">Danh sách mã giảm giá</h2>
        <div class="coupon-admin-search">
          <label for="couponSearch">Tìm theo mã
            <input type="search" id="couponSearch" placeholder="Nhập mã giảm giá">
          </label>
          <button type="button" disabled>Tìm kiếm</button>
        </div>

        <div role="region" aria-labelledby="couponListTitle" tabindex="0">
          <table>
            <thead>
              <tr>
                <th scope="col">Mã giảm giá</th>
                <th scope="col">Loại giảm giá</th>
                <th scope="col">Giá trị giảm</th>
                <th scope="col">Số lượng</th>
                <th scope="col">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <th scope="row">STRYDE10</th>
                <td>Phần trăm</td>
                <td>10%</td>
                <td>100</td>
                <td>
                  <button type="button" aria-label="Sửa mã STRYDE10" disabled>Sửa</button>
                  <button type="button" aria-label="Xóa mã STRYDE10" disabled>Xóa</button>
                </td>
              </tr>
              <tr>
                <th scope="row">GIAM50000</th>
                <td>Số tiền cố định</td>
                <td>50.000 ₫</td>
                <td>50</td>
                <td>
                  <button type="button" aria-label="Sửa mã GIAM50000" disabled>Sửa</button>
                  <button type="button" aria-label="Xóa mã GIAM50000" disabled>Xóa</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>

  <footer>STRYDE ADMIN · Quản lý mã giảm giá</footer>
</body>
</html>
