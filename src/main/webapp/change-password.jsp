<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<section id="password">
  <h2>Đổi mật khẩu</h2>

  <form>
    <p>
      <label>
        Mật khẩu hiện tại
        <input name="currentPassword" type="password">
      </label>
    </p>
    <p>
      <label>
        Mật khẩu mới
        <input name="newPassword" type="password">
      </label>
    </p>
    <p>
      <label>
        Xác nhận mật khẩu mới
        <input name="confirmPassword" type="password">
      </label>
    </p>
    <button type="button">Đổi mật khẩu</button>
    <button type="reset">Hủy</button>
  </form>
</section>
