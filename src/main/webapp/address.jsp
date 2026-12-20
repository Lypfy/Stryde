<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section id="addresses">
  <h2>Địa chỉ của tôi</h2>
  <p>Quản lý địa chỉ giao hàng của bạn.</p>
  <p><c:out value="${requestScope.message}" /></p>

  <section>
    <h3>Danh sách địa chỉ</h3>
    <c:if test="${empty requestScope.addresses}">
      <p>Bạn chưa có địa chỉ nào.</p>
    </c:if>
    <c:forEach var="address" items="${requestScope.addresses}">
      <article>
        <h4><c:out value="${address.street}" /></h4>
        <p><c:out value="${address.district}" />, <c:out value="${address.city}" /></p>
        <c:if test="${address.isDefault}"><p>Mặc định</p></c:if>
        <a href="${pageContext.request.contextPath}/address?action=edit&amp;addressId=${address.addressId}">Chỉnh sửa</a>
        <form action="${pageContext.request.contextPath}/address" method="post">
          <input type="hidden" name="addressId" value="${address.addressId}">
          <input type="hidden" name="token" value="<c:out value='${sessionScope.addressToken}' />">
          <c:if test="${not address.isDefault}">
            <button type="submit" name="action" value="setDefault">Đặt làm mặc định</button>
          </c:if>
          <button type="submit" name="action" value="delete">Xóa</button>
        </form>
      </article>
    </c:forEach>
  </section>

  <section>
    <h3>${empty requestScope.formAddress.addressId ? 'Thêm địa chỉ mới' : 'Chỉnh sửa địa chỉ'}</h3>
    <form action="${pageContext.request.contextPath}/address" method="post">
      <input type="hidden" name="action" value="${empty requestScope.formAddress.addressId ? 'insert' : 'update'}">
      <input type="hidden" name="addressId" value="<c:out value='${requestScope.formAddress.addressId}' />">
      <input type="hidden" name="token" value="<c:out value='${sessionScope.addressToken}' />">
      <p>
        <label>
          Số nhà, tên đường
          <input name="street" type="text" value="<c:out value='${requestScope.formAddress.street}' />" maxlength="255" required>
        </label>
      </p>
      <p>
        <label>
          Quận / Huyện
          <input name="district" type="text" value="<c:out value='${requestScope.formAddress.district}' />" maxlength="255" required>
        </label>
      </p>
      <p>
        <label>
          Tỉnh / Thành phố
          <input name="city" type="text" value="<c:out value='${requestScope.formAddress.city}' />" maxlength="255" required>
        </label>
      </p>
      <p>
        <label>
          <input name="isDefault" type="checkbox" value="true" <c:if test="${requestScope.formAddress.isDefault}">checked</c:if>>
          Đặt làm địa chỉ mặc định
        </label>
      </p>
      <input type="submit" value="Lưu địa chỉ">
      <a href="${pageContext.request.contextPath}/address">Hủy</a>
    </form>
  </section>
</section>
