<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="adminSection" value="tests"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Nguồn câu hỏi | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <header class="navbar sq-topbar">
        <div class="container-xl">
            <a class="sq-brand" href="${pageContext.request.contextPath}/admin/home"><span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span></a>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="ms-auto">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <button class="btn btn-outline-secondary sq-logout" type="submit">Đăng xuất</button>
            </form>
        </div>
    </header>
    <div class="container-xl sq-admin">
        <%@ include file="/WEB-INF/views/admin/shared/navigation.jspf" %>
        <main class="sq-admin-main">
            <ui:back path="/admin/tests" label="Ngân hàng đề"/>
            <h1 class="sq-page-title">Nguồn câu hỏi</h1>
            <p class="text-secondary mb-3"><c:out value="${test.template.title}"/> · Phiên bản ${test.version.versionNo}</p>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <p>Mỗi lượt gồm ${test.rule.questionCount} câu. Hệ thống luôn lấy các câu đã ghim rồi rút ngẫu nhiên số câu còn lại theo quy tắc.</p>
            <div class="d-flex flex-wrap gap-2 mb-4">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/tests/edit?id=${test.template.id}">Sửa đề</a>
                <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/tests/preview?id=${test.id}">Rút thử</a>
            </div>
            <c:if test="${editablePool}">
                <div class="d-flex flex-wrap gap-2 mb-4">
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/tests/questions?id=${test.template.id}">Thêm từ ngân hàng</a>
                    <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/tests/questions/edit?id=${test.template.id}">Soạn câu mới</a>
                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tests/questions?id=${test.template.id}&amp;mode=excluded">Câu đã loại</a>
                </div>
            </c:if>
            <section class="card sq-section-card mb-4">
                <div class="card-body">
                    <h2 class="h3 mb-3">Quy tắc rút câu</h2>
                    <div class="d-flex flex-wrap gap-2">
                        <span class="badge bg-blue-lt"><c:out value="${test.subjectName}"/></span>
                        <c:if test="${not empty test.rule}">
                            <span class="badge bg-blue-lt"><c:out value="${test.topicName}" default="Tất cả chủ đề"/></span>
                            <span class="badge bg-blue-lt"><c:out value="${difficultyLabels[test.rule.difficulty]}" default="Mọi độ khó"/></span>
                            <span class="badge bg-blue-lt">${test.rule.questionCount} câu</span>
                        </c:if>
                    </div>
                    <c:if test="${not empty test.template.description}"><p class="text-secondary mt-3 mb-0"><c:out value="${test.template.description}"/></p></c:if>
                </div>
            </section>
            <section class="card sq-section-card" aria-labelledby="pool-title">
                <div class="card-header"><h2 class="card-title" id="pool-title">${eligibleCount} câu đủ điều kiện</h2></div>
                <c:choose>
                    <c:when test="${empty questionItems}"><p class="card-body text-secondary mb-0">Trang này chưa có câu hỏi đủ điều kiện.</p></c:when>
                    <c:otherwise>
                        <%@ include file="test-question-items.jspf" %>
                    </c:otherwise>
                </c:choose>
                <c:if test="${pageNo gt 1 or hasNext}">
                    <nav class="card-footer d-flex align-items-center gap-2" aria-label="Phân trang câu hỏi">
                        <c:if test="${pageNo gt 1}">
                            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tests/pool?id=${test.id}&amp;page=${pageNo - 1}">Trang trước</a>
                        </c:if>
                        <span class="text-secondary">Trang ${pageNo}</span>
                        <c:if test="${hasNext}">
                            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tests/pool?id=${test.id}&amp;page=${pageNo + 1}">Trang sau</a>
                        </c:if>
                    </nav>
                </c:if>
            </section>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-bank.js"></script>
</body>
</html>
