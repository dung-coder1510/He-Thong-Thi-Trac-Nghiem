
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Thiết lập bài thi | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <header class="navbar sq-topbar">
        <div class="container-xl">
            <a class="sq-brand" href="${pageContext.request.contextPath}/admin/home">
                <span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span>
            </a>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="ms-auto">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <button class="btn btn-outline-secondary sq-logout" type="submit">Đăng xuất</button>
            </form>
        </div>
    </header>
    <div class="container-xl sq-admin">
        <%@ include file="/WEB-INF/views/admin/shared/navigation.jspf" %>
        <main class="sq-admin-main">
<ui:back path="/admin/exams" label="Bài thi"/>
            <h1 class="sq-page-title">${empty exam ? 'Tạo bài thi' : (readOnly ? 'Chi tiết bài thi' : 'Chỉnh sửa bài thi')}</h1>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <section class="card sq-section-card">
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/admin/exams/edit" data-exam-settings
                          data-server-now="${serverNow}" data-saved-open="<c:out value='${keepOpen ? exam.opensInput : ""}'/>">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="id" value="${exam.id}">
                        <fieldset class="d-grid gap-3" <c:if test="${readOnly}">disabled</c:if>>
                            <div>
                                <label class="form-label" for="exam-title">Tên bài thi</label>
                                <input id="exam-title" class="form-control" name="title" maxlength="200" required value="<c:out value='${submitted ? param.title : exam.title}'/>">
                            </div>
                            <div>
                                <label class="form-label" for="exam-description">Mô tả</label>
                                <textarea id="exam-description" class="form-control" name="description" rows="3" maxlength="16000"><c:out value="${submitted ? param.description : exam.description}"/></textarea>
                            </div>
                            <div>
                                <label class="form-label" for="exam-source">Đề nguồn</label>
                                <c:choose>
                                    <c:when test="${published}">
                                        <p class="mb-1" id="exam-source"><c:out value="${currentSource.template.title}" default="Phiên bản đề đã phát hành"/> <c:if test="${not empty currentSource}">· Phiên bản ${currentSource.version.versionNo}</c:if></p>
                                        <div class="form-hint">Nguồn câu hỏi đã được chốt khi phát hành.</div>
                                    </c:when>
                                    <c:otherwise>
                                        <select id="exam-source" class="form-select" name="sourceId" required>
                                            <option value="">Chọn đề trong Ngân hàng đề</option>
                                            <c:forEach var="source" items="${sources}">
                                                <option value="${source.id}" <c:if test="${source.id.toString() eq selectedSource}">selected</c:if>><c:out value="${source.template.title}"/> · <c:out value="${source.subjectName}"/> · Phiên bản ${source.version.versionNo}</option>
                                            </c:forEach>
                                        </select>
                                        <c:if test="${empty sources}"><div class="form-hint"><a href="${pageContext.request.contextPath}/admin/tests">Tạo đề nguồn</a> để thiết lập bài thi.</div></c:if>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <c:set var="mode" value="${submitted ? param.mode : (empty exam ? 'PUBLIC' : exam.accessMode)}"/>
                            <div>
                                <label class="form-label" for="exam-mode">Chế độ truy cập</label>
                                <select id="exam-mode" class="form-select" name="mode" data-exam-mode>
                                    <option value="PUBLIC" <c:if test="${mode eq 'PUBLIC'}">selected</c:if>>Công khai</option>
                                    <option value="RESTRICTED" <c:if test="${mode eq 'RESTRICTED'}">selected</c:if>>Có mật khẩu</option>
                                </select>
                            </div>
                            <label class="form-check mb-0" data-exam-guests>
                                <input class="form-check-input" name="guests" value="1" type="checkbox" <c:if test="${submitted ? param.guests eq '1' : exam.allowGuests}">checked</c:if>>
                                <span class="form-check-label">Cho phép khách làm bài công khai</span>
                            </label>
                            <c:if test="${not readOnly}">
                                <div data-exam-password data-has-password="${hasPassword}">
                                    <label class="form-label" for="exam-password">Mật khẩu bài thi</label>
                                    <input id="exam-password" class="form-control" type="password" name="password" autocomplete="new-password" maxlength="128">
                                    <div class="form-hint">${hasPassword ? 'Để trống để giữ mật khẩu hiện tại.' : 'Dùng khi chọn chế độ Có mật khẩu.'}</div>
                                </div>
                            </c:if>
                            <div class="row g-3">
                                <div class="col-sm">
                                    <label class="form-label" for="exam-opens">Giờ mở</label>
                                    <input id="exam-opens" class="form-control" type="datetime-local" name="opens" min="${minimumSchedule}" value="<c:out value='${formOpens}'/>">
                                    <c:if test="${keepOpen}">
                                        <div class="form-hint">Để trống để giữ giờ mở đã lưu (${exam.opensLabel}).</div>
                                    </c:if>
                                </div>
                                <div class="col-sm">
                                    <label class="form-label" for="exam-closes">Giờ ngừng nhận lượt mới</label>
                                    <input id="exam-closes" class="form-control" type="datetime-local" name="closes" min="${minimumClose}" value="<c:out value='${formCloses}'/>">
                                    <c:if test="${keepClose}">
                                        <div class="form-hint">Để trống để giữ giờ ngừng nhận đã lưu (${exam.closesLabel}) khi giữ giờ mở.</div>
                                    </c:if>
                                </div>
                            </div>
                            <p class="form-hint m-0">Giờ Việt Nam (UTC+7). Mặc định, giờ ngừng nhận lượt mới = giờ mở + thời lượng mỗi lượt. Bạn có thể chỉnh mốc này. Lượt đã bắt đầu vẫn được làm hết thời lượng.</p>
                            <div class="row g-3">
                                <div class="col-sm">
                                    <label class="form-label" for="exam-duration">Thời lượng mỗi lượt (phút)</label>
                                    <input id="exam-duration" class="form-control" type="number" name="duration" min="1" max="65535" required value="<c:out value='${submitted ? param.duration : (empty exam ? 30 : exam.durationMinutes)}'/>">
                                </div>
                                <div class="col-sm">
                                    <label class="form-label" for="exam-attempts">Số lượt tối đa</label>
                                    <input id="exam-attempts" class="form-control" type="number" name="maxAttempts" min="1" max="65535" required value="<c:out value='${submitted ? param.maxAttempts : (empty exam ? 1 : exam.maxAttempts)}'/>">
                                </div>
                            </div>
                            <c:if test="${not readOnly}">
                                <div class="d-flex flex-wrap gap-2">
                                    <button class="btn ${published ? 'btn-primary' : 'btn-outline-secondary'}" type="submit" name="action" value="save">${published ? 'Lưu thay đổi' : 'Lưu bản nháp'}</button>
                                    <c:if test="${not published}"><button class="btn btn-primary" type="submit" name="action" value="publish">Phát hành bài thi</button></c:if>
                                </div>
                            </c:if>
                        </fieldset>
                    </form>
                </div>
            </section>
            <c:if test="${not empty exam}">
                <div class="d-flex flex-wrap gap-2 mt-3">
                    <c:if test="${published}"><a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/exams/results?id=${exam.id}">Xem điểm</a></c:if>
                    <c:if test="${exam.status eq 'PUBLISHED'}"><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/exams?id=${exam.id}">Mở trang bài thi</a></c:if>
                    <c:if test="${exam.status ne 'ARCHIVED'}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/exams" class="d-flex flex-wrap gap-2">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="id" value="${exam.id}">
                            <c:if test="${exam.status eq 'PUBLISHED'}"><button class="btn btn-outline-secondary" type="submit" name="action" value="close">Ngừng nhận lượt mới</button></c:if>
                            <button class="btn btn-outline-danger" type="submit" name="action" value="archive">Đưa vào lưu trữ</button>
                        </form>
                    </c:if>
                </div>
            </c:if>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/admin-exams.js"></script>
</body>
</html>
