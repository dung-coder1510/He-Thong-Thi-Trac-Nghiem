
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Kết quả bài thi | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <header class="navbar sq-topbar">
        <div class="container-xl">
            <a class="sq-brand" href="${pageContext.request.contextPath}/admin/home">
                <span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span>
            </a>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="ms-auto">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <button class="btn btn-outline-secondary sq-logout" type="submit">Đăng xuất</button>
            </form>
        </div>
    </header>
    <div class="container-xl sq-admin">
        <%@ include file="/WEB-INF/views/admin/shared/navigation.jspf" %>
        <main class="sq-admin-main">
<c:set var="pagePath" value="/admin/exams/results"/>
            <c:choose>
                <c:when test="${empty studentId}"><ui:back path="/admin/exam-results" label="Kết quả bài thi"/></c:when>
                <c:otherwise><ui:back path="/admin/exams/results?id=${exam.id}" label="Bảng điểm"/></c:otherwise>
            </c:choose>
            <h1 class="sq-page-title">${empty studentId ? 'Thống kê điểm' : 'Các lượt làm của sinh viên'}</h1>
            <p class="text-secondary mb-4"><c:out value="${exam.title}"/></p>
            <c:choose>
                <c:when test="${empty studentId}">
                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <section class="card sq-section-card h-100">
                                <div class="card-body">
                                    <h2 class="h3">Sinh viên</h2>
                                    <dl class="mb-0">
                                        <dt>Đã bắt đầu</dt><dd>${totals.studentCount}</dd>
                                        <dt>Đã hoàn tất ít nhất một lượt</dt><dd>${totals.studentFinished}</dd>
                                        <dt>Trung bình điểm cao nhất của mỗi sinh viên</dt><dd class="mb-0"><c:out value="${totals.studentAverage}" default="—"/></dd>
                                    </dl>
                                </div>
                            </section>
                        </div>
                        <div class="col-md-6">
                            <section class="card sq-section-card h-100">
                                <div class="card-body">
                                    <h2 class="h3">Lượt khách</h2>
                                    <dl class="mb-0">
                                        <dt>Đã bắt đầu</dt><dd>${totals.guestStarted}</dd>
                                        <dt>Đã kết thúc</dt><dd>${totals.guestFinished} · ${totals.guestExpired} lượt hết giờ</dd>
                                        <dt>Điểm trung bình</dt><dd class="mb-0"><c:out value="${totals.guestAverage}" default="—"/></dd>
                                    </dl>
                                </div>
                            </section>
                        </div>
                    </div>
                    <form method="get" action="${pageContext.request.contextPath}/admin/exams/results" class="d-flex gap-2 mb-3">
                        <input type="hidden" name="id" value="${exam.id}">
                        <input class="form-control" type="search" name="q" aria-label="Tìm sinh viên" placeholder="Họ tên hoặc tên đăng nhập" value="<c:out value='${param.q}'/>">
                        <button class="btn btn-outline-primary" type="submit">Tìm</button>
                    </form>
                    <section class="card sq-section-card" aria-label="Bảng điểm sinh viên">
                        <c:choose>
                            <c:when test="${empty items}"><p class="card-body mb-0 text-secondary">Không có lượt của sinh viên phù hợp.</p></c:when>
                            <c:otherwise>
                                <div class="table-responsive">
                                    <table class="table table-vcenter card-table">
                                        <thead><tr><th>Sinh viên</th><th>Lượt hoàn tất</th><th>Điểm cao nhất / 10</th><th>Trạng thái</th><th></th></tr></thead>
                                        <tbody>
                                            <c:forEach var="student" items="${items}">
                                                <tr>
                                                    <th scope="row"><c:out value="${student.fullName}"/><small class="d-block text-secondary"><c:out value="${student.username}"/></small></th>
                                                    <td>${student.finished} / ${student.started}</td>
                                                    <td><c:out value="${student.bestScore}" default="—"/></td>
                                                    <td>${student.active ? 'Đang làm' : 'Đã kết thúc'}</td>
                                                    <td><a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/exams/results?id=${exam.id}&amp;studentId=${student.id}">Xem từng lượt</a></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </section>
                </c:when>
                <c:otherwise>
                    <section class="card sq-section-card" aria-label="Lượt làm của sinh viên">
                        <div class="table-responsive">
                            <table class="table table-vcenter card-table">
                                <thead><tr><th>Lượt</th><th>Bắt đầu</th><th>Kết thúc</th><th>Trạng thái</th><th>Điểm / 10</th></tr></thead>
                                <tbody>
                                    <c:forEach var="attempt" items="${items}">
                                        <tr><th scope="row">${attempt.attemptNo}</th><td>${attempt.startedLabel}</td><td>${empty attempt.finishedAt ? '—' : attempt.finishedLabel}</td>
                                            <td>${attempt.status eq 'IN_PROGRESS' ? 'Đang làm' : (attempt.status eq 'EXPIRED' ? 'Hết giờ' : 'Đã nộp')}</td><td><c:out value="${attempt.score}" default="—"/></td></tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </section>
                </c:otherwise>
            </c:choose>
            <%@ include file="/WEB-INF/views/shared/pagination.jspf" %>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>

</body>
</html>
