<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty cauHoi ? 'Thêm câu hỏi' : 'Sửa câu hỏi'} | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<p><a href="${pageContext.request.contextPath}/teacher/cau-hoi?hocPhanId=${selectedHocPhanId}">← Quay lại ngân hàng câu hỏi</a></p>
<h1>${empty cauHoi ? 'Thêm câu hỏi mới' : 'Cập nhật câu hỏi (tạo phiên bản mới)'}</h1>

<c:if test="${empty cauHoi}">
    <form method="get" action="${pageContext.request.contextPath}/teacher/cau-hoi" class="inline-form">
        <input type="hidden" name="action" value="new">
        <label>Học phần:</label>
        <select name="hocPhanId" onchange="this.form.submit()">
            <c:forEach var="hp" items="${hocPhanList}">
                <option value="${hp.id}" ${selectedHocPhanId eq hp.id ? 'selected' : ''}><c:out value="${hp.maMonHoc} - ${hp.tenHocPhan}"/></option>
            </c:forEach>
        </select>
    </form>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/teacher/cau-hoi" class="box">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <input type="hidden" name="hocPhanId" value="${selectedHocPhanId}">
    <c:if test="${not empty cauHoi}">
        <input type="hidden" name="id" value="${cauHoi.id}">
    </c:if>

    <div class="grid-2">
        <div class="field">
            <label>Chương</label>
            <select name="chuongId">
                <option value="">-- Không gán chương --</option>
                <c:forEach var="c" items="${chuongList}">
                    <option value="${c.id}" ${cauHoi.phienBanHienTai.chuongId eq c.id ? 'selected' : ''}><c:out value="${c.tenChuong}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label>Độ khó</label>
            <select name="doKho">
                <option value="EASY" ${cauHoi.phienBanHienTai.doKho eq 'EASY' ? 'selected' : ''}>Dễ (EASY)</option>
                <option value="MEDIUM" ${empty cauHoi or cauHoi.phienBanHienTai.doKho eq 'MEDIUM' ? 'selected' : ''}>Trung bình (MEDIUM)</option>
                <option value="HARD" ${cauHoi.phienBanHienTai.doKho eq 'HARD' ? 'selected' : ''}>Khó (HARD)</option>
            </select>
        </div>
        <div class="field">
            <label>Loại câu hỏi</label>
            <select name="loaiCauHoi">
                <option value="SINGLE_CHOICE" ${empty cauHoi or cauHoi.phienBanHienTai.loaiCauHoi eq 'SINGLE_CHOICE' ? 'selected' : ''}>1 đáp án đúng (SINGLE_CHOICE)</option>
                <option value="MULTIPLE_CHOICE" ${cauHoi.phienBanHienTai.loaiCauHoi eq 'MULTIPLE_CHOICE' ? 'selected' : ''}>Nhiều đáp án đúng (MULTIPLE_CHOICE)</option>
            </select>
        </div>
        <div class="field">
            <label>Phạm vi chia sẻ</label>
            <select name="phamViChiaSe">
                <option value="SHARED" ${empty cauHoi or cauHoi.phamViChiaSe eq 'SHARED' ? 'selected' : ''}>Dùng chung cùng học phần (SHARED)</option>
                <option value="PRIVATE" ${cauHoi.phamViChiaSe eq 'PRIVATE' ? 'selected' : ''}>Riêng tôi (PRIVATE)</option>
            </select>
        </div>
    </div>

    <div class="field">
        <label>Nội dung câu hỏi</label>
        <textarea name="noiDung" rows="3" required style="max-width:720px;"><c:out value="${cauHoi.phienBanHienTai.noiDung}"/></textarea>
    </div>

    <div class="field">
        <label>Các phương án trả lời (tích chọn đáp án đúng)</label>
        <c:forEach begin="1" end="4" var="idx">
            <c:set var="optContent" value=""/>
            <c:set var="optCorrect" value="false"/>
            <c:if test="${not empty cauHoi and cauHoi.phuongAnList.size() >= idx}">
                <c:set var="optContent" value="${cauHoi.phuongAnList[idx - 1].noiDung}"/>
                <c:set var="optCorrect" value="${cauHoi.phuongAnList[idx - 1].laDapAnDung}"/>
            </c:if>
            <div style="display:flex; gap:8px; align-items:center; margin-bottom:6px;">
                <input type="checkbox" name="correctIndex" value="${idx}" ${optCorrect ? 'checked' : ''}>
                <input type="text" name="optionText" value="<c:out value='${optContent}'/>" placeholder="Phương án ${idx}">
            </div>
        </c:forEach>
    </div>

    <div class="field">
        <label>Giải thích (tùy chọn)</label>
        <textarea name="giaiThich" rows="2" style="max-width:720px;"><c:out value="${cauHoi.phienBanHienTai.giaiThich}"/></textarea>
    </div>

    <button type="submit" class="btn btn-primary">Lưu câu hỏi</button>
</form>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
