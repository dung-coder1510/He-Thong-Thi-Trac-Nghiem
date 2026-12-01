<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="adminSection" value="questions"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Ngân hàng câu hỏi | StudentQuiz</title>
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
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <h1 class="sq-page-title">Ngân hàng câu hỏi</h1>
                <div class="d-flex flex-wrap gap-2">
                    <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/questions/import">Nhập từ Excel</a>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/questions/edit">Thêm câu hỏi</a>
                </div>
            </div>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <section class="card sq-section-card mb-4">
                <div class="card-body">
                    <form method="get" action="${pageContext.request.contextPath}/admin/questions" class="d-grid gap-3">
                        <div><label class="form-label" for="search-question">Tìm theo nội dung</label><input class="form-control" id="search-question" name="q" value="<c:out value='${param.q}'/>"></div>
                        <div class="row g-3" data-topic-picker>
    <div class="col-sm">
        <label class="form-label" for="filter-subject">Môn học</label>
        
        <select class="form-select" id="filter-subject" name="subjectId" data-subject  >
            <option value="">Tất cả môn học</option>
            <c:forEach var="subject" items="${subjects}">
                
                    <option value="${subject.id}" <c:if test="${subject.id.toString() eq param.subjectId}">selected</c:if>><c:out value="${subject.name}"/></option>
                
            </c:forEach>
        </select>
    </div>
    <div class="col-sm">
        <label class="form-label" for="filter-topic">Chủ đề</label>
        <select class="form-select" id="filter-topic" name="topicId" data-topic>
            <option value="">Tất cả chủ đề</option>
            <c:forEach var="topic" items="${topics}">
                
                    <option value="${topic.id}" data-subject-id="${topic.subjectId}"
                        <c:if test="${topic.id.toString() eq param.topicId}">selected</c:if>><c:out value="${topic.name}"/></option>
                
            </c:forEach>
        </select>
    </div>
</div>
                        <div><button type="submit" class="btn btn-primary">Lọc câu hỏi</button> <a href="${pageContext.request.contextPath}/admin/questions" class="btn btn-outline-secondary">Xóa bộ lọc</a></div>
                    </form>
                </div>
            </section>
            <section class="card sq-section-card" aria-label="Danh sách câu hỏi">
                <c:choose>
                    <c:when test="${empty questionItems}"><p class="card-body mb-0 text-secondary">Chưa có câu hỏi phù hợp.</p></c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-vcenter card-table">
                                <thead><tr><th>Câu hỏi</th><th>Môn học / Chủ đề</th><th>Độ khó</th><th></th></tr></thead>
                                <tbody>
                                    <c:forEach var="item" items="${questionItems}">
                                        <tr>
                                            <td><div class="sq-bank-content"><c:out value="${item.version.content}"/></div><small class="text-secondary">Phiên bản ${item.version.versionNo} · ${item.version.questionType eq 'MULTIPLE_CHOICE' ? 'Nhiều đáp án đúng' : 'Một đáp án đúng'}</small></td>
                                            <td><c:out value="${item.subjectName}"/><small class="d-block text-secondary"><c:out value="${item.topicName}" default="Chưa phân chủ đề"/></small></td>
                                            <td><c:out value="${difficultyLabels[item.version.difficulty]}" default="Chưa đặt"/></td>
                                            <td><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/questions/edit?id=${item.version.questionId}">Sửa</a></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
                <c:if test="${pageNo gt 1 or hasNext}">
                    <div class="card-footer d-flex flex-wrap align-items-center gap-2">
                        <span class="text-secondary me-auto">Trang ${pageNo}</span>
                        <c:if test="${pageNo gt 1}"><c:url var="previous" value="/admin/questions">
                            <c:param name="q" value="${param.q}"/><c:param name="subjectId" value="${param.subjectId}"/><c:param name="topicId" value="${param.topicId}"/><c:param name="page" value="${pageNo - 1}"/>
                        </c:url><a class="btn btn-outline-secondary" href="<c:out value='${previous}'/>">Trang trước</a></c:if>
                        <c:if test="${hasNext}"><c:url var="next" value="/admin/questions">
                            <c:param name="q" value="${param.q}"/><c:param name="subjectId" value="${param.subjectId}"/><c:param name="topicId" value="${param.topicId}"/><c:param name="page" value="${pageNo + 1}"/>
                        </c:url><a class="btn btn-outline-secondary" href="<c:out value='${next}'/>">Trang sau</a></c:if>
                    </div>
                </c:if>
            </section>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-bank.js"></script>
</body>
</html>
