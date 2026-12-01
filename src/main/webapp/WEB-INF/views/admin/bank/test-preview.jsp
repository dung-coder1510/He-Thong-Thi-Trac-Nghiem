<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="adminSection" value="tests"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Rút thử câu hỏi | StudentQuiz</title>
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
            <c:choose>
                <c:when test="${not empty test.rule and test.version.selectionMode eq 'RANDOM' and test.version.status eq 'READY'}">
                    <ui:back path="/admin/tests/pool?id=${test.id}" label="Nguồn câu hỏi"/>
                </c:when>
                <c:otherwise><ui:back path="/admin/tests" label="Ngân hàng đề"/></c:otherwise>
            </c:choose>
            <h1 class="sq-page-title"><c:out value="${test.template.title}"/></h1>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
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
            <c:if test="${not empty test.rule and test.version.selectionMode eq 'RANDOM' and test.version.status eq 'READY'}">
                <div class="d-flex flex-wrap gap-2 mb-4">
                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tests/edit?id=${test.template.id}">Sửa đề</a>
                </div>
            </c:if>
            <c:if test="${not empty questionItems}">
                <section class="card sq-section-card" aria-labelledby="drawn-title">
                    <div class="card-header flex-wrap gap-2">
                        <h2 class="card-title" id="drawn-title">Bộ câu rút thử</h2>
                        <a class="btn btn-outline-primary ms-auto" href="${pageContext.request.contextPath}/admin/tests/preview?id=${test.id}">Rút lại</a>
                    </div>
                    <%@ include file="test-question-items.jspf" %>
                </section>
                <p class="text-secondary mt-3">Bộ câu rút thử dùng để kiểm tra quy tắc. Có thể dùng đề này cho nhiều bài kiểm tra.</p>
            </c:if>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-bank.js"></script>
</body>
</html>
