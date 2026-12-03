<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lớp phụ trách | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>

<div class="tc-page-head">
    <h1>Lớp phụ trách</h1>
    <span class="tc-class-count">${fn:length(lopList)} lớp học phần</span>
</div>

<div class="tc-class-panel">
    <div class="st-table-wrap" role="region" aria-label="Danh sách lớp phụ trách" tabindex="0">
        <table class="tc-class-table">
            <colgroup>
                <col class="tc-col-class"><col class="tc-col-subject"><col class="tc-col-semester">
                <col class="tc-col-size"><col class="tc-col-status"><col class="tc-col-actions">
            </colgroup>
            <thead>
                <tr>
                    <th scope="col">Lớp học phần</th>
                    <th scope="col">Học phần</th>
                    <th scope="col">Học kỳ</th>
                    <th scope="col" class="tc-cell-center">Sĩ số</th>
                    <th scope="col" class="tc-cell-center">Trạng thái</th>
                    <th scope="col" class="tc-cell-center">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:if test="${empty lopList}">
                    <tr><td colspan="6" class="tc-empty">Bạn chưa được phân công lớp học phần nào.</td></tr>
                </c:if>
                <c:forEach var="lop" items="${lopList}">
                    <c:url var="studentsUrl" value="/teacher/lop-hoc-phan"><c:param name="ma" value="${lop.maHocPhan}"/></c:url>
                    <c:url var="examsUrl" value="/teacher/ky-thi"><c:param name="maHocPhan" value="${lop.maHocPhan}"/></c:url>
                    <c:url var="createExamUrl" value="/teacher/ky-thi"><c:param name="action" value="new"/><c:param name="maHocPhan" value="${lop.maHocPhan}"/></c:url>
                    <tr>
                        <td>
                            <div class="tc-class-identity">
                                <span class="tc-class-code"><c:out value="${lop.maHocPhan}"/></span>
                                <strong class="tc-class-name"><c:out value="${lop.tenLopHocPhan}"/></strong>
                            </div>
                            <span class="tc-class-secondary"><c:out value="${lop.tenKhoa}"/></span>
                        </td>
                        <td><c:out value="${lop.tenHocPhan}"/><span class="tc-class-secondary"><c:out value="${lop.maMonHoc}"/></span></td>
                        <td><c:out value="${lop.tenHocKy}"/><span class="tc-class-secondary"><c:out value="${lop.tenKhoaHoc}"/></span></td>
                        <td class="tc-cell-center">${lop.soSinhVien}</td>
                        <td class="tc-cell-center">
                            <c:choose>
                                <c:when test="${lop.trangThai eq 'OPEN'}"><span class="st-badge st-badge-open">Đang mở</span></c:when>
                                <c:when test="${lop.trangThai eq 'CLOSED'}"><span class="st-badge st-badge-closed">Đã đóng</span></c:when>
                                <c:when test="${lop.trangThai eq 'ARCHIVED'}"><span class="st-badge st-badge-closed">Lưu trữ</span></c:when>
                                <c:otherwise><span class="st-badge st-badge-closed"><c:out value="${lop.trangThai}"/></span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <div class="tc-row-actions">
                                <a class="st-btn st-btn-primary" href="<c:out value='${studentsUrl}'/>">Quản lý SV</a>
                                <a class="st-btn" href="<c:out value='${examsUrl}'/>">Kỳ thi</a>
                                <a class="st-btn" href="<c:out value='${createExamUrl}'/>">Tạo kỳ thi</a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
