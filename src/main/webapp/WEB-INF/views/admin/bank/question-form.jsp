<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="adminSection" value="${testQuestionForm ? 'tests' : 'questions'}"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Câu hỏi | StudentQuiz</title>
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
                <c:when test="${testQuestionForm}">
                    <ui:back path="/admin/tests/pool?id=${test.id}" label="Nguồn câu hỏi"/>
                    <h1 class="sq-page-title mb-3">${empty sourceId ? 'Soạn câu mới trong đề' : 'Sửa câu trong đề'}</h1>
                    <p class="text-secondary">Câu này sẽ được ghim trong phiên bản mới của đề <strong><c:out value="${test.template.title}"/></strong>.</p>
                </c:when>
                <c:otherwise>
                    <ui:back path="/admin/questions" label="Ngân hàng câu hỏi"/>
                    <h1 class="sq-page-title mb-3">${empty formId ? 'Thêm câu hỏi' : 'Chỉnh sửa câu hỏi'}</h1>
                    <c:if test="${not empty formId}"><p class="text-secondary">Khi lưu, hệ thống tạo một phiên bản mới của câu hỏi.</p></c:if>
                </c:otherwise>
            </c:choose>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <c:choose>
                <c:when test="${empty subjects}"><div class="alert alert-info">Hãy thêm một môn học trước. <a href="${pageContext.request.contextPath}/admin/subjects">Mở danh mục môn học</a></div></c:when>
                <c:otherwise>
                    <section class="card sq-section-card">
                        <div class="card-body">
                            <form class="d-grid gap-3" method="post" action="${pageContext.request.contextPath}${testQuestionForm ? '/admin/tests/questions/edit' : '/admin/questions/edit'}">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <c:choose>
                                    <c:when test="${testQuestionForm}">
                                        <input type="hidden" name="id" value="${test.template.id}">
                                        <input type="hidden" name="questionId" value="${sourceId}">
                                        <input type="hidden" name="versionId" value="<c:out value='${formVersion}'/>">
                                    </c:when>
                                    <c:otherwise>
                                        <input type="hidden" name="id" value="<c:out value='${formId}'/>">
                                        <input type="hidden" name="versionNo" value="<c:out value='${formVersion}'/>">
                                    </c:otherwise>
                                </c:choose>
                                <div class="row g-3" data-topic-picker>
    <div class="col-sm">
        <label class="form-label" for="question-subject">Môn học</label>
        <c:if test="${not empty formId}"><input type="hidden" name="subjectId" value="<c:out value='${formSubjectId}'/>"></c:if>
        <select class="form-select" id="question-subject" name="subjectId" data-subject required <c:if test="${not empty formId or testQuestionForm}">disabled</c:if>>
            <option value="">Chọn môn học</option>
            <c:forEach var="subject" items="${subjects}">
                <c:if test="${subject.active or subject.id.toString() eq formSubjectId}">
                    <option value="${subject.id}" <c:if test="${subject.id.toString() eq formSubjectId}">selected</c:if>><c:out value="${subject.name}"/></option>
                </c:if>
            </c:forEach>
        </select>
    </div>
    <div class="col-sm">
        <label class="form-label" for="question-topic">Chủ đề</label>
        <select class="form-select" id="question-topic" name="topicId" data-topic>
            <option value="">Chưa phân chủ đề</option>
            <c:forEach var="topic" items="${topics}">
                <c:if test="${topic.active or topic.id.toString() eq formTopicId}">
                    <option value="${topic.id}" data-subject-id="${topic.subjectId}"
                        <c:if test="${topic.id.toString() eq formTopicId}">selected</c:if>><c:out value="${topic.name}"/></option>
                </c:if>
            </c:forEach>
        </select>
    </div>
</div>
                                <div>
    <label class="form-label" for="question-difficulty">Độ khó</label>
    <select class="form-select" id="question-difficulty" name="difficulty">
        <option value="">Chưa đặt độ khó</option>
        <option value="EASY" <c:if test="${formDifficulty eq 'EASY'}">selected</c:if>>Dễ</option>
        <option value="MEDIUM" <c:if test="${formDifficulty eq 'MEDIUM'}">selected</c:if>>Trung bình</option>
        <option value="HARD" <c:if test="${formDifficulty eq 'HARD'}">selected</c:if>>Khó</option>
    </select>
</div>
                                <div><label class="form-label" for="question-content">Nội dung câu hỏi</label><textarea class="form-control" id="question-content" name="content" rows="4" required><c:out value="${formContent}"/></textarea></div>
                                <div>
                                    <label class="form-label" for="question-type">Dạng câu hỏi</label>
                                    <select class="form-select" id="question-type" name="questionType" data-question-type>
                                        <option value="SINGLE_CHOICE">Một đáp án đúng</option>
                                        <option value="MULTIPLE_CHOICE" <c:if test="${formQuestionType eq 'MULTIPLE_CHOICE'}">selected</c:if>>Nhiều đáp án đúng</option>
                                    </select>
                                </div>
                                <fieldset>
                                    <legend class="h3">Phương án trả lời</legend>
                                    <p class="text-secondary" data-option-hint>
                                        ${formQuestionType eq 'MULTIPLE_CHOICE' ? 'Nhập phương án và đánh dấu ít nhất hai đáp án đúng.' : 'Nhập ít nhất hai phương án và đánh dấu đúng một đáp án.'}
                                    </p>
                                    <div class="d-grid gap-2" data-options>
                                        <c:forEach var="option" items="${formOptions}" varStatus="loop">
                                            <div class="input-group" data-option-row>
                                                <label class="input-group-text" for="correct-${loop.count}">
                                                    <input class="form-check-input m-0" id="correct-${loop.count}" name="correct"
                                                           type="${formQuestionType eq 'MULTIPLE_CHOICE' ? 'checkbox' : 'radio'}"
                                                           value="${loop.count}" aria-label="Phương án ${loop.count} là đáp án đúng"
                                                           <c:if test="${formCorrect.contains(loop.count)}">checked</c:if>>
                                                </label>
                                                <input name="option" class="form-control" aria-label="Phương án ${loop.count}" placeholder="Phương án ${loop.count}"
                                                       value="<c:out value='${option}'/>">
                                                <button type="button" class="btn btn-outline-danger" data-remove-option
                                                        aria-label="Xóa phương án ${loop.count}" <c:if test="${formOptions.size() le 2}">disabled</c:if>>Xóa</button>
                                            </div>
                                        </c:forEach>
                                    </div>
                                    <template data-option-template>
                                        <div class="input-group" data-option-row>
                                            <label class="input-group-text"><input class="form-check-input m-0" name="correct" type="radio"></label>
                                            <input name="option" class="form-control">
                                            <button type="button" class="btn btn-outline-danger" data-remove-option>Xóa</button>
                                        </div>
                                    </template>
                                    <button class="btn btn-outline-secondary mt-2" type="button" data-add-option>Thêm phương án</button>
                                </fieldset>
                                <div><button type="submit" class="btn btn-primary">Lưu câu hỏi</button></div>
                            </form>
                        </div>
                    </section>
                </c:otherwise>
            </c:choose>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-bank.js"></script>
</body>
</html>
