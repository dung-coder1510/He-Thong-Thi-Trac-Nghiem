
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
<c:set var="pagePath" value="${resultsIndex ? '/admin/exam-results' : '/admin/exams'}"/>
            <div class="d-flex flex-wrap justify-content-between gap-3 align-items-center mb-3">
                <h1 class="sq-page-title mb-0">${resultsIndex ? 'Kết quả bài thi' : 'Bài thi'}</h1>
                <c:if test="${not resultsIndex}">
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/exams/edit">Tạo bài thi</a>
                </c:if>
            </div>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <form method="get" action="${pageContext.request.contextPath}${pagePath}" class="d-flex gap-2 flex-wrap align-items-center mb-3">
                <input class="form-control w-auto flex-grow-1" type="search" aria-label="Tìm bài thi" name="q" placeholder="Tên hoặc mã bài thi" value="<c:out value='${param.q}'/>">
                <c:if test="${not resultsIndex}">
                    <label class="form-check mb-0"><input class="form-check-input" type="checkbox" name="archived" value="1" <c:if test="${param.archived eq '1'}">checked</c:if>><span class="form-check-label">Gồm bài lưu trữ</span></label>
                </c:if>
                <button class="btn btn-outline-primary" type="submit">Tìm</button>
            </form>
            <section class="card sq-section-card" aria-label="Danh sách bài thi">
                <c:choose>
                    <c:when test="${empty items}"><p class="card-body mb-0 text-secondary">Không có bài thi phù hợp.</p></c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-vcenter card-table">
                                <thead><tr><th>Bài thi</th><th>Lịch nhận lượt</th><th>Trạng thái</th><th><span class="visually-hidden">Thao tác</span></th></tr></thead>
                                <tbody>
                                    <c:forEach var="item" items="${items}">
                                        <tr>
                                            <th scope="row">
                                                <c:out value="${item.title}"/>
                                                <span class="d-block small text-secondary"><c:out value="${item.code}"/> · ${item.accessMode eq 'PUBLIC' ? 'Công khai' : 'Có mật khẩu'}</span>
                                            </th>
                                            <td>
                                                <c:choose><c:when test="${not empty item.opensAt}">${item.opensLabel}<br><small class="text-secondary">${item.closesLabel}</small></c:when><c:otherwise>Chưa đặt lịch</c:otherwise></c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${item.status eq 'PUBLISHED'}"><span class="badge bg-green-lt">Đã phát hành</span></c:when>
                                                    <c:when test="${item.status eq 'CLOSED'}"><span class="badge bg-azure-lt">Đã đóng</span></c:when>
                                                    <c:when test="${item.status eq 'ARCHIVED'}"><span class="badge bg-secondary-lt">Lưu trữ</span></c:when>
                                                    <c:otherwise><span class="badge bg-yellow-lt">Bản nháp</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="d-flex gap-2 flex-wrap">
                                                    <c:if test="${not resultsIndex}">
                                                        <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/exams/edit?id=${item.id}">${item.status eq 'DRAFT' or item.status eq 'PUBLISHED' ? 'Chỉnh sửa' : 'Chi tiết'}</a>
                                                    </c:if>
                                                    <c:if test="${item.status ne 'DRAFT'}">
                                                        <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/exams/results?id=${item.id}">Xem điểm</a>
                                                    </c:if>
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
            <%@ include file="/WEB-INF/views/shared/pagination.jspf" %>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>

</body>
</html>
