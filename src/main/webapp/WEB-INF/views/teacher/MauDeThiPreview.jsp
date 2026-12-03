<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Rút thử mẫu đề | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<p><a href="${pageContext.request.contextPath}/teacher/mau-de-thi">← Quay lại ngân hàng đề</a></p>
<h1>Rút thử: <c:out value="${mauDe.tieuDe}"/></h1>
<p class="muted">Học phần: <c:out value="${mauDe.tenHocPhan}"/> · Chế độ: <strong><c:out value="${mauDe.cheDoTaoDe}"/></strong> · Tổng số câu rút được: ${drawnQuestions.size()}</p>
<p><a class="btn" href="${pageContext.request.contextPath}/teacher/mau-de-thi?action=preview&amp;id=${mauDe.id}">Rút lại lượt khác</a>
   <a class="btn" href="${pageContext.request.contextPath}/teacher/mau-de-thi?action=edit&amp;id=${mauDe.id}">Chỉnh sửa mẫu đề</a></p>

<c:forEach var="ch" items="${drawnQuestions}" varStatus="st">
    <div class="q-block">
        <p><strong>Câu ${st.count} (#${ch.id} · <c:out value="${ch.phienBanHienTai.doKho}"/>):</strong> <c:out value="${ch.phienBanHienTai.noiDung}"/></p>
        <ul>
            <c:forEach var="pa" items="${ch.phuongAnList}">
                <li>
                    <c:out value="${pa.noiDung}"/>
                    <c:if test="${pa.laDapAnDung}"><strong> ✓ (Đáp án đúng)</strong></c:if>
                </li>
            </c:forEach>
        </ul>
    </div>
</c:forEach>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
