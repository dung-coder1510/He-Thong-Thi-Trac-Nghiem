<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kỳ thi theo lớp | Sinh viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-4">
</head>
<body class="st-body">
<c:set var="pageTitle" value="Kỳ thi theo lớp"/>
<%@ include file="/WEB-INF/views/student/StudentShellTop.jspf" %>

<div class="st-page-head">
    <h1>Kỳ thi theo lớp</h1>
</div>

<c:if test="${empty lopList}">
    <div class="st-card">
        <p class="st-muted" style="margin:0;">Bạn chưa được thêm vào lớp học phần nào.</p>
    </div>
</c:if>

<c:forEach var="lop" items="${lopList}">
    <c:set var="classExams" value="${examsByClass[lop.maHocPhan]}"/>
    <section class="st-class-section">
        <div class="st-class-head">
            <div>
                <h2 class="st-class-title">
                    <span class="st-class-code"><c:out value="${lop.maHocPhan}"/></span>
                    <c:out value="${lop.tenLopHocPhan}"/>
                </h2>
                <div class="st-muted">
                    <c:out value="${lop.maMonHoc} - ${lop.tenHocPhan}"/> - GV: <c:out value="${lop.tenGiaoVien}"/>
                </div>
            </div>
            <a class="st-btn st-btn-sm" href="${pageContext.request.contextPath}/student/lop-hoc-phan?ma=${lop.maHocPhan}">Xem lớp</a>
        </div>

        <c:choose>
            <c:when test="${empty classExams}">
                <div class="st-card st-muted" style="margin-bottom:0;">Lớp này chưa có kỳ thi nào được phát hành.</div>
            </c:when>
            <c:otherwise>
                <div class="st-card st-table-wrap">
                    <table class="st-table">
                        <thead>
                            <tr>
                                <th>Kỳ thi</th>
                                <th>Thời gian mở - đóng</th>
                                <th>Thời lượng</th>
                                <th>Số lượt</th>
                                <th>Trạng thái</th>
                                <th class="st-actions-column">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="kt" items="${classExams}">
                                <tr id="ky-thi-${kt.id}">
                                    <td><strong><c:out value="${kt.tieuDe}"/></strong></td>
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
                                    <td class="st-actions-column">
                                        <div class="st-exam-actions">
                                            <c:choose>
                                                <c:when test="${not empty kt.luotDangLamId}">
                                                    <span class="st-muted">Đang làm dở</span>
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
                                                    <span class="st-muted">Chưa mở hoặc đã đóng</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</c:forEach>

<%@ include file="/WEB-INF/views/student/StudentShellBottom.jspf" %>
</body>
</html>
