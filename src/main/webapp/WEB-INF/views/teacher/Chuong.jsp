<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý Chương | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<h1>Quản lý Chương theo Học phần</h1>

<form method="get" action="${pageContext.request.contextPath}/teacher/chuong" class="inline-form">
    <label>Chọn học phần:</label>
    <select name="hocPhanId" onchange="this.form.submit()">
        <c:forEach var="hp" items="${hocPhanList}">
            <option value="${hp.id}" ${selectedHocPhanId eq hp.id ? 'selected' : ''}><c:out value="${hp.maMonHoc} - ${hp.tenHocPhan}"/></option>
        </c:forEach>
    </select>
</form>

<c:if test="${not empty selectedHocPhanId}">
    <div class="box">
        <h2>Thêm chương mới</h2>
        <form method="post" action="${pageContext.request.contextPath}/teacher/chuong" class="inline-form">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="action" value="add">
            <input type="hidden" name="hocPhanId" value="${selectedHocPhanId}">
            <input type="text" name="tenChuong" placeholder="Tên chương (VD: Chương 3: Mảng)" required>
            <input type="number" name="thuTuChuong" value="1" min="1" placeholder="Thứ tự">
            <button type="submit" class="btn btn-primary">Thêm chương</button>
        </form>
    </div>

    <table>
        <thead><tr><th>Thứ tự</th><th>Tên chương</th><th>Trạng thái</th><th></th></tr></thead>
        <tbody>
            <c:forEach var="c" items="${chuongList}">
                <tr>
                    <td>${c.thuTuChuong}</td>
                    <td><c:out value="${c.tenChuong}"/></td>
                    <td>${c.dangHoatDong ? 'Hoạt động' : 'Ẩn'}</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/teacher/chuong">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="toggle">
                            <input type="hidden" name="hocPhanId" value="${selectedHocPhanId}">
                            <input type="hidden" name="id" value="${c.id}">
                            <button type="submit" class="btn">${c.dangHoatDong ? 'Ẩn' : 'Bật'}</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</c:if>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
