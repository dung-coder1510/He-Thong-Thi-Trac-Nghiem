<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="adminSection" value="tests"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Chọn câu hỏi | StudentQuiz</title>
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
            <ui:back path="/admin/tests/pool?id=${test.id}" label="Nguồn câu hỏi"/>
            <h1 class="sq-page-title">${excluded ? 'Câu đã loại' : 'Thêm từ ngân hàng'}</h1>
            <p class="text-secondary mb-4"><c:out value="${test.template.title}"/> · <c:out value="${test.subjectName}"/></p>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <c:if test="${not excluded}">
                <p>Câu được thêm sẽ có mặt trong mọi lượt làm đề này.</p>
                <form method="get" action="${pageContext.request.contextPath}/admin/tests/questions" class="d-flex gap-2 mb-4">
                    <input type="hidden" name="id" value="${test.template.id}">
                    <input class="form-control" type="search" name="q" aria-label="Tìm nội dung câu hỏi" placeholder="Tìm nội dung câu hỏi" value="<c:out value='${param.q}'/>">
                    <button class="btn btn-outline-primary" type="submit">Tìm</button>
                </form>
            </c:if>
            <section class="card sq-section-card">
                <c:choose>
                    <c:when test="${empty questionItems}">
                        <p class="card-body text-secondary mb-0">${excluded ? 'Chưa có câu ngân hàng nào bị loại.' : 'Không tìm thấy câu hỏi phù hợp.'}</p>
                    </c:when>
                    <c:otherwise>
                        <div class="list-group list-group-flush">
                            <c:forEach var="item" items="${questionItems}">
                                <div class="list-group-item d-flex flex-wrap align-items-center gap-2">
                                    <div class="flex-grow-1">
                                        <div class="sq-bank-content"><c:out value="${item.version.content}"/></div>
                                        <small class="text-secondary"><c:out value="${item.topicName}" default="Chưa phân chủ đề"/> · <c:out value="${difficultyLabels[item.version.difficulty]}" default="Chưa đặt độ khó"/></small>
                                    </div>
                                    <c:choose>
                                        <c:when test="${not excluded and pinnedQuestionIds.contains(item.version.questionId)}">
                                            <span class="text-secondary">Đã ghim</span>
                                        </c:when>
                                        <c:otherwise>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/tests/questions">
                                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                        <input type="hidden" name="id" value="${test.template.id}">
                                        <input type="hidden" name="versionId" value="${test.id}">
                                        <input type="hidden" name="questionId" value="${item.version.questionId}">
                                        <input type="hidden" name="mode" value="${excluded ? 'excluded' : ''}">
                                        <input type="hidden" name="q" value="<c:out value='${param.q}'/>">
                                        <input type="hidden" name="page" value="${pageNo}">
                                        <button class="btn btn-sm btn-outline-primary" type="submit" name="action" value="${excluded ? 'restore' : 'pin'}">${excluded ? 'Khôi phục theo quy tắc' : 'Ghim vào đề'}</button>
                                    </form>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
                <c:if test="${pageNo gt 1 or hasNext}">
                    <nav class="card-footer d-flex gap-2 align-items-center" aria-label="Phân trang câu hỏi">
                        <c:if test="${pageNo gt 1}">
                            <c:url var="previousPage" value="/admin/tests/questions">
                                <c:param name="id" value="${test.template.id}"/><c:param name="page" value="${pageNo - 1}"/>
                                <c:param name="mode" value="${param.mode}"/><c:param name="q" value="${param.q}"/>
                            </c:url>
                            <a class="btn btn-outline-secondary" href="<c:out value='${previousPage}'/>">Trang trước</a>
                        </c:if>
                        <span class="text-secondary">Trang ${pageNo}</span>
                        <c:if test="${hasNext}">
                            <c:url var="nextPage" value="/admin/tests/questions">
                                <c:param name="id" value="${test.template.id}"/><c:param name="page" value="${pageNo + 1}"/>
                                <c:param name="mode" value="${param.mode}"/><c:param name="q" value="${param.q}"/>
                            </c:url>
                            <a class="btn btn-outline-secondary" href="<c:out value='${nextPage}'/>">Trang sau</a>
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
