<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Trang chủ Sinh viên | Hệ Thống Thi Trắc Nghiệm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student-calendar.css?v=20261203-2">
</head>
<body class="st-body st-calendar-page">
<c:set var="pageTitle" value="Trang chủ"/>
<%@ include file="/WEB-INF/views/student/StudentShellTop.jspf" %>

<section class="st-card" id="student-calendar">
    <div class="st-cal-toolbar">
        <div class="st-cal-group">
            <button type="button" class="st-cal-tab" data-cal-prev aria-label="Khoảng thời gian trước">&lt;</button>
            <button type="button" class="st-cal-tab" data-cal-next aria-label="Khoảng thời gian sau">&gt;</button>
            <button type="button" class="st-cal-tab" data-cal-today>Hôm nay</button>
        </div>
        <div class="st-cal-title" data-cal-title aria-live="polite">Lịch kỳ thi</div>
        <div class="st-cal-group">
            <button type="button" class="st-cal-tab active" data-cal-view="month" aria-pressed="true">Tháng</button>
            <button type="button" class="st-cal-tab" data-cal-view="week" aria-pressed="false">Tuần</button>
            <button type="button" class="st-cal-tab" data-cal-view="day" aria-pressed="false">Ngày</button>
            <button type="button" class="st-cal-tab" data-cal-view="agenda" aria-pressed="false">Lịch biểu</button>
        </div>
    </div>
    <div class="st-cal-caption">
        <span>Lịch mở bài kiểm tra của các lớp học phần</span>
        <span class="st-cal-legend"><span>Đang mở</span><span class="is-closed">Ngoài giờ mở</span></span>
    </div>
    <div data-cal-body></div>
    <div hidden aria-hidden="true">
        <c:forEach var="kt" items="${kyThiList}">
            <span data-cal-event
                  data-title="<c:out value='${kt.tieuDe}'/>"
                  data-class="<c:out value='${kt.maHocPhan}'/>"
                  data-start="<c:out value='${not empty kt.thoiGianMoInput ? kt.thoiGianMoInput : kt.thoiGianDongInput}'/>"
                  data-end="<c:out value='${not empty kt.thoiGianDongInput ? kt.thoiGianDongInput : kt.thoiGianMoInput}'/>"
                  data-url="${pageContext.request.contextPath}/student/lop-hoc-phan?ma=${kt.maHocPhan}#ky-thi-${kt.id}"
                  data-open="${kt.dangTrongGioMo}"></span>
        </c:forEach>
    </div>
</section>

<%@ include file="/WEB-INF/views/student/StudentShellBottom.jspf" %>
</body>
</html>
