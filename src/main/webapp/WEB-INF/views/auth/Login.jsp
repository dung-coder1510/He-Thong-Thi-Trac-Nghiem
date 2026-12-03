<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng nhập | Hệ Thống Thi Trắc Nghiệm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest.css?v=20261203-6">
</head>
<body class="guest-body guest-auth-body">
<c:set var="guestPage" value="login"/>
<%@ include file="/WEB-INF/views/shared/GuestHeader.jspf" %>
<section class="guest-auth-panel">
    <div class="guest-auth-heading">
        <h1>Đăng nhập</h1>
    </div>
    <c:if test="${registered}">
        <div class="guest-alert guest-alert-ok" role="status">Đăng ký sinh viên thành công. Bạn có thể đăng nhập.</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/login" class="guest-form">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <div class="guest-field">
            <label for="username">Tên đăng nhập</label>
            <input id="username" class="guest-input" type="text" name="username" autocomplete="username" required value="<c:out value='${username}'/>">
        </div>
        <div class="guest-field">
            <label for="password">Mật khẩu</label>
            <div class="guest-password-wrap">
                <input id="password" class="guest-input" type="password" name="password" autocomplete="current-password" required>
                <button type="button" class="guest-password-toggle" data-password-toggle data-password-target="password" aria-controls="password" aria-pressed="false" aria-label="Hiện mật khẩu">Hiện</button>
            </div>
        </div>
        <button type="submit" class="guest-btn guest-btn-primary guest-auth-submit">Đăng nhập</button>
    </form>
    <p class="guest-auth-switch">Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register">Đăng ký sinh viên</a></p>
</section>
<%@ include file="/WEB-INF/views/shared/GuestFooter.jspf" %>
<script defer src="${pageContext.request.contextPath}/assets/js/guest.js?v=20261203-6"></script>
</body>
</html>
