<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chi tiết lớp ${lop.maHocPhan} | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<p><a href="${pageContext.request.contextPath}/teacher/home">← Quay lại danh sách lớp</a></p>
<h1>Lớp <c:out value="${lop.maHocPhan}"/> - <c:out value="${lop.tenLopHocPhan}"/></h1>
<p class="muted">
    Học phần: <c:out value="${lop.maMonHoc} - ${lop.tenHocPhan}"/> ·
    <c:out value="${lop.tenKhoaHoc} / ${lop.tenHocKy} / ${lop.tenKhoa}"/>
</p>

<div class="grid-2">
    <div class="box">
        <h2>Thêm sinh viên đã có tài khoản</h2>
        <form method="post" action="${pageContext.request.contextPath}/teacher/lop-hoc-phan" class="inline-form">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="action" value="addExisting">
            <input type="hidden" name="maHocPhan" value="<c:out value='${lop.maHocPhan}'/>">
            <input type="text" name="keyword" placeholder="Nhập MSSV hoặc Username" required>
            <button type="submit" class="btn btn-primary">Thêm vào lớp</button>
        </form>
    </div>

    <div class="box">
        <h2>Tạo tài khoản sinh viên mới &amp; Thêm vào lớp</h2>
        <form method="post" action="${pageContext.request.contextPath}/teacher/lop-hoc-phan">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="action" value="createAndAdd">
            <input type="hidden" name="maHocPhan" value="<c:out value='${lop.maHocPhan}'/>">
            <div class="field"><label>Họ tên</label><input type="text" name="hoTen" required></div>
            <div class="field"><label>Mã số sinh viên</label><input type="text" name="maSoSinhVien" required></div>
            <div class="field"><label>Email</label><input type="email" name="email"></div>
            <div class="field"><label>Username</label><input type="text" name="username" required></div>
            <div class="field"><label>Mật khẩu</label><input type="password" name="password" required></div>
            <button type="submit" class="btn btn-primary">Tạo &amp; Thêm vào lớp</button>
        </form>
    </div>
</div>

<h2>Danh sách sinh viên (${sinhVienList.size()})</h2>
<table>
    <thead>
        <tr>
            <th>STT</th>
            <th>MSSV</th>
            <th>Họ tên</th>
            <th>Username</th>
            <th>Email</th>
            <th>Ngày tham gia</th>
            <th></th>
        </tr>
    </thead>
    <tbody>
        <c:if test="${empty sinhVienList}">
            <tr><td colspan="7" class="muted">Chưa có sinh viên nào trong lớp.</td></tr>
        </c:if>
        <c:forEach var="sv" items="${sinhVienList}" varStatus="st">
            <tr>
                <td>${st.count}</td>
                <td><c:out value="${sv.maSoSinhVien}"/></td>
                <td><c:out value="${sv.hoTen}"/></td>
                <td><c:out value="${sv.username}"/></td>
                <td><c:out value="${sv.email}"/></td>
                <td><c:out value="${sv.ngayThamGiaStr}"/></td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/teacher/lop-hoc-phan">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="action" value="remove">
                        <input type="hidden" name="maHocPhan" value="<c:out value='${lop.maHocPhan}'/>">
                        <input type="hidden" name="sinhVienId" value="${sv.sinhVienId}">
                        <button type="submit" class="btn btn-danger">Gỡ khỏi lớp</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
