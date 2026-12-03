<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kết quả kỳ thi | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<p><a href="${pageContext.request.contextPath}/teacher/ky-thi">← Quay lại danh sách kỳ thi</a></p>
<h1>Kết quả: <c:out value="${kyThi.tieuDe}"/> (Lớp <c:out value="${kyThi.maHocPhan}"/>)</h1>

<div class="box">
    <strong>Thống kê tổng hợp:</strong>
    Sĩ số lớp: ${thongKe.tongSinhVienLop} ·
    SV đã thi: ${thongKe.soSinhVienDaThi} ·
    Lượt hoàn thành: ${thongKe.soLuotHoanThanh} ·
    Điểm TB: <c:out value="${thongKe.diemTrungBinh}" default="-"/> ·
    Cao nhất: <c:out value="${thongKe.diemCaoNhat}" default="-"/> ·
    Thấp nhất: <c:out value="${thongKe.diemThapNhat}" default="-"/>
</div>

<table>
    <thead>
        <tr>
            <th>MSSV</th>
            <th>Họ tên</th>
            <th>Lần thi</th>
            <th>Bắt đầu</th>
            <th>Nộp bài</th>
            <th>Trạng thái</th>
            <th>Số câu đúng</th>
            <th>Điểm</th>
            <th>Chi tiết</th>
        </tr>
    </thead>
    <tbody>
        <c:if test="${empty ketQuaList}">
            <tr><td colspan="9" class="muted">Chưa có sinh viên nào làm bài.</td></tr>
        </c:if>
        <c:forEach var="luot" items="${ketQuaList}">
            <tr>
                <td><c:out value="${luot.maSoSinhVien}"/></td>
                <td><c:out value="${luot.hoTenSinhVien}"/></td>
                <td>${luot.lanThiThu}</td>
                <td><c:out value="${luot.thoiGianBatDauStr}"/></td>
                <td><c:out value="${luot.thoiGianNopStr}" default="-"/></td>
                <td><c:out value="${luot.trangThai}"/></td>
                <td>${luot.soCauDung} / ${luot.tongSoCau}</td>
                <td><strong><c:out value="${luot.diemSo}" default="-"/></strong></td>
                <td>
                    <c:if test="${luot.trangThai ne 'IN_PROGRESS'}">
                        <a class="btn" href="${pageContext.request.contextPath}/teacher/ky-thi?action=review&amp;luotId=${luot.id}">Xem bài làm</a>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
