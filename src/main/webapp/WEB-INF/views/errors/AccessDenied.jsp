<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Không có quyền truy cập</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
</head>
<body>
<div class="container">
    <h1>403 - Không có quyền truy cập</h1>
    <p>Bạn không có quyền xem trang hoặc thực hiện thao tác này.</p>
    <a class="btn" href="${pageContext.request.contextPath}/login">Về trang đăng nhập</a>
</div>
</body>
</html>
