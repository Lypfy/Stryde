<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/styles/change-password.css">


<div id="change-password-modal" class="password-modal">
    <a href="#" class="password-modal-backdrop" aria-label="Đóng cửa sổ đổi mật khẩu"></a>

    <section class="password-modal-content" role="dialog" aria-labelledby="password-modal-title">
        <div class="password-modal-header">
            <h2 id="password-modal-title">Đổi mật khẩu</h2>
            <a href="#" class="password-modal-close" aria-label="Đóng">&times;</a>
        </div>

        <c:if test="${not empty requestScope.changePasswordMessage}">
            <p class="password-modal-message" role="status">
                <c:out value="${requestScope.changePasswordMessage}" />
            </p>
        </c:if>

        <form class="password-modal-form" action="${pageContext.request.contextPath}/user" method="post">
            <input type="hidden" name="action" value="changePassword">
            <label for="current-password">Mật khẩu hiện tại</label>
            <input type="password" id="current-password" name="currentPassword"
                   autocomplete="current-password" required>

            <label for="new-password">Mật khẩu mới</label>
            <input type="password" id="new-password" name="newPassword"
                   autocomplete="new-password" minlength="8" maxlength="64"
                   aria-describedby="password-hint" required>
            <small id="password-hint">Mật khẩu gồm 8–64 ký tự.</small>

            <label for="confirm-password">Xác nhận mật khẩu mới</label>
            <input type="password" id="confirm-password" name="confirmPassword"
                   autocomplete="new-password" minlength="8" maxlength="64" required>

            <div class="password-modal-actions">
                <a href="#" class="password-modal-cancel">Hủy</a>
                <button type="submit" class="password-modal-save">Lưu mật khẩu</button>
            </div>
        </form>
    </section>
</div>
<c:if test="${not empty requestScope.changePasswordMessage}">
    <script>
        window.location.hash = "change-password-modal";
    </script>
</c:if>
