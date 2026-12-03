<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng ký sinh viên | Hệ Thống Thi Trắc Nghiệm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest.css?v=20261203-6">
</head>
<body class="guest-body guest-auth-body">
<c:set var="guestPage" value="register"/>
<%@ include file="/WEB-INF/views/shared/GuestHeader.jspf" %>
<section class="guest-auth-panel guest-register-panel">
    <div class="guest-auth-heading">
        <h1>Đăng ký sinh viên</h1>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/register" class="guest-form guest-register-form">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <div class="guest-field">
            <label for="hoTen">Họ và tên</label>
            <input id="hoTen" class="guest-input" type="text" name="hoTen" autocomplete="name" required value="<c:out value='${hoTen}'/>">
        </div>
        <div class="guest-field">
            <label for="maSoSinhVien">Mã số sinh viên</label>
            <input id="maSoSinhVien" class="guest-input" type="text" name="maSoSinhVien" autocomplete="off" value="<c:out value='${maSoSinhVien}'/>">
        </div>
        <div class="guest-field">
            <label for="email">Email</label>
            <input id="email" class="guest-input" type="email" name="email" autocomplete="email" value="<c:out value='${email}'/>">
        </div>
        <div class="guest-field">
            <label for="username">Tên đăng nhập</label>
            <input id="username" class="guest-input" type="text" name="username" autocomplete="username" required value="<c:out value='${username}'/>">
        </div>
        <div class="guest-field">
            <label for="password">Mật khẩu</label>
            <div class="guest-password-wrap">
                <input id="password" class="guest-input" type="password" name="password" autocomplete="new-password" minlength="1" maxlength="128" required>
                <button type="button" class="guest-password-toggle" data-password-toggle data-password-target="password" aria-controls="password" aria-pressed="false" aria-label="Hiện mật khẩu">Hiện</button>
            </div>
        </div>
        <div class="guest-field">
            <label for="confirmPassword">Nhập lại mật khẩu</label>
            <div class="guest-password-wrap">
                <input id="confirmPassword" class="guest-input" type="password" name="confirmPassword" autocomplete="new-password" minlength="1" maxlength="128" data-password-confirm="password" aria-describedby="confirm-password-error" required>
                <button type="button" class="guest-password-toggle" data-password-toggle data-password-target="confirmPassword" aria-controls="confirmPassword" aria-pressed="false" aria-label="Hiện mật khẩu xác nhận">Hiện</button>
            </div>
            <span id="confirm-password-error" class="guest-field-error" hidden aria-live="polite">Mật khẩu xác nhận không khớp.</span>
        </div>
        <button type="submit" class="guest-btn guest-btn-primary guest-auth-submit">Đăng ký</button>
    </form>
    <p class="guest-auth-switch">Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Quay lại đăng nhập</a></p>
</section>
<%@ include file="/WEB-INF/views/shared/GuestFooter.jspf" %>
<script defer src="${pageContext.request.contextPath}/assets/js/guest.js?v=20261203-6"></script>
</body>
</html>
