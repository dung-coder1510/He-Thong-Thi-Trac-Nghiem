<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Luyện tập tin học cơ bản | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
    <script defer src="${pageContext.request.contextPath}/assets/js/exam-preview.js"></script>
</head>
<body>
    <c:set var="homePath" value="${sessionScope.authUser.role eq 'ADMIN' ? '/admin/home' : '/student/home'}"/>
    <header class="sq-exam-top sticky-top">
        <div class="container-xl sq-exam-bar">
            <a class="sq-brand" href="${pageContext.request.contextPath}${homePath}">
                <span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span>
            </a>
            <div class="sq-exam-controls" data-exam-controls>
                <div class="sq-exam-time" data-timer-panel>
                    <span>Thời gian còn lại</span>
                    <strong data-timer>20:00</strong>
                </div>
                <button class="btn btn-primary d-md-none" type="button" data-submit>Nộp bài</button>
            </div>
        </div>
    </header>
    <main class="container-xl sq-exam" data-exam-preview data-preview-owner="<c:out value='${sessionScope.authUser.id}'/>">
        <ui:back path="${homePath}" label="Trang chính"/>
        <div class="sq-exam-heading">
            <div>
                <span class="badge bg-blue-lt mb-2">Bản xem thử · Dữ liệu mẫu</span>
                <h1 class="sq-page-title">Luyện tập tin học cơ bản</h1>
            </div>
        </div>
        <noscript><p class="alert alert-warning">Bật JavaScript để dùng bản xem thử.</p></noscript>
        <div class="sq-exam-layout" data-exam-workspace>
            <section class="card sq-section-card sq-question-card" aria-labelledby="question-position">
                <div class="card-body">
                    <h2 class="sq-question-position" id="question-position" tabindex="-1" data-position>Câu 1 / 3</h2>
                <fieldset class="sq-question" data-question data-correct="1">
                    <legend>Phím tắt nào thường dùng để lưu tài liệu đang mở?</legend>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-1" value="0">
                        <span class="sq-option-letter" aria-hidden="true">A</span>
                        <span>Ctrl + C</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-1" value="1">
                        <span class="sq-option-letter" aria-hidden="true">B</span>
                        <span>Ctrl + S</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-1" value="2">
                        <span class="sq-option-letter" aria-hidden="true">C</span>
                        <span>Ctrl + P</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-1" value="3">
                        <span class="sq-option-letter" aria-hidden="true">D</span>
                        <span>Ctrl + Z</span>
                    </label>
                </fieldset>
                <fieldset class="sq-question" data-question data-correct="2" hidden>
                    <legend>Thành phần nào của máy tính lưu dữ liệu tạm thời cho các chương trình đang chạy?</legend>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-2" value="0">
                        <span class="sq-option-letter" aria-hidden="true">A</span>
                        <span>Ổ cứng SSD</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-2" value="1">
                        <span class="sq-option-letter" aria-hidden="true">B</span>
                        <span>Màn hình</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-2" value="2">
                        <span class="sq-option-letter" aria-hidden="true">C</span>
                        <span>RAM</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-2" value="3">
                        <span class="sq-option-letter" aria-hidden="true">D</span>
                        <span>Bàn phím</span>
                    </label>
                </fieldset>
                <fieldset class="sq-question" data-question data-correct="0" hidden>
                    <legend>Định dạng tệp nào thường dùng cho bảng tính Microsoft Excel?</legend>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-3" value="0">
                        <span class="sq-option-letter" aria-hidden="true">A</span>
                        <span>.xlsx</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-3" value="1">
                        <span class="sq-option-letter" aria-hidden="true">B</span>
                        <span>.mp3</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-3" value="2">
                        <span class="sq-option-letter" aria-hidden="true">C</span>
                        <span>.png</span>
                    </label>
                    <label class="sq-option">
                        <input class="form-check-input" type="radio" name="question-3" value="3">
                        <span class="sq-option-letter" aria-hidden="true">D</span>
                        <span>.pdf</span>
                    </label>
                </fieldset>
                </div>
                <div class="card-footer sq-exam-actions">
                    <button class="btn btn-outline-secondary" type="button" data-prev disabled>← Câu trước</button>
                    <button class="btn btn-primary" type="button" data-next>Câu tiếp →</button>
                </div>
            </section>
            <aside class="card sq-section-card sq-exam-nav" aria-labelledby="progress-title">
                <div class="card-body">
                    <h2 class="h3" id="progress-title">Tiến độ làm bài</h2>
                    <p class="text-secondary mb-2" data-answered>Đã trả lời 0 / 3 câu</p>
                    <progress class="sq-progress" aria-label="Số câu đã trả lời" value="0" max="3" data-progress></progress>
                    <div class="sq-question-grid" aria-label="Chọn câu hỏi">
                        <button type="button" class="btn" data-jump="0" aria-current="step">1</button>
                        <button type="button" class="btn" data-jump="1">2</button>
                        <button type="button" class="btn" data-jump="2">3</button>
                    </div>
                    <div class="sq-exam-status text-secondary" role="status" data-save-state>Chưa chọn đáp án</div>
                    <button type="button" class="btn btn-primary w-100 mt-3 d-none d-md-inline-flex" data-submit>Nộp bài</button>
                </div>
            </aside>
        </div>

        <dialog class="sq-submit-dialog" aria-labelledby="submit-title" data-confirm>
            <div class="card">
                <div class="card-body">
                    <h2 id="submit-title">Nộp bài?</h2>
                    <p class="text-secondary" data-submit-detail></p>
                    <div class="d-flex flex-wrap justify-content-end gap-2">
                        <button type="button" class="btn btn-outline-secondary" data-cancel autofocus>Làm tiếp</button>
                        <button type="button" class="btn btn-primary" data-confirm-submit>Xác nhận nộp</button>
                    </div>
                </div>
            </div>
        </dialog>

        <section class="card sq-section-card sq-preview-result" aria-labelledby="result-title" data-result hidden>
            <div class="card-body">
                <div class="badge bg-blue-lt mb-3" data-result-status></div>
                <h2 id="result-title" tabindex="-1">Kết quả bài thi mẫu</h2>
                <p class="sq-result-score mb-2" data-score></p>
                <p class="text-secondary" data-result-detail></p>
                <button class="btn btn-primary" type="button" data-restart>Làm lại bài mẫu</button>
            </div>
        </section>
    </main>
</body>
</html>
