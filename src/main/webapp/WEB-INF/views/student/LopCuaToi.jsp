<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lớp học phần của tôi | Sinh viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
</head>
<body class="st-body">
<c:set var="pageTitle" value="Lớp học phần"/>
<%@ include file="/WEB-INF/views/student/StudentShellTop.jspf" %>

<div class="st-page-head">
    <h1>Lớp học phần của tôi</h1>
</div>

<div class="st-card st-table-wrap">
    <table class="st-table">
        <thead>
            <tr>
                <th>Mã lớp</th>
                <th>Tên lớp học phần</th>
                <th>Học phần</th>
                <th>Khóa - Học kỳ - Khoa</th>
                <th>Giáo viên</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:if test="${empty lopList}">
                <tr><td colspan="6" class="st-muted">Bạn chưa được thêm vào lớp học phần nào.</td></tr>
            </c:if>
            <c:forEach var="lop" items="${lopList}">
                <tr>
                    <td><strong><c:out value="${lop.maHocPhan}"/></strong></td>
                    <td><c:out value="${lop.tenLopHocPhan}"/></td>
                    <td><c:out value="${lop.maMonHoc} - ${lop.tenHocPhan}"/></td>
                    <td><c:out value="${lop.tenKhoaHoc} - ${lop.tenHocKy} - ${lop.tenKhoa}"/></td>
                    <td><c:out value="${lop.tenGiaoVien}"/></td>
                    <td>
                        <a class="st-btn st-btn-sm st-btn-primary" href="${pageContext.request.contextPath}/student/lop-hoc-phan?ma=${lop.maHocPhan}">Xem kỳ thi</a>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/views/student/StudentShellBottom.jspf" %>
</body>
</html>
