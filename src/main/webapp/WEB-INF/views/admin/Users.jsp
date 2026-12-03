<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý tài khoản | Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
</head>
<body>
<%@ include file="/WEB-INF/views/shared/Header.jspf" %>
<h1>Quản lý tài khoản</h1>

<div class="box">
    <h2>${empty editUser ? 'Tạo tài khoản mới' : 'Cập nhật tài khoản'}</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/users">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <input type="hidden" name="action" value="${empty editUser ? 'create' : 'update'}">
        <c:if test="${not empty editUser}">
            <input type="hidden" name="id" value="${editUser.id}">
        </c:if>
        <div class="grid-2">
            <div>
                <c:if test="${empty editUser}">
                    <div class="field">
                        <label>Tên đăng nhập</label>
                        <input type="text" name="username" required>
                    </div>
                    <div class="field">
                        <label>Mật khẩu</label>
                        <input type="password" name="password" required>
                    </div>
                </c:if>
                <c:if test="${not empty editUser}">
                    <div class="field">
                        <label>Tên đăng nhập</label>
                        <input type="text" value="<c:out value='${editUser.username}'/>" disabled>
                    </div>
                    <div class="field">
                        <label>Mật khẩu mới (để trống nếu giữ nguyên)</label>
                        <input type="password" name="newPassword">
                    </div>
                </c:if>
                <div class="field">
                    <label>Họ và tên</label>
                    <input type="text" name="hoTen" required value="<c:out value='${editUser.hoTen}'/>">
                </div>
            </div>
            <div>
                <div class="field">
                    <label>Mã số sinh viên (nếu là STUDENT)</label>
                    <input type="text" name="maSoSinhVien" value="<c:out value='${editUser.maSoSinhVien}'/>">
                </div>
                <div class="field">
                    <label>Email</label>
                    <input type="email" name="email" value="<c:out value='${editUser.email}'/>">
                </div>
                <div class="field">
                    <label>Vai trò</label>
                    <select name="vaiTro">
                        <option value="STUDENT" ${editUser.vaiTro eq 'STUDENT' ? 'selected' : ''}>STUDENT</option>
                        <option value="TEACHER" ${editUser.vaiTro eq 'TEACHER' ? 'selected' : ''}>TEACHER</option>
                        <option value="ADMIN" ${editUser.vaiTro eq 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                    </select>
                </div>
                <c:if test="${not empty editUser}">
                    <div class="field">
                        <label>Trạng thái</label>
                        <select name="trangThai">
                            <option value="ACTIVE" ${editUser.trangThai eq 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                            <option value="LOCKED" ${editUser.trangThai eq 'LOCKED' ? 'selected' : ''}>LOCKED</option>
                        </select>
                    </div>
                </c:if>
            </div>
        </div>
        <button type="submit" class="btn btn-primary">${empty editUser ? 'Tạo tài khoản' : 'Lưu cập nhật'}</button>
        <c:if test="${not empty editUser}">
            <a class="btn" href="${pageContext.request.contextPath}/admin/users">Hủy sửa</a>
        </c:if>
    </form>
</div>

<form method="get" action="${pageContext.request.contextPath}/admin/users" class="inline-form">
    <input type="text" name="q" value="<c:out value='${param.q}'/>" placeholder="Tìm username, họ tên, MSSV...">
    <select name="vaiTro">
        <option value="">-- Tất cả vai trò --</option>
        <option value="ADMIN" ${param.vaiTro eq 'ADMIN' ? 'selected' : ''}>ADMIN</option>
        <option value="TEACHER" ${param.vaiTro eq 'TEACHER' ? 'selected' : ''}>TEACHER</option>
        <option value="STUDENT" ${param.vaiTro eq 'STUDENT' ? 'selected' : ''}>STUDENT</option>
    </select>
    <button type="submit" class="btn">Tìm</button>
</form>

<table>
    <thead>
        <tr>
            <th>Username</th>
            <th>Họ tên</th>
            <th>MSSV</th>
            <th>Email</th>
            <th>Vai trò</th>
            <th>Trạng thái</th>
            <th>Thao tác</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach var="u" items="${userList}">
            <tr>
                <td><c:out value="${u.username}"/></td>
                <td><c:out value="${u.hoTen}"/></td>
                <td><c:out value="${u.maSoSinhVien}"/></td>
                <td><c:out value="${u.email}"/></td>
                <td><c:out value="${u.vaiTro}"/></td>
                <td><c:out value="${u.trangThai}"/></td>
                <td class="actions">
                    <a class="btn" href="${pageContext.request.contextPath}/admin/users?editId=${u.id}">Sửa</a>
                    <form method="post" action="${pageContext.request.contextPath}/admin/users">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="action" value="toggle">
                        <input type="hidden" name="id" value="${u.id}">
                        <button type="submit" class="btn">${u.trangThai eq 'ACTIVE' ? 'Khóa' : 'Mở'}</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
</div>
</body>
</html>
