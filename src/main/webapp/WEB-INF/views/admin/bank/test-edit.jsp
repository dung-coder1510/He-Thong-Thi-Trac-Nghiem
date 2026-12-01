<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="adminSection" value="tests"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Sửa đề | StudentQuiz</title>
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
            <h1 class="sq-page-title">Sửa đề</h1>
            <p class="text-secondary mb-4">Phiên bản hiện tại ${test.version.versionNo}. Khi lưu, hệ thống giữ lại quy tắc của phiên bản cũ.</p>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <section class="card sq-section-card">
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/admin/tests/edit" class="d-grid gap-3">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="id" value="${test.template.id}">
                        <input type="hidden" name="versionId" value="<c:out value='${formVersion}'/>">
                        <div>
                            <label class="form-label" for="test-title">Tên đề</label>
                            <input class="form-control" id="test-title" name="title" required maxlength="200" value="<c:out value='${formTitle}'/>">
                        </div>
                        <div>
                            <label class="form-label" for="test-description">Mô tả (tùy chọn)</label>
                            <textarea class="form-control" id="test-description" name="description" rows="2"><c:out value="${formDescription}"/></textarea>
                        </div>
                        <div class="row g-3">
                            <div class="col-sm">
                                <label class="form-label" for="test-subject">Môn học</label>
                                <input class="form-control" id="test-subject" value="<c:out value='${test.subjectName}'/>" readonly>
                            </div>
                            <div class="col-sm">
                                <label class="form-label" for="test-topic">Chủ đề</label>
                                <select class="form-select" id="test-topic" name="topicId">
                                    <option value="">Tất cả chủ đề</option>
                                    <c:forEach var="topic" items="${topics}">
                                        <option value="${topic.id}" <c:if test="${topic.id eq selectedTopicId}">selected</c:if>><c:out value="${topic.name}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                        </div>
                        <div class="row g-3">
                            <div class="col-sm">
                                <label class="form-label" for="test-difficulty">Độ khó</label>
                                <select class="form-select" id="test-difficulty" name="difficulty">
                                    <option value="">Mọi độ khó</option>
                                    <c:forEach var="difficulty" items="${difficultyLabels}">
                                        <option value="${difficulty.key}" <c:if test="${difficulty.key eq formDifficulty}">selected</c:if>><c:out value="${difficulty.value}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-sm">
                                <label class="form-label" for="test-count">Số câu cần rút</label>
                                <input class="form-control" id="test-count" name="questionCount" type="number" min="1" max="65535" required value="<c:out value='${formCount}'/>">
                            </div>
                        </div>
                        <div class="d-flex flex-wrap gap-2">
                            <button class="btn btn-primary" type="submit">Lưu phiên bản mới</button>
                            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tests/pool?id=${test.id}">Quản lý câu hỏi trong đề</a>
                        </div>
                    </form>
                </div>
            </section>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-bank.js"></script>
</body>
</html>
