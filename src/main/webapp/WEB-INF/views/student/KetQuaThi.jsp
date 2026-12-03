<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isStudentView" value="${sessionScope.authUser.vaiTro eq 'STUDENT'}"/>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kết quả bài thi | Hệ Thống Thi Trắc Nghiệm</title>
    <c:choose>
        <c:when test="${isStudentView}">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
        </c:when>
        <c:otherwise>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
        </c:otherwise>
    </c:choose>
</head>
<body class="${isStudentView ? 'st-body' : 'st-body tc-body'}">
<c:choose>
    <c:when test="${isStudentView}">
        <c:set var="pageTitle" value="Kết quả bài thi"/>
        <%@ include file="/WEB-INF/views/student/StudentShellTop.jspf" %>
    </c:when>
    <c:otherwise>
        <%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
    </c:otherwise>
</c:choose>

<div class="st-page-head">
    <h1><c:out value="${kyThi.tieuDe}"/></h1>
    <a class="${isStudentView ? 'st-btn' : 'btn'}" href="${pageContext.request.contextPath}${backUrl}">Quay lại</a>
</div>

<div class="${isStudentView ? 'st-card st-result-summary' : 'box'}">
    <div class="st-meta-grid">
        <div class="st-meta-item">
            <span class="st-meta-label">Thí sinh</span>
            <strong class="st-meta-val"><c:out value="${luotThi.hoTenSinhVien}"/> (<c:out value="${luotThi.maSoSinhVien}"/>)</strong>
        </div>
        <div class="st-meta-item">
            <span class="st-meta-label">Lớp học phần</span>
            <strong class="st-meta-val"><c:out value="${luotThi.maHocPhan}"/><c:if test="${not isStudentView}"> - Lần thi ${luotThi.lanThiThu}</c:if></strong>
        </div>
        <div class="st-meta-item">
            <span class="st-meta-label">Thời gian làm bài</span>
            <strong class="st-meta-val"><c:choose><c:when test="${isStudentView}"><c:out value="${luotThi.thoiGianLamBaiStr}"/></c:when><c:otherwise><c:out value="${luotThi.thoiGianBatDauStr}"/> - <c:out value="${luotThi.thoiGianNopStr}"/></c:otherwise></c:choose></strong>
        </div>
        <div class="st-meta-item">
            <span class="st-meta-label">Trạng thái</span>
            <strong class="st-meta-val">
                <c:choose>
                    <c:when test="${luotThi.trangThai eq 'SUBMITTED'}">Đã nộp bài</c:when>
                    <c:when test="${luotThi.trangThai eq 'AUTO_SUBMITTED'}">Tự động nộp</c:when>
                    <c:when test="${luotThi.trangThai eq 'IN_PROGRESS'}">Đang làm</c:when>
                    <c:otherwise><c:out value="${luotThi.trangThai}"/></c:otherwise>
                </c:choose>
            </strong>
        </div>
        <c:if test="${isStudentView}">
            <div class="st-meta-item">
                <span class="st-meta-label">Lượt thi đang xem</span>
                <strong class="st-meta-val">Lần ${luotThi.lanThiThu}</strong>
            </div>
            <div class="st-meta-item">
                <span class="st-meta-label">Số lượt đã làm / tối đa</span>
                <strong class="st-meta-val">${soLuotDaLam} / ${kyThi.soLuotToiDa} lượt</strong>
            </div>
        </c:if>
    </div>
    <div class="st-score-box">
        <div class="st-meta-label">Điểm số</div>
        <div class="st-score-row">
            <span class="st-score-num"><c:out value="${luotThi.diemSo}"/></span><span class="st-score-max"> / 10</span>
        </div>
        <div class="st-score-sub">Đúng ${luotThi.soCauDung} / ${luotThi.tongSoCau} câu</div>
    </div>
</div>

<c:choose>
    <c:when test="${allowReview}">
        <h2 class="st-section-title">Chi tiết bài làm</h2>
        <c:forEach var="q" items="${questions}">
            <div class="${isStudentView ? 'st-q-card' : 'q-block'}">
                <div class="st-q-head">
                    <span class="st-q-num">Câu ${q.thuTuHienThi}</span>
                    <span class="st-q-text"><c:out value="${q.phienBan.noiDung}"/></span>
                </div>
                <ul class="st-review-list">
                    <c:forEach var="opt" items="${q.phuongAnList}">
                        <c:set var="isChosen" value="${q.daChonIds.contains(opt.id)}"/>
                        <c:set var="isCorrect" value="${opt.laDapAnDung}"/>
                        <li class="st-rev-opt ${isChosen and isCorrect ? 'is-hit' : (isChosen ? 'is-miss' : (isCorrect ? 'is-answer' : ''))}">
                            <span class="st-rev-text">- <c:out value="${opt.noiDung}"/></span>
                            <span class="st-rev-tags">
                                <c:choose>
                                    <c:when test="${isChosen and isCorrect}">
                                        <span class="st-rev-tag tag-ok">Bạn chọn - Đáp án đúng</span>
                                    </c:when>
                                    <c:when test="${isChosen}">
                                        <span class="st-rev-tag tag-err">Bạn chọn</span>
                                    </c:when>
                                    <c:when test="${isCorrect}">
                                        <span class="st-rev-tag tag-ok">Đáp án đúng</span>
                                    </c:when>
                                </c:choose>
                            </span>
                        </li>
                    </c:forEach>
                </ul>
                <c:if test="${not empty q.phienBan.giaiThich}">
                    <div class="st-q-explain">Giải thích: <c:out value="${q.phienBan.giaiThich}"/></div>
                </c:if>
            </div>
        </c:forEach>
    </c:when>
    <c:otherwise>
        <div class="${isStudentView ? 'st-card st-muted' : 'muted'}">Kỳ thi này cấu hình chỉ xem điểm (không hiển thị đáp án chi tiết lúc này).</div>
    </c:otherwise>
</c:choose>

<c:choose>
    <c:when test="${isStudentView}">
        <%@ include file="/WEB-INF/views/student/StudentShellBottom.jspf" %>
    </c:when>
    <c:otherwise>
        <%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
    </c:otherwise>
</c:choose>
</body>
</html>
