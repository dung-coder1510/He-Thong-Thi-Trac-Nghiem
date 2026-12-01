<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Trang tài khoản | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <c:set var="isAdmin" value="${sessionScope.authUser.role eq 'ADMIN'}"/>
    <header class="navbar sq-topbar">
        <div class="container-xl">
            <a class="sq-brand" href="${pageContext.request.contextPath}${isAdmin ? '/admin/home' : '/student/home'}"><span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span></a>
            <div class="d-flex align-items-center gap-2 gap-md-3 ms-auto">
                <span class="badge ${isAdmin ? 'bg-azure-lt' : 'bg-blue-lt'} d-none d-sm-inline-flex">${isAdmin ? 'Quản trị viên' : 'Sinh viên'}</span>
                <form method="post" action="${pageContext.request.contextPath}/logout">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <button class="btn btn-outline-secondary sq-logout" type="submit">Đăng xuất</button>
                </form>
            </div>
        </div>
    </header>
    <c:choose>
        <c:when test="${isAdmin}">
            <div class="container-xl sq-admin">
                <c:set var="adminSection" value="home"/>
                <%@ include file="/WEB-INF/views/admin/shared/navigation.jspf" %>
                <main class="sq-admin-main">
                    <div class="page-pretitle">Quản trị StudentQuiz</div>
                    <h1 class="sq-page-title">Khu vực quản trị</h1>
                    <p class="text-secondary mb-4">Xin chào, <c:out value="${sessionScope.authUser.fullName}"/>.</p>
                    <section class="card sq-section-card" aria-labelledby="admin-exams-title">
                        <div class="card-body">
                            <h2 id="admin-exams-title" class="h2">Tổ chức thi</h2>
                            <div class="d-flex flex-wrap gap-2">
                                <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/exams/edit">Tạo bài thi</a>
                                <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/exam-results">Xem kết quả</a>
                            </div>
                        </div>
                    </section>
                </main>
            </div>
        </c:when>
        <c:otherwise>
            <main class="container-xl sq-student">
                <div class="page-pretitle">Khu vực sinh viên</div>
                <h1 class="sq-page-title">Bài thi của bạn</h1>
                <p class="text-secondary mb-4">Xin chào, <c:out value="${sessionScope.authUser.fullName}"/>.</p>
                <section class="sq-student-hero" aria-labelledby="student-exams-title">
                    <div>
                        <h2 id="student-exams-title">Danh sách bài thi</h2>
                        <p>Xem lịch thi hoặc tiếp tục lượt đang làm.</p>
                        <a class="btn sq-hero-action" href="${pageContext.request.contextPath}/exams">Xem bài thi <span aria-hidden="true">→</span></a>
                    </div>
                </section>
                <section class="card sq-section-card" aria-labelledby="history-title">
                    <div class="card-body">
                        <h2 id="history-title" class="h2 mb-2">Điểm và lượt làm</h2>
                        <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/exams/history">Xem lịch sử làm bài</a>
                    </div>
                </section>
            </main>
        </c:otherwise>
    </c:choose>
    <c:if test="${isAdmin}">
        <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    </c:if>
</body>
</html>
