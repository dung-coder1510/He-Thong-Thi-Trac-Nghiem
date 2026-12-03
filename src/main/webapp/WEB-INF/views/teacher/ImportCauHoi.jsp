<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nhập câu hỏi từ Excel | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<p><a href="${pageContext.request.contextPath}/teacher/cau-hoi">← Quay lại ngân hàng câu hỏi</a></p>
<h1>Nhập câu hỏi từ file Excel (.xlsx)</h1>

<p><a class="btn" href="${pageContext.request.contextPath}/teacher/cau-hoi/import/template">Tải file Excel mẫu</a></p>

<form method="get" action="${pageContext.request.contextPath}/teacher/cau-hoi/import" class="inline-form">
    <label>Học phần:</label>
    <select name="hocPhanId" onchange="this.form.submit()">
        <c:forEach var="hp" items="${hocPhanList}">
            <option value="${hp.id}" ${selectedHocPhanId eq hp.id ? 'selected' : ''}><c:out value="${hp.maMonHoc} - ${hp.tenHocPhan}"/></option>
        </c:forEach>
    </select>
</form>

<form method="post" action="${pageContext.request.contextPath}/teacher/cau-hoi/import" enctype="multipart/form-data" class="box">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <input type="hidden" name="hocPhanId" value="${selectedHocPhanId}">
    <div class="field">
        <label>Chương mặc định (nếu trong Excel không khớp tên chương)</label>
        <select name="chuongId">
            <option value="">-- Không gán --</option>
            <c:forEach var="c" items="${chuongList}">
                <option value="${c.id}"><c:out value="${c.tenChuong}"/></option>
            </c:forEach>
        </select>
    </div>
    <div class="field">
        <label>Chọn file .xlsx</label>
        <input type="file" name="excelFile" accept=".xlsx" required>
    </div>
    <button type="submit" class="btn btn-primary">Tải lên và nhập câu hỏi</button>
</form>

<c:if test="${not empty importResult and not empty importResult.errors}">
    <div class="alert-err">
        <strong>Các dòng gặp lỗi:</strong>
        <ul>
            <c:forEach var="err" items="${importResult.errors}">
                <li><c:out value="${err}"/></li>
            </c:forEach>
        </ul>
    </div>
</c:if>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
