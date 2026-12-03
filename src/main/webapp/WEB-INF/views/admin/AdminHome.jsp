<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản trị hệ thống | Hệ Thống Thi Trắc Nghiệm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
</head>
<body>
<%@ include file="/WEB-INF/views/shared/Header.jspf" %>
<h1>Trang chủ Quản trị viên</h1>
<p>Xin chào, <strong><c:out value="${sessionScope.authUser.hoTen}"/></strong>.</p>
<div class="grid-2">
    <div class="box">
        <h3>1. Danh mục học vụ</h3>
        <p class="muted">Quản lý Khóa học, Học kỳ, Khoa và Học phần cố định.</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/hoc-vu">Quản lý học vụ</a>
    </div>
    <div class="box">
        <h3>2. Lớp học phần</h3>
        <p class="muted">Mở lớp học phần (24.10, 24.11...) và phân công giáo viên.</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/lop-hoc-phan">Quản lý lớp học phần</a>
    </div>
    <div class="box">
        <h3>3. Tài khoản người dùng</h3>
        <p class="muted">Tạo, sửa, khóa/mở khóa tài khoản Admin, Giáo viên, Sinh viên.</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/users">Quản lý tài khoản</a>
    </div>
</div>
</div>
</body>
</html>
