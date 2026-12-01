
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Bài thi | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/views/exam/live/header.jspf" %>
    <main class="container-xl sq-student">
        <c:set var="pagePath" value="/exams"/>
        <c:if test="${sessionScope.authUser.role eq 'STUDENT'}">
            <ui:back path="/student/home" label="Trang chủ"/>
        </c:if>
        <h1 class="sq-page-title">Bài thi</h1>
        <%@ include file="/WEB-INF/views/exam/live/active.jspf" %>
        <form method="get" action="${pageContext.request.contextPath}/exams" class="d-flex gap-2 mb-4">
            <input class="form-control" type="search" name="q" aria-label="Tìm bài thi" placeholder="Tên hoặc mã bài thi" value="<c:out value='${param.q}'/>">
            <button class="btn btn-outline-primary" type="submit">Tìm</button>
        </form>
        <c:choose>
            <c:when test="${empty items}">
                <section class="card sq-section-card"><p class="card-body text-secondary mb-0">Chưa có bài thi phù hợp.</p></section>
            </c:when>
            <c:otherwise>
                <div class="row g-3">
                    <c:forEach var="item" items="${items}">
                        <div class="col-md-6">
                            <article class="card sq-section-card h-100">
                                <div class="card-body d-grid gap-2">
                                    <div class="d-flex flex-wrap gap-2">
                                        <span class="badge bg-blue-lt">${item.accessMode eq 'PUBLIC' ? 'Công khai' : 'Có mật khẩu'}</span>
                                        <c:if test="${item.allowGuests}"><span class="badge bg-azure-lt">Có lượt khách</span></c:if>
                                    </div>
                                    <h2 class="h3 mb-0"><c:out value="${item.title}"/></h2>
                                    <p class="text-secondary mb-0">${item.durationMinutes} phút mỗi lượt · Tối đa ${item.maxAttempts} lượt</p>
                                    <p class="text-secondary mb-1">Mở lúc ${item.opensLabel}<c:if test="${not empty item.closesAt}"> · Đến ${item.closesLabel}</c:if></p>
                                    <div><a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/exams?id=${item.id}">Xem bài thi</a></div>
                                </div>
                            </article>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
        <%@ include file="/WEB-INF/views/shared/pagination.jspf" %>
    </main>
</body>
</html>
