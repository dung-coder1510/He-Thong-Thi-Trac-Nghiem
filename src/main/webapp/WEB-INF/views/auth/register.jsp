<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Đăng ký sinh viên | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <main class="sq-auth">
        <aside class="sq-auth-intro" aria-labelledby="portal-title">
            <a class="sq-brand" href="${pageContext.request.contextPath}/"><span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span></a>
            <div class="sq-auth-intro-copy">
                <h2 id="portal-title">Cổng thi<br> sinh viên</h2>
                <p>Thi trắc nghiệm, luyện đề và theo dõi kết quả học tập.</p>
            </div>
            <div class="sq-auth-art" aria-hidden="true">
                <div class="sq-art-sheet">
                    <span class="sq-art-line sq-art-heading"></span>
                    <span class="sq-art-row"><i></i><b></b></span>
                    <span class="sq-art-row sq-art-selected"><i></i><b></b></span>
                    <span class="sq-art-row"><i></i><b></b></span>
                </div>
                <div class="sq-art-check">✓</div>
            </div>
        </aside>
        <section class="sq-auth-main" aria-labelledby="page-title">
            <div class="sq-auth-form">
                <h1 id="page-title">Đăng ký sinh viên</h1>
                <p class="text-secondary mb-4">Tạo tài khoản để tham gia bài thi và lưu kết quả.</p>
                <c:if test="${not empty error}">
                    <div class="alert alert-danger" role="alert"><c:out value="${error}"/></div>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/register" class="d-grid gap-3">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <div>
                        <label class="form-label" for="fullName">Họ và tên</label>
                        <input id="fullName" name="fullName" class="form-control" autocomplete="name"
                               required maxlength="300" value="<c:out value='${fullName}'/>">
                    </div>
                    <div>
                        <label class="form-label" for="username">Tên đăng nhập</label>
                        <input id="username" name="username" class="form-control" autocomplete="username"
                               required maxlength="50" aria-describedby="username-hint" value="<c:out value='${username}'/>">
                        <div class="form-hint" id="username-hint">3–50 ký tự gồm a–z, 0–9, dấu chấm, gạch dưới hoặc gạch ngang.</div>
                    </div>
                    <div>
                        <label class="form-label" for="password">Mật khẩu</label>
                        <input id="password" name="password" class="form-control" type="password" autocomplete="new-password"
                               required maxlength="256" aria-describedby="password-hint">
                        <div class="form-hint" id="password-hint">Có thể dùng mật khẩu ngắn để kiểm thử.</div>
                    </div>
                    <div>
                        <label class="form-label" for="confirmPassword">Xác nhận mật khẩu</label>
                        <input id="confirmPassword" name="confirmPassword" class="form-control" type="password"
                               autocomplete="new-password" required maxlength="256">
                    </div>
                    <button class="btn btn-primary mt-2" type="submit">Tạo tài khoản</button>
                </form>
                <p class="text-secondary mt-4 mb-0">Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập</a></p>
            </div>
        </section>
    </main>
</body>
</html>
