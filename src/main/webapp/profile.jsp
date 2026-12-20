<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section id="profile">
  <h2>${requestScope.profileEditing ? 'Sửa thông tin cá nhân' : 'Thông tin cá nhân'}</h2>
  <c:if test="${not empty requestScope.message}">
    <p class="profile-message" role="status"><c:out value="${requestScope.message}" /></p>
  </c:if>

  <c:choose>
    <c:when test="${requestScope.profileEditing}">
      <form action="${pageContext.request.contextPath}/user" method="post">
        <input type="hidden" name="action" value="updateProfile">
        <input type="hidden" name="token" value="<c:out value='${sessionScope.profileToken}' />">
        <p>
          <label>
            Họ và tên
            <input name="fullName" type="text" maxlength="255" required
                   value="<c:out value='${requestScope.profileSubmitted ? requestScope.profileFullName : requestScope.profile.fullName}' />">
          </label>
        </p>
        <p>
          <label>
            Số điện thoại
            <input name="phone" type="tel" maxlength="15" required
                   value="<c:out value='${requestScope.profileSubmitted ? requestScope.profilePhone : requestScope.profile.phone}' />">
          </label>
        </p>
        <input type="submit" value="Lưu thông tin">
        <a href="${pageContext.request.contextPath}/user?action=profile">Hủy</a>
      </form>
    </c:when>
    <c:when test="${not empty requestScope.profile}">
      <dl class="profile-details">
        <div><dt>Họ và tên</dt><dd><c:out value="${requestScope.profile.fullName}" /></dd></div>
        <div><dt>Email</dt><dd><c:out value="${requestScope.profile.email}" /></dd></div>
        <div><dt>Số điện thoại</dt><dd><c:out value="${requestScope.profile.phone}" /></dd></div>
      </dl>
      <a class="profile-edit-button" href="${pageContext.request.contextPath}/user?action=profile&amp;edit=true">Sửa thông tin cá nhân</a>
    </c:when>
    <c:otherwise>
      <a href="${pageContext.request.contextPath}/user?action=profile">Thử lại</a>
    </c:otherwise>
  </c:choose>
</section>
