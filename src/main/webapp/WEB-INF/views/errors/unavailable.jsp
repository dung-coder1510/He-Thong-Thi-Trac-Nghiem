<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Tạm thời gián đoạn | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <main class="sq-error-layout container-tight">
        <section class="card sq-section-card" aria-labelledby="page-title">
            <div class="card-body p-4 p-md-5">
                <a class="sq-brand" href="${pageContext.request.contextPath}/"><span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span></a>
                <h1 class="mt-4" id="page-title"><c:out value="${errorTitle}" default="Tạm thời gián đoạn"/></h1>
                <p class="text-secondary"><c:out value="${errorDetail}" default="StudentQuiz chưa xử lý được yêu cầu. Vui lòng thử lại sau."/></p>
                <ui:back path="${empty errorBackPath ? '/login' : errorBackPath}" label="${empty errorBackLabel ? 'Đăng nhập' : errorBackLabel}"/>
            </div>
        </section>
    </main>
</body>
</html>
