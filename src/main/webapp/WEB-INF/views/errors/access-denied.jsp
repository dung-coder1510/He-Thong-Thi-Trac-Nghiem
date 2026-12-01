<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Truy cập bị từ chối | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <main class="sq-error-layout container-tight">
        <section class="card sq-section-card" aria-labelledby="page-title">
            <div class="card-body p-4 p-md-5">
                <a class="sq-brand" href="${pageContext.request.contextPath}/"><span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span></a>
                <h1 class="mt-4" id="page-title">Truy cập bị từ chối</h1>
                <p class="text-secondary">Yêu cầu không hợp lệ hoặc tài khoản của bạn chưa có quyền truy cập.</p>
                <c:set var="returnPath" value="${empty sessionScope.authUser ? '/login' : (sessionScope.authUser.role eq 'ADMIN' ? '/admin/home' : '/student/home')}"/>
                <ui:back path="${returnPath}" label="${empty sessionScope.authUser ? 'Đăng nhập' : 'Trang chính'}"/>
            </div>
        </section>
    </main>
</body>
</html>
