<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ngân hàng đề | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<div class="actions" style="justify-content: space-between;">
    <h1>Ngân hàng đề / Mẫu đề</h1>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/teacher/mau-de-thi?action=new">Tạo mẫu đề mới</a>
</div>

<form method="get" action="${pageContext.request.contextPath}/teacher/mau-de-thi" class="box inline-form">
    <select name="hocPhanId">
        <option value="">-- Tất cả học phần --</option>
        <c:forEach var="hp" items="${hocPhanList}">
            <option value="${hp.id}" ${param.hocPhanId eq hp.id.toString() ? 'selected' : ''}><c:out value="${hp.maMonHoc} - ${hp.tenHocPhan}"/></option>
        </c:forEach>
    </select>
    <select name="cheDo">
        <option value="">-- Tất cả chế độ --</option>
        <option value="FIXED" ${param.cheDo eq 'FIXED' ? 'selected' : ''}>Đề cố định (FIXED)</option>
        <option value="MATRIX" ${param.cheDo eq 'MATRIX' ? 'selected' : ''}>Ma trận ngẫu nhiên (MATRIX)</option>
        <option value="HYBRID" ${param.cheDo eq 'HYBRID' ? 'selected' : ''}>Kết hợp (HYBRID)</option>
    </select>
    <button type="submit" class="btn">Lọc</button>
</form>

<table>
    <thead>
        <tr>
            <th>Tiêu đề mẫu đề</th>
            <th>Học phần</th>
            <th>Chế độ</th>
            <th>Cấu hình tóm tắt</th>
            <th>Người tạo</th>
            <th>Thao tác</th>
        </tr>
    </thead>
    <tbody>
        <c:if test="${empty mauDeList}">
            <tr><td colspan="6" class="muted">Chưa có mẫu đề nào.</td></tr>
        </c:if>
        <c:forEach var="m" items="${mauDeList}">
            <tr>
                <td><strong><c:out value="${m.tieuDe}"/></strong><br><small class="muted"><c:out value="${m.moTa}"/></small></td>
                <td><c:out value="${m.tenHocPhan}"/></td>
                <td><c:out value="${m.cheDoTaoDe}"/></td>
                <td>
                    Câu gắn trực tiếp: ${m.cauHoiList.size()} · Dòng ma trận: ${m.quyTacList.size()}
                </td>
                <td><c:out value="${m.tenNguoiTao}"/></td>
                <td class="actions">
                    <a class="btn" href="${pageContext.request.contextPath}/teacher/mau-de-thi?action=preview&amp;id=${m.id}">Rút thử</a>
                    <c:if test="${m.nguoiTao eq sessionScope.authUser.id}">
                        <a class="btn" href="${pageContext.request.contextPath}/teacher/mau-de-thi?action=edit&amp;id=${m.id}">Sửa</a>
                        <form method="post" action="${pageContext.request.contextPath}/teacher/mau-de-thi">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${m.id}">
                            <button type="submit" class="btn btn-danger">Xóa</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
