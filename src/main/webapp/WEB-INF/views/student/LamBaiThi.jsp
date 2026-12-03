<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Làm bài thi | Sinh viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
</head>
<body class="st-body">
<c:set var="pageTitle" value="Đang làm bài thi"/>
<%@ include file="/WEB-INF/views/student/StudentShellTop.jspf" %>

<div class="st-page-head">
    <h1><c:out value="${kyThi.tieuDe}"/> - Lần thi ${luotThi.lanThiThu}</h1>
</div>

<div class="st-timer-bar">
    <div>Hạn nộp: <strong><c:out value="${luotThi.hanNopBaiStr}"/></strong> - Tổng số câu: <strong>${questions.size()}</strong></div>
    <div>Thời gian còn lại: <strong id="countdown">--:--</strong></div>
</div>

<div class="st-q-nav">
    <c:forEach var="q" items="${questions}">
        <a href="#q-${q.thuTuHienThi}" class="st-q-pill ${not empty q.daChonIds ? 'answered' : ''}">${q.thuTuHienThi}</a>
    </c:forEach>
</div>

<form id="examForm" method="post" action="${pageContext.request.contextPath}/student/lam-bai">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <input type="hidden" name="luotId" value="${luotThi.id}">
    <input type="hidden" id="actionInput" name="action" value="submit">

    <c:forEach var="q" items="${questions}">
        <div id="q-${q.thuTuHienThi}" class="st-q-card">
            <p style="margin:0 0 6px;">
                <strong>Câu ${q.thuTuHienThi}:</strong>
                <c:out value="${q.phienBan.noiDung}"/>
                <small class="st-muted">(${q.phienBan.loaiCauHoi eq 'MULTIPLE_CHOICE' ? 'Chọn nhiều' : 'Chọn 1'})</small>
            </p>
            <c:forEach var="opt" items="${q.phuongAnList}">
                <label class="st-opt-row">
                    <input type="${q.phienBan.loaiCauHoi eq 'MULTIPLE_CHOICE' ? 'checkbox' : 'radio'}"
                           name="q_${q.cauHoiId}"
                           value="${opt.id}"
                           ${q.daChonIds.contains(opt.id) ? 'checked' : ''}>
                    <span><c:out value="${opt.noiDung}"/></span>
                </label>
            </c:forEach>
        </div>
    </c:forEach>

    <div class="st-inline-form">
        <button type="submit" class="st-btn" onclick="document.getElementById('actionInput').value='save'">Lưu tạm</button>
        <button type="submit" class="st-btn st-btn-primary" onclick="document.getElementById('actionInput').value='submit'; return confirm('Xác nhận nộp bài?');">Nộp bài</button>
    </div>
</form>

<script>
(function() {
    var sec = ${remainingSeconds};
    var el = document.getElementById('countdown');
    function render() {
        var m = Math.floor(sec / 60);
        var s = sec % 60;
        el.textContent = (m < 10 ? '0' : '') + m + ':' + (s < 10 ? '0' : '') + s;
    }
    render();
    var timer = setInterval(function() {
        sec--;
        if (sec <= 0) {
            clearInterval(timer);
            el.textContent = '00:00';
            document.getElementById('actionInput').value = 'submit';
            document.getElementById('examForm').submit();
            return;
        }
        render();
    }, 1000);
})();
</script>

<%@ include file="/WEB-INF/views/student/StudentShellBottom.jspf" %>
</body>
</html>
