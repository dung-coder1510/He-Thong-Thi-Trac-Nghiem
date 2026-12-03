<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty kyThi ? 'Tạo kỳ thi' : 'Cập nhật kỳ thi'} | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<p><a href="${pageContext.request.contextPath}/teacher/ky-thi">← Quay lại danh sách kỳ thi</a></p>
<h1>${empty kyThi ? 'Tạo kỳ thi mới' : 'Cập nhật kỳ thi'}</h1>

<c:if test="${empty kyThi}">
    <form method="get" action="${pageContext.request.contextPath}/teacher/ky-thi" class="inline-form">
        <input type="hidden" name="action" value="new">
        <label>Chọn lớp học phần:</label>
        <select name="maHocPhan" onchange="this.form.submit()">
            <c:forEach var="lop" items="${lopList}">
                <option value="${lop.maHocPhan}" ${selectedMaHocPhan eq lop.maHocPhan ? 'selected' : ''}><c:out value="${lop.maHocPhan} - ${lop.tenLopHocPhan} (${lop.tenHocPhan})"/></option>
            </c:forEach>
        </select>
    </form>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/teacher/ky-thi" class="box">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <input type="hidden" name="maHocPhan" value="<c:out value='${selectedMaHocPhan}'/>">
    <c:if test="${not empty kyThi}">
        <input type="hidden" name="id" value="${kyThi.id}">
    </c:if>

    <div class="grid-2">
        <div class="field">
            <label>Tiêu đề kỳ thi</label>
            <input type="text" name="tieuDe" required value="<c:out value='${kyThi.tieuDe}'/>">
        </div>
        <div class="field">
            <label>Mẫu đề từ Ngân hàng đề</label>
            <select name="mauDeThiId" required>
                <option value="">-- Chọn mẫu đề --</option>
                <c:forEach var="m" items="${mauDeList}">
                    <option value="${m.id}" ${kyThi.mauDeThiId eq m.id ? 'selected' : ''}><c:out value="${m.tieuDe} (${m.cheDoTaoDe})"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label>Phạm vi rút đề</label>
            <select name="phamViRutDe">
                <option value="PER_ATTEMPT" ${empty kyThi or kyThi.phamViRutDe eq 'PER_ATTEMPT' ? 'selected' : ''}>Mỗi lượt thi rút 1 đề riêng (PER_ATTEMPT)</option>
                <option value="SHARED" ${kyThi.phamViRutDe eq 'SHARED' ? 'selected' : ''}>Cả lớp chung 1 bộ câu (SHARED)</option>
            </select>
        </div>
        <div class="field">
            <label>Chính sách xem đáp án</label>
            <select name="chinhSachXemDapAn">
                <option value="SCORE_ONLY" ${kyThi.chinhSachXemDapAn eq 'SCORE_ONLY' ? 'selected' : ''}>Chỉ xem điểm (SCORE_ONLY)</option>
                <option value="AFTER_SUBMIT" ${empty kyThi or kyThi.chinhSachXemDapAn eq 'AFTER_SUBMIT' ? 'selected' : ''}>Xem đáp án ngay sau nộp (AFTER_SUBMIT)</option>
                <option value="AFTER_CLOSE" ${kyThi.chinhSachXemDapAn eq 'AFTER_CLOSE' ? 'selected' : ''}>Xem đáp án sau khi đóng thi (AFTER_CLOSE)</option>
            </select>
        </div>
        <div class="field">
            <label>Thời gian mở</label>
            <input type="datetime-local" name="thoiGianMo" value="${kyThi.thoiGianMoInput}">
        </div>
        <div class="field">
            <label>Thời gian đóng</label>
            <input type="datetime-local" name="thoiGianDong" value="${kyThi.thoiGianDongInput}">
        </div>
        <div class="field">
            <label>Thời lượng (phút)</label>
            <input type="number" name="thoiLuongPhut" min="1" max="600" required value="${empty kyThi ? 45 : kyThi.thoiLuongPhut}">
        </div>
        <div class="field">
            <label>Số lượt thi tối đa</label>
            <input type="number" name="soLuotToiDa" min="1" max="100" required value="${empty kyThi ? 1 : kyThi.soLuotToiDa}">
        </div>
    </div>

    <div class="field">
        <label>Mật khẩu phòng thi (để trống nếu không đặt / giữ nguyên)</label>
        <input type="password" name="matKhau">
    </div>
    <div class="field">
        <label>Mô tả / Hướng dẫn</label>
        <textarea name="moTa" rows="2" style="max-width:720px;"><c:out value="${kyThi.moTa}"/></textarea>
    </div>
    <div class="field">
        <label><input type="checkbox" name="tronCauHoi" value="1" ${empty kyThi or kyThi.tronCauHoi ? 'checked' : ''}> Trộn thứ tự câu hỏi</label>
        <label><input type="checkbox" name="tronDapAn" value="1" ${kyThi.tronDapAn ? 'checked' : ''}> Trộn thứ tự đáp án A/B/C/D</label>
    </div>

    <div class="actions">
        <button type="submit" name="action" value="save" class="btn">Lưu bản nháp / cập nhật</button>
        <c:if test="${empty kyThi or kyThi.trangThai eq 'DRAFT'}">
            <button type="submit" name="action" value="publish" class="btn btn-primary">Lưu &amp; Phát hành ngay</button>
        </c:if>
    </div>
</form>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
