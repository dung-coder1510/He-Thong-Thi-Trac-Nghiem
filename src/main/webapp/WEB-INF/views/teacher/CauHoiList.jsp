<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Ngân hàng câu hỏi | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<div class="actions" style="justify-content: space-between;">
    <h1>Ngân hàng câu hỏi</h1>
    <div class="actions">
        <a class="btn" href="${pageContext.request.contextPath}/teacher/cau-hoi/import">Nhập Excel (.xlsx)</a>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/teacher/cau-hoi?action=new&amp;hocPhanId=${param.hocPhanId}">Thêm câu hỏi</a>
    </div>
</div>

<form method="get" action="${pageContext.request.contextPath}/teacher/cau-hoi" class="box inline-form">
    <div>
        <label>Học phần</label><br>
        <select name="hocPhanId" onchange="this.form.submit()">
            <option value="">-- Tất cả --</option>
            <c:forEach var="hp" items="${hocPhanList}">
                <option value="${hp.id}" ${param.hocPhanId eq hp.id.toString() ? 'selected' : ''}><c:out value="${hp.maMonHoc} - ${hp.tenHocPhan}"/></option>
            </c:forEach>
        </select>
    </div>
    <div>
        <label>Chương</label><br>
        <select name="chuongId">
            <option value="">-- Tất cả --</option>
            <c:forEach var="c" items="${chuongList}">
                <option value="${c.id}" ${param.chuongId eq c.id.toString() ? 'selected' : ''}><c:out value="${c.tenChuong}"/></option>
            </c:forEach>
        </select>
    </div>
    <div>
        <label>Độ khó</label><br>
        <select name="doKho">
            <option value="">-- Tất cả --</option>
            <option value="EASY" ${param.doKho eq 'EASY' ? 'selected' : ''}>Dễ</option>
            <option value="MEDIUM" ${param.doKho eq 'MEDIUM' ? 'selected' : ''}>Trung bình</option>
            <option value="HARD" ${param.doKho eq 'HARD' ? 'selected' : ''}>Khó</option>
        </select>
    </div>
    <div>
        <label>Từ khóa</label><br>
        <input type="text" name="q" value="<c:out value='${param.q}'/>" placeholder="Nội dung câu hỏi...">
    </div>
    <button type="submit" class="btn btn-primary">Lọc</button>
</form>

<table>
    <thead>
        <tr>
            <th>ID</th>
            <th>Nội dung &amp; Đáp án</th>
            <th>Học phần / Chương</th>
            <th>Độ khó / Loại</th>
            <th>Phiên bản / Chia sẻ</th>
            <th>Thao tác</th>
        </tr>
    </thead>
    <tbody>
        <c:if test="${empty cauHoiList}">
            <tr><td colspan="6" class="muted">Chưa có câu hỏi nào phù hợp.</td></tr>
        </c:if>
        <c:forEach var="ch" items="${cauHoiList}">
            <tr>
                <td>#${ch.id}</td>
                <td>
                    <strong><c:out value="${ch.phienBanHienTai.noiDung}"/></strong>
                    <ul style="margin:4px 0 0 18px; padding:0;">
                        <c:forEach var="pa" items="${ch.phuongAnList}">
                            <li>
                                <c:out value="${pa.noiDung}"/>
                                <c:if test="${pa.laDapAnDung}"><strong> (Đúng)</strong></c:if>
                            </li>
                        </c:forEach>
                    </ul>
                </td>
                <td>
                    <c:out value="${ch.tenHocPhan}"/><br>
                    <small class="muted"><c:out value="${ch.tenChuong}" default="Chưa gán chương"/></small>
                </td>
                <td>
                    <c:out value="${ch.phienBanHienTai.doKho}"/><br>
                    <small class="muted"><c:out value="${ch.phienBanHienTai.loaiCauHoi}"/></small>
                </td>
                <td>
                    v${ch.phienBanHienTai.soPhienBan}<br>
                    <small class="muted"><c:out value="${ch.phamViChiaSe}"/> · <c:out value="${ch.tenNguoiTao}"/></small>
                </td>
                <td class="actions">
                    <c:if test="${ch.nguoiTao eq sessionScope.authUser.id}">
                        <a class="btn" href="${pageContext.request.contextPath}/teacher/cau-hoi?action=edit&amp;id=${ch.id}">Sửa</a>
                        <form method="post" action="${pageContext.request.contextPath}/teacher/cau-hoi">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${ch.id}">
                            <input type="hidden" name="hocPhanId" value="${ch.hocPhanId}">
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
