<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/styles/update-profile.css">

<div id="update-profile-modal" class="profile-modal">
    <a href="#" class="profile-modal-backdrop" aria-label="Đóng cửa sổ cập nhật thông tin"></a>

    <section class="profile-modal-content" role="dialog" aria-modal="true"
             aria-labelledby="profile-modal-title">
        <div class="profile-modal-header">
            <h2 id="profile-modal-title">Cập nhật thông tin</h2>
            <a href="#" class="profile-modal-close" aria-label="Đóng">&times;</a>
        </div>

        <c:if test="${not empty requestScope.updateProfileMessage}">
            <p role="status"><c:out value="${requestScope.updateProfileMessage}" /></p>
        </c:if>

        <form class="profile-modal-form" action="${pageContext.request.contextPath}/user" method="post">
            <input type="hidden" name="action" value="updateProfile">

            <label for="profile-fullname">Họ tên</label>
            <input type="text" id="profile-fullname" name="fullName"
                   autocomplete="name" maxlength="255" placeholder="Nhập họ tên"
                   value="<c:out value='${requestScope.profileSubmitted ? requestScope.profileFullName : sessionScope.fullName}'/>" required>

            <label for="profile-phone">Số điện thoại</label>
            <input type="tel" id="profile-phone" name="phone"
                   autocomplete="tel" inputmode="numeric" pattern="[0-9]{8,15}"
                   minlength="8" maxlength="15" placeholder="Nhập số điện thoại"
                   title="Số điện thoại gồm 8–15 chữ số"
                   value="<c:out value='${requestScope.profileSubmitted ? requestScope.profilePhone : sessionScope.phone}'/>" required>

            <div class="profile-modal-actions">
                <a href="#" class="profile-modal-cancel">Hủy</a>
                <button type="submit" class="profile-modal-save">Lưu thông tin</button>
            </div>
        </form>
    </section>
</div>
<c:if test="${not empty requestScope.updateProfileMessage}">
    <script>
        window.location.hash = "update-profile-modal";
    </script>
</c:if>
