<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Danh sách lớp học phần | Hệ Thống Thi Trắc Nghiệm</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/guest.css?v=20261203-6">
</head>
<body class="guest-body">
<c:set var="guestPage" value="classes"/>
<%@ include file="/WEB-INF/views/shared/GuestHeader.jspf" %>

<c:choose>
<c:when test="${not showClassList}">
    <%@ include file="/WEB-INF/views/public/GuestCatalog.jspf" %>
</c:when>
<c:otherwise>
<c:forEach var="k" items="${khoaList}">
    <c:if test="${param.khoaId eq k.id.toString()}"><c:set var="selectedFaculty" value="${k}"/></c:if>
</c:forEach>
<c:forEach var="hk" items="${hocKyList}">
    <c:if test="${param.hocKyId eq hk.id.toString()}"><c:set var="selectedSemester" value="${hk}"/></c:if>
</c:forEach>
<div class="guest-page-heading">
    <nav class="guest-breadcrumb" aria-label="Đường dẫn">
        <a href="${pageContext.request.contextPath}/lop-hoc-phan">Danh mục lớp học phần</a>
        <span aria-hidden="true">/</span>
        <span><c:choose><c:when test="${not empty selectedSemester}"><c:out value="${selectedSemester.tenHocKy}"/> <c:if test="${not empty selectedSemester.namHoc}">(<c:out value="${selectedSemester.namHoc}"/>)</c:if></c:when><c:otherwise>Danh sách lớp</c:otherwise></c:choose></span>
    </nav>
    <h1><c:choose><c:when test="${not empty selectedFaculty}"><c:out value="${selectedFaculty.tenKhoa}"/></c:when><c:otherwise>Lớp học phần</c:otherwise></c:choose></h1>
</div>

<section class="guest-course-panel" aria-label="Danh sách lớp học phần">
    <form method="get" action="${pageContext.request.contextPath}/lop-hoc-phan" class="guest-course-toolbar" aria-label="Tìm kiếm lớp học phần">
        <input type="hidden" name="view" value="classes">
        <c:if test="${not empty selectedSemester}"><input type="hidden" name="hocKyId" value="${selectedSemester.id}"></c:if>
        <c:if test="${not empty param.khoaHocId}"><input type="hidden" name="khoaHocId" value="<c:out value='${param.khoaHocId}'/>"></c:if>
        <c:if test="${not empty param.hocPhanId}"><input type="hidden" name="hocPhanId" value="<c:out value='${param.hocPhanId}'/>"></c:if>
        <div class="guest-course-search">
            <input id="guest-search" class="guest-input" type="search" name="q" value="<c:out value='${param.q}'/>" aria-label="Tìm kiếm lớp học phần" placeholder="Tìm kiếm lớp học phần">
            <button type="submit" class="guest-btn guest-btn-primary" aria-label="Tìm kiếm">
                <svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.75" stroke-linecap="round"><circle cx="10.5" cy="10.5" r="6.5"/><path d="m16 16 4 4"/></svg>
            </button>
        </div>
        <div class="guest-course-category">
            <label for="guest-faculty">Khoa</label>
            <select id="guest-faculty" name="khoaId" class="guest-input" data-catalog-filter>
                <option value="">Tất cả khoa</option>
                <c:forEach var="k" items="${khoaList}">
                    <option value="${k.id}" ${param.khoaId eq k.id.toString() ? 'selected' : ''}><c:out value="${k.tenKhoa}"/></option>
                </c:forEach>
            </select>
        </div>
    </form>
    <ul class="guest-course-list">
        <c:if test="${empty lopList}">
            <li class="guest-course-empty">Không có lớp học phần phù hợp.</li>
        </c:if>
        <c:forEach var="lop" items="${lopList}">
            <li class="guest-course-row">
                <svg class="guest-course-icon" aria-hidden="true" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>
                <span class="guest-course-title"><c:out value="${lop.tenLopHocPhan}"/> <span class="guest-course-code"><c:out value="${lop.maHocPhan}"/></span></span>
            </li>
        </c:forEach>
    </ul>
</section>

</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/shared/GuestFooter.jspf" %>
<script defer src="${pageContext.request.contextPath}/assets/js/guest.js?v=20261203-6"></script>
</body>
</html>
