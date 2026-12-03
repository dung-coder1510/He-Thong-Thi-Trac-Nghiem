<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý Kỳ thi | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<div class="actions" style="justify-content: space-between;">
    <h1>Danh sách Kỳ thi</h1>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/teacher/ky-thi?action=new">Tạo kỳ thi mới</a>
</div>

<form method="get" action="${pageContext.request.contextPath}/teacher/ky-thi" class="box inline-form">
    <select name="maHocPhan">
        <option value="">-- Tất cả lớp học phần --</option>
        <c:forEach var="lop" items="${lopList}">
            <option value="${lop.maHocPhan}" ${param.maHocPhan eq lop.maHocPhan ? 'selected' : ''}><c:out value="${lop.maHocPhan} - ${lop.tenLopHocPhan}"/></option>
        </c:forEach>
    </select>
    <input type="text" name="q" value="<c:out value='${param.q}'/>" placeholder="Tìm tên hoặc mã kỳ thi...">
    <button type="submit" class="btn">Lọc</button>
</form>

<table>
    <thead>
        <tr>
            <th>Mã / Tên kỳ thi</th>
            <th>Lớp học phần</th>
            <th>Mẫu đề nguồn</th>
            <th>Thời gian mở / đóng</th>
            <th>Thời lượng / Lượt</th>
            <th>Trạng thái</th>
            <th>Thao tác</th>
        </tr>
    </thead>
    <tbody>
        <c:if test="${empty kyThiList}">
            <tr><td colspan="7" class="muted">Chưa có kỳ thi nào.</td></tr>
        </c:if>
        <c:forEach var="kt" items="${kyThiList}">
            <tr>
                <td><strong><c:out value="${kt.tieuDe}"/></strong><br><small class="muted"><c:out value="${kt.maKyThi}"/></small></td>
                <td><c:out value="${kt.maHocPhan} - ${kt.tenLopHocPhan}"/></td>
                <td><c:out value="${kt.tenMauDe}"/></td>
                <td><c:out value="${kt.thoiGianMoStr}" default="-"/> → <c:out value="${kt.thoiGianDongStr}" default="-"/></td>
                <td>${kt.thoiLuongPhut} phút · Tối đa ${kt.soLuotToiDa} lượt</td>
                <td><c:out value="${kt.trangThai}"/></td>
                <td class="actions">
                    <c:if test="${kt.trangThai eq 'DRAFT' or kt.trangThai eq 'PUBLISHED'}">
                        <a class="btn" href="${pageContext.request.contextPath}/teacher/ky-thi?action=edit&amp;id=${kt.id}">Sửa</a>
                    </c:if>
                    <c:if test="${kt.trangThai ne 'DRAFT'}">
                        <a class="btn btn-primary" href="${pageContext.request.contextPath}/teacher/ky-thi?action=results&amp;id=${kt.id}">Kết quả</a>
                    </c:if>
                    <c:if test="${kt.trangThai eq 'PUBLISHED'}">
                        <form method="post" action="${pageContext.request.contextPath}/teacher/ky-thi">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="close">
                            <input type="hidden" name="id" value="${kt.id}">
                            <button type="submit" class="btn">Đóng thi</button>
                        </form>
                    </c:if>
                    <c:if test="${kt.trangThai eq 'DRAFT'}">
                        <form method="post" action="${pageContext.request.contextPath}/teacher/ky-thi">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${kt.id}">
                            <button type="submit" class="btn btn-danger">Xóa nháp</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
