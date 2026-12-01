
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<!doctype html>
<html lang="vi">
<head>
    <title>Lịch sử làm bài | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/views/exam/live/header.jspf" %>
    <main class="container-xl sq-student">
<c:set var="pagePath" value="/exams/history"/>
        <ui:back path="/exams" label="Danh sách bài thi"/>
        <h1 class="sq-page-title">Lịch sử làm bài</h1>
        <%@ include file="/WEB-INF/views/exam/live/active.jspf" %>
        <section class="card sq-section-card">
            <c:choose>
                <c:when test="${empty items}"><p class="card-body text-secondary mb-0">Bạn chưa có lượt làm bài nào.</p></c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-vcenter card-table">
                            <thead><tr><th>Bài thi</th><th>Lượt</th><th>Bắt đầu</th><th>Điểm / 10</th><th></th></tr></thead>
                            <tbody>
                                <c:forEach var="item" items="${items}">
                                    <tr><th scope="row"><c:out value="${item.title}"/></th><td>${item.attempt.attemptNo}</td>
                                        <td>${item.attempt.startedLabel}</td><td><c:out value="${item.attempt.score}" default="—"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.attempt.status eq 'IN_PROGRESS'}"><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/exams/attempt?id=${item.attempt.id}">Tiếp tục</a></c:when>
                                                <c:otherwise><a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/exams/result?id=${item.attempt.id}">Kết quả</a></c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
        <%@ include file="/WEB-INF/views/shared/pagination.jspf" %>
    </main>
</body>
</html>
