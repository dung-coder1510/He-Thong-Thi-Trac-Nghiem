
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Làm bài | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <c:set var="runningExam" value="${true}"/>
    <%@ include file="/WEB-INF/views/exam/live/header.jspf" %>
    <main class="container-xl sq-exam" data-live-exam data-attempt="${attempt.id}"
          data-position="${position}" data-total="${progress.total}" data-answered-count="${progress.answered}"
          data-server-time="${serverTime}" data-deadline="${deadline}" data-result="${pageContext.request.contextPath}/exams/result?id=${attempt.id}">
<ui:back path="/exams" label="Danh sách bài thi"/>
        <h1 class="sq-page-title"><c:out value="${exam.title}"/></h1>
        <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
        <p class="alert alert-warning" data-time-notice role="status" hidden>Còn dưới 5 phút để hoàn tất lượt làm bài.</p>
        <p class="alert alert-warning" data-network role="status" hidden></p>
        <noscript><p class="alert alert-info">Dùng nút Lưu đáp án trước khi chuyển câu. Lượt làm tự kết thúc khi đến hạn.</p></noscript>
        <div class="sq-exam-layout">
            <section class="card sq-section-card sq-question-card" aria-labelledby="question-position">
                <form method="post" action="${pageContext.request.contextPath}/exams/attempt" data-answer-form>
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <input type="hidden" name="id" value="${attempt.id}">
                    <input type="hidden" name="position" value="${position}">
                    <div class="card-body">
                        <h2 class="sq-question-position" id="question-position">Câu ${position} / ${progress.total}</h2>
                        <fieldset class="sq-question">
                            <legend class="sq-bank-content"><c:out value="${question.content}"/></legend>
                            <p class="text-secondary">${question.multiple ? 'Chọn tất cả phương án đúng.' : 'Chọn một phương án.'}</p>
                            <c:forEach var="option" items="${question.options}">
                                <c:if test="${option.selected}"><input type="hidden" name="previous" value="${option.id}"></c:if>
                                <label class="sq-option">
                                    <input class="form-check-input" type="${question.multiple ? 'checkbox' : 'radio'}" name="option"
                                           value="${option.id}" <c:if test="${option.selected}">checked</c:if>>
                                    <span class="sq-bank-content"><c:out value="${option.content}"/></span>
                                </label>
                            </c:forEach>
                        </fieldset>
                        <button class="btn btn-sm btn-outline-secondary mt-3" type="button" data-clear hidden>Bỏ lựa chọn</button>
                    </div>
                    <div class="card-footer d-flex flex-wrap align-items-center gap-2">
                        <c:if test="${position gt 1}"><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/exams/attempt?id=${attempt.id}&amp;position=${position - 1}">Câu trước</a></c:if>
                        <button class="btn btn-outline-primary" type="submit" data-manual-save>Lưu đáp án</button>
                        <c:if test="${position lt progress.total}"><a class="btn btn-primary ms-auto" href="${pageContext.request.contextPath}/exams/attempt?id=${attempt.id}&amp;position=${position + 1}">Câu tiếp</a></c:if>
                    </div>
                </form>
            </section>
            <aside class="card sq-section-card sq-exam-nav" aria-labelledby="progress-title">
                <div class="card-body">
                    <h2 class="h3" id="progress-title">Tiến độ làm bài</h2>
                    <p class="text-secondary mb-2" data-answered>Đã lưu ${progress.answered} / ${progress.total} câu</p>
                    <progress class="sq-progress" aria-label="Số câu đã lưu" value="${progress.answered}" max="${progress.total}" data-progress></progress>
                    <div class="sq-question-grid" aria-label="Chọn câu hỏi">
                        <c:forEach var="questionPosition" items="${positions}">
                            <a class="btn ${questionPosition.answered ? 'sq-position-answered' : ''}" data-position-link="${questionPosition.number}"
                               <c:if test="${questionPosition.number eq position}">aria-current="step"</c:if>
                               href="${pageContext.request.contextPath}/exams/attempt?id=${attempt.id}&amp;position=${questionPosition.number}"
                               aria-label="Câu ${questionPosition.number}${questionPosition.answered ? ', đã lưu' : ''}">${questionPosition.number}</a>
                        </c:forEach>
                    </div>
                    <div class="d-flex flex-wrap gap-2 mt-2">
                        <c:if test="${firstPosition gt 1}"><a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/exams/attempt?id=${attempt.id}&amp;position=${firstPosition - 1}">Nhóm câu trước</a></c:if>
                        <c:if test="${lastPosition lt progress.total}"><a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/exams/attempt?id=${attempt.id}&amp;position=${lastPosition + 1}">Nhóm câu tiếp</a></c:if>
                    </div>
                    <p class="sq-exam-status text-secondary mt-3 mb-2" data-save-state role="status">Đáp án đã lưu sẽ được dùng để chấm điểm.</p>
                    <button type="button" class="btn btn-primary w-100" data-submit hidden>Nộp bài</button>
                    <noscript>
                        <form method="post" action="${pageContext.request.contextPath}/exams/submit">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="id" value="${attempt.id}">
                            <button type="submit" class="btn btn-primary w-100">Nộp bài theo các đáp án đã lưu</button>
                        </form>
                    </noscript>
                </div>
            </aside>
        </div>
        <dialog class="sq-submit-dialog" aria-labelledby="live-submit-title" data-confirm>
            <div class="card">
                <div class="card-body">
                    <h2 id="live-submit-title">Nộp bài?</h2>
                    <p data-confirm-summary></p>
                    <form method="post" action="${pageContext.request.contextPath}/exams/submit" class="d-flex flex-wrap gap-2" data-submit-form>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="id" value="${attempt.id}">
                        <button type="button" class="btn btn-outline-secondary" data-cancel>Quay lại làm bài</button>
                        <button type="submit" class="btn btn-primary">Xác nhận nộp</button>
                    </form>
                    <p class="text-secondary mt-2 mb-0" data-submit-state role="status"></p>
                </div>
            </div>
        </dialog>
    </main>
    <script defer src="${pageContext.request.contextPath}/assets/js/live-exam.js"></script>
</body>
</html>
