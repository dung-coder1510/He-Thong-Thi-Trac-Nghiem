<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý lớp học phần | Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
</head>
<body>
<%@ include file="/WEB-INF/views/shared/Header.jspf" %>
<h1>Quản lý Lớp học phần</h1>

<div class="box">
    <h2>Mở lớp học phần mới</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/lop-hoc-phan" class="inline-form">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <input type="hidden" name="action" value="create">
        <div>
            <label>Mã lớp (PK)</label><br>
            <input type="text" name="maHocPhan" placeholder="VD: 24.13" required>
        </div>
        <div>
            <label>Tên lớp học phần</label><br>
            <input type="text" name="tenLopHocPhan" placeholder="VD: Lập trình K26 HK1" required>
        </div>
        <div>
            <label>Khóa học</label><br>
            <select name="khoaHocId" required>
                <c:forEach var="kh" items="${khoaHocList}">
                    <option value="${kh.id}"><c:out value="${kh.tenKhoaHoc}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label>Học kỳ</label><br>
            <select name="hocKyId" required>
                <c:forEach var="hk" items="${hocKyList}">
                    <option value="${hk.id}"><c:out value="${hk.tenKhoaHoc} - ${hk.tenHocKy}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label>Khoa</label><br>
            <select name="khoaId" required>
                <c:forEach var="k" items="${khoaList}">
                    <option value="${k.id}"><c:out value="${k.tenKhoa}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label>Học phần cố định</label><br>
            <select name="hocPhanId" required>
                <c:forEach var="hp" items="${hocPhanList}">
                    <option value="${hp.id}"><c:out value="${hp.maMonHoc} - ${hp.tenHocPhan}"/></option>
                </c:forEach>
            </select>
        </div>
        <div>
            <label>Giáo viên phụ trách</label><br>
            <select name="giaoVienId" required>
                <c:forEach var="gv" items="${teacherList}">
                    <option value="${gv.id}"><c:out value="${gv.hoTen} (${gv.username})"/></option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Mở lớp</button>
    </form>
</div>

<form method="get" action="${pageContext.request.contextPath}/admin/lop-hoc-phan" class="inline-form">
    <input type="text" name="q" value="<c:out value='${param.q}'/>" placeholder="Tìm mã lớp, tên lớp...">
    <button type="submit" class="btn">Tìm</button>
</form>

<table>
    <thead>
        <tr>
            <th>Mã lớp</th>
            <th>Tên lớp học phần</th>
            <th>Học phần</th>
            <th>Khóa / Học kỳ / Khoa</th>
            <th>Giáo viên</th>
            <th>Sĩ số</th>
            <th>Trạng thái</th>
            <th>Đổi trạng thái</th>
        </tr>
    </thead>
    <tbody>
        <c:forEach var="lop" items="${lopList}">
            <tr>
                <td><strong><c:out value="${lop.maHocPhan}"/></strong></td>
                <td><c:out value="${lop.tenLopHocPhan}"/></td>
                <td><c:out value="${lop.maMonHoc} - ${lop.tenHocPhan}"/></td>
                <td><c:out value="${lop.tenKhoaHoc} / ${lop.tenHocKy} / ${lop.tenKhoa}"/></td>
                <td><c:out value="${lop.tenGiaoVien}"/></td>
                <td>${lop.soSinhVien}</td>
                <td><c:out value="${lop.trangThai}"/></td>
                <td>
                    <form method="post" action="${pageContext.request.contextPath}/admin/lop-hoc-phan" class="inline-form">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="action" value="status">
                        <input type="hidden" name="maHocPhan" value="<c:out value='${lop.maHocPhan}'/>">
                        <select name="trangThai">
                            <option value="OPEN" ${lop.trangThai eq 'OPEN' ? 'selected' : ''}>OPEN</option>
                            <option value="CLOSED" ${lop.trangThai eq 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                            <option value="ARCHIVED" ${lop.trangThai eq 'ARCHIVED' ? 'selected' : ''}>ARCHIVED</option>
                        </select>
                        <button type="submit" class="btn">Lưu</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
</div>
</body>
</html>
