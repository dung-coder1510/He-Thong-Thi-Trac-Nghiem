<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Lỗi hệ thống</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
</head>
<body>
<div class="container">
    <h1>500 - Lỗi hệ thống</h1>
    <p>Không thể kết nối dữ liệu hoặc xử lý yêu cầu lúc này. Kiểm tra lại MySQL trong XAMPP rồi thử lại.</p>
    <a class="btn" href="${pageContext.request.contextPath}/lop-hoc-phan">Quay lại</a>
</div>
</body>
</html>
