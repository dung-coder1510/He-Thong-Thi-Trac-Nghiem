<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kỳ thi lớp ${lop.maHocPhan} | Sinh viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
</head>
<body class="st-body">
<c:set var="pageTitle" value="Bài kiểm tra lớp ${lop.maHocPhan}"/>
<%@ include file="/WEB-INF/views/student/StudentShellTop.jspf" %>

<div class="st-page-head">
    <div>
        <h1>Kỳ thi lớp <c:out value="${lop.maHocPhan}"/> - <c:out value="${lop.tenLopHocPhan}"/></h1>
        <div class="st-muted">Học phần: <c:out value="${lop.maMonHoc} - ${lop.tenHocPhan}"/> - GV: <c:out value="${lop.tenGiaoVien}"/></div>
    </div>
    <a class="st-btn" href="${pageContext.request.contextPath}/student/lop-hoc-phan">Quay lại lớp của tôi</a>
</div>

<div class="st-card st-table-wrap">
    <table class="st-table">
        <thead>
            <tr>
                <th>Kỳ thi</th>
                <th>Thời gian mở - đóng</th>
                <th>Thời lượng</th>
                <th>Số lượt</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:if test="${empty kyThiList}">
                <tr><td colspan="6" class="st-muted">Lớp này chưa có kỳ thi nào được phát hành.</td></tr>
            </c:if>
            <c:forEach var="kt" items="${kyThiList}">
                <tr id="ky-thi-${kt.id}">
                    <td>
                        <strong><c:out value="${kt.tieuDe}"/></strong>
                    </td>
                    <td><c:out value="${kt.thoiGianMoStr}" default="-"/> - <c:out value="${kt.thoiGianDongStr}" default="-"/></td>
                    <td>${kt.thoiLuongPhut} phút</td>
                    <td>${kt.soLuotDaLam} / ${kt.soLuotToiDa}</td>
                    <td>
                        <c:choose>
                            <c:when test="${kt.dangTrongGioMo}">
                                <span class="st-badge st-badge-open">Đang mở</span>
                            </c:when>
                            <c:otherwise>
                                <span class="st-badge st-badge-closed">Đã đóng</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty kt.luotDangLamId}">
                                <a class="st-btn st-btn-sm st-btn-primary" href="${pageContext.request.contextPath}/student/lam-bai?luotId=${kt.luotDangLamId}">Tiếp tục làm bài</a>
                            </c:when>
                            <c:when test="${kt.dangTrongGioMo and kt.soLuotDaLam < kt.soLuotToiDa}">
                                <form method="post" action="${pageContext.request.contextPath}/student/lam-bai" class="st-inline-form">
                                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="hidden" name="action" value="start">
                                    <input type="hidden" name="kyThiId" value="${kt.id}">
                                    <input type="hidden" name="maHocPhan" value="<c:out value='${lop.maHocPhan}'/>">
                                    <c:if test="${kt.coMatKhau}">
                                        <input type="password" name="matKhau" class="st-input" placeholder="Mật khẩu phòng" required>
                                    </c:if>
                                    <button type="submit" class="st-btn st-btn-sm st-btn-primary">Bắt đầu thi</button>
                                </form>
                            </c:when>
                            <c:when test="${kt.soLuotDaLam >= kt.soLuotToiDa}">
                                <span class="st-muted">Đã hoàn thành</span>
                            </c:when>
                            <c:otherwise>
                                <span class="st-muted">Không thể bắt đầu</span>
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
