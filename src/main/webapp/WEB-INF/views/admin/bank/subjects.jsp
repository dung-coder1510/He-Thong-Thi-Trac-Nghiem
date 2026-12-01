<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="adminSection" value="subjects"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Môn học | StudentQuiz</title>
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
            <h1 class="sq-page-title">Môn học và chủ đề</h1>
            <p class="text-secondary mb-4">Tạo danh mục để phân loại câu hỏi và cấu hình đề rút ngẫu nhiên.</p>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <div class="row g-3 mb-4">
                <div class="col-lg-6">
                    <section class="card sq-section-card">
    <div class="card-body">
        <h2 class="h3 mb-3">Thêm môn học</h2>
        <form method="post" action="${pageContext.request.contextPath}/admin/subjects" class="d-grid gap-3">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="action" value="addSubject">
                        <div><label for="subject-name" class="form-label">Tên môn</label><input id="subject-name" class="form-control" name="name" required maxlength="150" value="<c:out value='${param.name}'/>"></div>
                        <p class="form-hint mb-0">Hệ thống tự sinh mã môn khi lưu.</p>
                        <div><button class="btn btn-primary" type="submit">Thêm môn</button></div>
                    </form>
    </div>
</section>
                </div>
                <div class="col-lg-6">
                    <section class="card sq-section-card">
    <div class="card-body">
        <h2 class="h3 mb-3">Thêm chủ đề</h2>
        <form method="post" action="${pageContext.request.contextPath}/admin/subjects" class="d-grid gap-3">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="action" value="addTopic">
                        <div><label for="topic-subject" class="form-label">Môn học</label>
                            <select id="topic-subject" class="form-select" name="subjectId" required>
                                <option value="">Chọn môn học</option>
                                <c:forEach var="subject" items="${subjects}"><c:if test="${subject.active}">
                                    <option value="${subject.id}" <c:if test="${subject.id.toString() eq param.subjectId}">selected</c:if>><c:out value="${subject.name}"/></option>
                                </c:if></c:forEach>
                            </select>
                        </div>
                        <div><label for="topic-name" class="form-label">Tên chủ đề</label><input id="topic-name" class="form-control" name="topicName" required maxlength="150" value="<c:out value='${param.topicName}'/>"></div>
                        <div><button class="btn btn-primary" type="submit">Thêm chủ đề</button></div>
                    </form>
    </div>
</section>
                </div>
            </div>
            <section class="card sq-section-card">
    <div class="card-body">
        <h2 class="h3 mb-3">Danh mục hiện có</h2>
        <c:if test="${empty subjects}"><p class="text-secondary mb-0">Chưa có môn học.</p></c:if>
                <c:if test="${not empty subjects}">
                    <ul class="list-group list-group-flush">
                        <c:forEach var="subject" items="${subjects}">
                            <li class="list-group-item px-0">
                                <strong><c:out value="${subject.name}"/></strong> <span class="badge bg-blue-lt"><c:out value="${subject.code}"/></span>
                                <c:if test="${not subject.active}"><span class="badge bg-secondary-lt">Ngừng hoạt động</span></c:if>
                                <div class="d-flex flex-wrap gap-2 mt-2">
                                    <c:forEach var="topic" items="${topics}"><c:if test="${topic.subjectId eq subject.id}">
                                        <span class="badge bg-secondary-lt"><c:out value="${topic.name}"/><c:if test="${not topic.active}"> · Ngừng hoạt động</c:if></span>
                                    </c:if></c:forEach>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:if>
    </div>
</section>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-bank.js"></script>
</body>
</html>
