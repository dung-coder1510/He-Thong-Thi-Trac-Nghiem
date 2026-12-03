<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lịch sử thi | Sinh viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-6">
</head>
<body class="st-body">
<c:set var="pageTitle" value="Lịch sử thi"/>
<%@ include file="/WEB-INF/views/student/StudentShellTop.jspf" %>

<div class="st-page-head">
    <h1>Lịch sử làm bài của tôi</h1>
    <form method="get" action="${pageContext.request.contextPath}/student/ket-qua" class="st-history-filter">
        <label for="history-semester">Học kỳ</label>
        <select id="history-semester" name="hocKyId" class="st-input">
            <option value="">Tất cả học kỳ</option>
            <c:forEach var="hk" items="${hocKyList}">
                <option value="${hk.id}" ${selectedHocKyId eq hk.id ? 'selected' : ''}>
                    <c:out value="${hk.tenHocKy}"/> — <c:choose><c:when test="${not empty hk.namHoc}">Năm học <c:out value="${hk.namHoc}"/></c:when><c:otherwise><c:out value="${hk.tenKhoaHoc}"/></c:otherwise></c:choose>
                </option>
            </c:forEach>
        </select>
        <button type="submit" class="st-btn">Lọc</button>
    </form>
</div>

<div class="st-card st-table-wrap">
    <table class="st-table">
        <thead>
            <tr>
                <th>Kỳ thi</th>
                <th>Lớp</th>
                <th class="st-cell-center">Lần thi</th>
                <th>Bắt đầu</th>
                <th class="st-cell-center">Trạng thái</th>
                <th class="st-cell-center">Số câu đúng</th>
                <th class="st-cell-center">Điểm</th>
                <th class="st-actions-column">Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:if test="${empty historyList}">
                <tr><td colspan="8" class="st-muted"><c:choose><c:when test="${not empty selectedHocKyId}">Không có lượt thi trong học kỳ này.</c:when><c:otherwise>Bạn chưa có lượt thi nào.</c:otherwise></c:choose></td></tr>
            </c:if>
            <c:forEach var="luot" items="${historyList}">
                <tr>
                    <td><c:out value="${luot.tenKyThi}"/></td>
                    <td><c:out value="${luot.maHocPhan}"/></td>
                    <td class="st-cell-center">${luot.lanThiThu}</td>
                    <td><c:out value="${luot.thoiGianBatDauStr}"/></td>
                    <td class="st-cell-center">
                        <c:choose>
                            <c:when test="${luot.trangThai eq 'IN_PROGRESS'}">
                                <span class="st-badge st-badge-warn">Đang làm</span>
                            </c:when>
                            <c:when test="${luot.trangThai eq 'SUBMITTED'}">
                                <span class="st-badge st-badge-open">Đã nộp</span>
                            </c:when>
                            <c:when test="${luot.trangThai eq 'AUTO_SUBMITTED'}">
                                <span class="st-badge st-badge-open">Tự động nộp</span>
                            </c:when>
                            <c:otherwise>
                                <span class="st-badge st-badge-closed"><c:out value="${luot.trangThai}"/></span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td class="st-cell-center">${luot.soCauDung} / ${luot.tongSoCau}</td>
                    <td class="st-cell-center"><strong><c:out value="${luot.diemSo}" default="-"/></strong></td>
                    <td class="st-actions-column">
                        <c:choose>
                            <c:when test="${luot.trangThai eq 'IN_PROGRESS'}">
                                <a class="st-btn st-btn-sm st-btn-primary" href="${pageContext.request.contextPath}/student/lam-bai?luotId=${luot.id}">Tiếp tục</a>
                            </c:when>
                            <c:otherwise>
                                <a class="st-btn st-btn-sm" href="${pageContext.request.contextPath}/student/ket-qua?luotId=${luot.id}">Xem kết quả</a>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/views/student/StudentShellBottom.jspf" %>
</body>
</html>
