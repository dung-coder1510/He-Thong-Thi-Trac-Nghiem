
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Kết quả bài thi | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/views/exam/live/header.jspf" %>
    <main class="container-xl sq-student">
<ui:back path="/exams" label="Danh sách bài thi"/>
        <h1 class="sq-page-title">Kết quả bài thi</h1>
        <p class="text-secondary"><c:out value="${exam.title}"/></p>
        <section class="card sq-section-card">
            <div class="card-body">
                <span class="badge ${attempt.status eq 'EXPIRED' ? 'bg-yellow-lt' : 'bg-green-lt'} mb-3">${attempt.status eq 'EXPIRED' ? 'Hết giờ · Đã tự chấm' : 'Đã nộp bài'}</span>
                <h2 class="display-6"><c:out value="${attempt.score}"/> <small class="text-secondary">/ 10</small></h2>
                <dl class="row mb-0">
                    <dt class="col-sm-4">Số câu đúng</dt><dd class="col-sm-8">${attempt.correctCount} / ${progress.total}</dd>
                    <dt class="col-sm-4">Số câu đã lưu</dt><dd class="col-sm-8">${progress.answered} / ${progress.total}</dd>
                    <dt class="col-sm-4">Lượt làm</dt><dd class="col-sm-8">${attempt.attemptNo}</dd>
                    <dt class="col-sm-4">Thời điểm kết thúc</dt><dd class="col-sm-8">${attempt.finishedLabel}</dd>
                </dl>
            </div>
        </section>
    </main>
</body>
</html>
