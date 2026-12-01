<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="adminSection" value="tests"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Ngân hàng đề | StudentQuiz</title>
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
            <h1 class="sq-page-title">Ngân hàng đề</h1>
            <p class="text-secondary mb-4">Tạo đề bằng quy tắc rút ngẫu nhiên từ những câu đã sẵn sàng trong Ngân hàng câu hỏi.</p>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <section class="card sq-section-card mb-4">
                <div class="card-body">
                    <h2 class="h3 mb-3">Tạo đề rút ngẫu nhiên</h2>
                    <c:choose>
                        <c:when test="${empty subjects}"><p class="mb-0">Hãy <a href="${pageContext.request.contextPath}/admin/subjects">tạo môn học</a> và thêm câu hỏi trước.</p></c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/admin/tests" class="d-grid gap-3">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <div><label class="form-label" for="test-title">Tên đề</label><input class="form-control" id="test-title" name="title" required maxlength="200" value="<c:out value='${param.title}'/>"></div>
                                <div><label class="form-label" for="test-description">Mô tả (tùy chọn)</label><textarea class="form-control" id="test-description" name="description" rows="2"><c:out value="${param.description}"/></textarea></div>
                                <div class="row g-3" data-topic-picker>
    <div class="col-sm">
        <label class="form-label" for="test-subject">Môn học</label>
        
        <select class="form-select" id="test-subject" name="subjectId" data-subject required >
            <option value="">Chọn môn học</option>
            <c:forEach var="subject" items="${subjects}">
                <c:if test="${subject.active or subject.id.toString() eq param.subjectId}">
                    <option value="${subject.id}" <c:if test="${subject.id.toString() eq param.subjectId}">selected</c:if>><c:out value="${subject.name}"/></option>
                </c:if>
            </c:forEach>
        </select>
    </div>
    <div class="col-sm">
        <label class="form-label" for="test-topic">Chủ đề</label>
        <select class="form-select" id="test-topic" name="topicId" data-topic>
            <option value="">Tất cả chủ đề</option>
            <c:forEach var="topic" items="${topics}">
                <c:if test="${topic.active or topic.id.toString() eq param.topicId}">
                    <option value="${topic.id}" data-subject-id="${topic.subjectId}"
                        <c:if test="${topic.id.toString() eq param.topicId}">selected</c:if>><c:out value="${topic.name}"/></option>
                </c:if>
            </c:forEach>
        </select>
    </div>
</div>
                                <div class="row g-3">
                                    <div class="col-sm"><div>
    <label class="form-label" for="test-difficulty">Độ khó</label>
    <select class="form-select" id="test-difficulty" name="difficulty">
        <option value="">Mọi độ khó</option>
        <option value="EASY" <c:if test="${param.difficulty eq 'EASY'}">selected</c:if>>Dễ</option>
        <option value="MEDIUM" <c:if test="${param.difficulty eq 'MEDIUM'}">selected</c:if>>Trung bình</option>
        <option value="HARD" <c:if test="${param.difficulty eq 'HARD'}">selected</c:if>>Khó</option>
    </select>
</div></div>
                                    <div class="col-sm"><label class="form-label" for="test-count">Số câu cần rút</label><input class="form-control" id="test-count" name="questionCount" type="number" min="1" max="65535" required value="<c:out value='${param.questionCount}'/>"></div>
                                </div>
                                <div><button class="btn btn-primary" type="submit">Tạo đề</button></div>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>
            </section>
            <section class="card sq-section-card" aria-label="Danh sách đề">
                <div class="card-header"><h2 class="card-title">Đề đã tạo</h2></div>
                <c:choose>
                    <c:when test="${empty testItems}"><p class="card-body text-secondary mb-0">Chưa có đề nào.</p></c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-vcenter card-table">
                                <thead><tr><th>Đề</th><th>Môn học</th><th>Quy tắc</th><th></th></tr></thead>
                                <tbody><c:forEach var="item" items="${testItems}">
                                    <tr>
                                        <td><strong><c:out value="${item.template.title}"/></strong><small class="d-block text-secondary">Phiên bản ${item.version.versionNo}</small></td>
                                        <td><c:out value="${item.subjectName}"/></td>
                                        <td><c:choose>
                                            <c:when test="${not empty item.rule}">${item.rule.questionCount} câu · <c:out value="${item.topicName}" default="Tất cả chủ đề"/></c:when>
                                            <c:otherwise>Đề cố định</c:otherwise>
                                        </c:choose></td>
                                        <td><c:if test="${item.version.selectionMode eq 'RANDOM' and item.version.status eq 'READY' and not empty item.rule}">
                                            <div class="d-flex flex-wrap gap-1">
                                                <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/tests/pool?id=${item.id}">Quản lý câu hỏi</a>
                                                <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tests/preview?id=${item.id}">Rút thử</a>
                                                <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/admin/tests/edit?id=${item.template.id}">Sửa đề</a>
                                            </div>
                                        </c:if></td>
                                    </tr>
                                </c:forEach></tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-bank.js"></script>
</body>
</html>
