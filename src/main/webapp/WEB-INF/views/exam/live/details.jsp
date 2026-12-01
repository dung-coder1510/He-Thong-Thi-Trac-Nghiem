
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Thông tin bài thi | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/views/exam/live/header.jspf" %>
    <main class="container-xl sq-student">
<ui:back path="/exams" label="Danh sách bài thi"/>
        <h1 class="sq-page-title"><c:out value="${exam.title}"/></h1>
        <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
        <%@ include file="/WEB-INF/views/exam/live/active.jspf" %>
        <section class="card sq-section-card">
            <div class="card-body">
                <span class="badge bg-blue-lt mb-3">${exam.accessMode eq 'PUBLIC' ? 'Công khai' : 'Có mật khẩu'}</span>
                <c:if test="${not empty exam.description}"><p class="sq-bank-content"><c:out value="${exam.description}"/></p></c:if>
                <dl class="row mb-3">
                    <dt class="col-sm-5">Giờ mở</dt><dd class="col-sm-7">${exam.opensLabel}</dd>
                    <dt class="col-sm-5">Giờ ngừng nhận lượt mới</dt><dd class="col-sm-7"><c:out value="${exam.closesLabel}" default="—"/></dd>
                    <dt class="col-sm-5">Thời lượng mỗi lượt</dt><dd class="col-sm-7">${exam.durationMinutes} phút</dd>
                    <dt class="col-sm-5">Số lượt đã dùng</dt><dd class="col-sm-7">${used} / ${exam.maxAttempts}</dd>
                </dl>
                <c:choose>
                    <c:when test="${isAdmin}"><p class="text-secondary mb-0">Đăng nhập bằng tài khoản sinh viên để bắt đầu lượt làm.</p></c:when>
                    <c:when test="${not empty active and active.examId eq exam.id}"><p class="mb-0">Lượt này dùng thời hạn đã xác định khi bạn bắt đầu.</p></c:when>
                    <c:when test="${not canStart}"><p class="text-secondary mb-0">Bài thi hiện chưa mở hoặc đã ngừng nhận lượt mới.</p></c:when>
                    <c:when test="${needsLogin}"><a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Đăng nhập để làm bài</a></c:when>
                    <c:when test="${used ge exam.maxAttempts}"><p class="text-secondary mb-0">Bạn đã dùng hết số lượt làm của bài thi này.</p></c:when>
                    <c:when test="${not empty active}"><p class="text-secondary mb-0">Hoàn tất lượt đang làm để bắt đầu bài thi này.</p></c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/exams/start" class="d-grid gap-3">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="id" value="${exam.id}">
                            <c:if test="${exam.accessMode eq 'RESTRICTED'}">
                                <div>
                                    <label class="form-label" for="exam-password">Mật khẩu bài thi</label>
                                    <input id="exam-password" class="form-control" type="password" name="password" maxlength="128" autocomplete="off" required>
                                </div>
                            </c:if>
                            <div><button class="btn btn-primary" type="submit">${empty sessionScope.authUser ? 'Làm bài với tư cách khách' : 'Bắt đầu làm bài'}</button></div>
                        </form>
                    </c:otherwise>
                </c:choose>
                <c:if test="${not empty latestCompleted}">
                    <a class="btn btn-outline-secondary mt-3" href="${pageContext.request.contextPath}/exams/result?id=${latestCompleted}">Kết quả lượt gần nhất</a>
                </c:if>
            </div>
        </section>
    </main>
</body>
</html>
