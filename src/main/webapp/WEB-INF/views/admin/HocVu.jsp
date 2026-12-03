<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quản lý học vụ | Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
</head>
<body>
<%@ include file="/WEB-INF/views/shared/Header.jspf" %>
<h1>Danh mục học vụ (Khóa học → Học kỳ → Khoa → Học phần)</h1>

<div class="grid-2">
    <div class="box">
        <h2>Khóa học</h2>
        <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu" class="inline-form">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="action" value="addKhoaHoc">
            <input type="text" name="maKhoaHoc" placeholder="Mã (K2025)" required>
            <input type="text" name="tenKhoaHoc" placeholder="Tên (Khóa 2025)" required>
            <button type="submit" class="btn btn-primary">Thêm</button>
        </form>
        <table>
            <thead><tr><th>Mã</th><th>Tên khóa</th><th>Trạng thái</th><th></th></tr></thead>
            <tbody>
                <c:forEach var="kh" items="${khoaHocList}">
                    <tr>
                        <td><c:out value="${kh.maKhoaHoc}"/></td>
                        <td><c:out value="${kh.tenKhoaHoc}"/></td>
                        <td>${kh.dangHoatDong ? 'Hoạt động' : 'Ngừng'}</td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="action" value="toggleKhoaHoc">
                                <input type="hidden" name="id" value="${kh.id}">
                                <button type="submit" class="btn">${kh.dangHoatDong ? 'Ẩn' : 'Bật'}</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="box">
        <h2>Khoa</h2>
        <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu" class="inline-form">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="action" value="addKhoa">
            <input type="text" name="maKhoa" placeholder="Mã khoa (CNTT)" required>
            <input type="text" name="tenKhoa" placeholder="Tên khoa" required>
            <button type="submit" class="btn btn-primary">Thêm</button>
        </form>
        <table>
            <thead><tr><th>Mã</th><th>Tên khoa</th><th>Trạng thái</th><th></th></tr></thead>
            <tbody>
                <c:forEach var="k" items="${khoaList}">
                    <tr>
                        <td><c:out value="${k.maKhoa}"/></td>
                        <td><c:out value="${k.tenKhoa}"/></td>
                        <td>${k.dangHoatDong ? 'Hoạt động' : 'Ngừng'}</td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="action" value="toggleKhoa">
                                <input type="hidden" name="id" value="${k.id}">
                                <button type="submit" class="btn">${k.dangHoatDong ? 'Ẩn' : 'Bật'}</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div class="box">
    <h2>Học kỳ</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu" class="inline-form">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <input type="hidden" name="action" value="addHocKy">
        <select name="khoaHocId" required>
            <option value="">-- Chọn khóa học --</option>
            <c:forEach var="kh" items="${khoaHocList}">
                <option value="${kh.id}"><c:out value="${kh.tenKhoaHoc}"/></option>
            </c:forEach>
        </select>
        <input type="text" name="maHocKy" placeholder="Mã HK (HK1)" required>
        <input type="text" name="tenHocKy" placeholder="Tên HK (Học kỳ 1)" required>
        <input type="date" name="ngayBatDau" title="Từ ngày">
        <input type="date" name="ngayKetThuc" title="Đến ngày">
        <button type="submit" class="btn btn-primary">Thêm học kỳ</button>
    </form>
    <table>
        <thead><tr><th>Khóa học</th><th>Mã HK</th><th>Tên học kỳ</th><th>Thời gian</th><th>Trạng thái</th><th></th></tr></thead>
        <tbody>
            <c:forEach var="hk" items="${hocKyList}">
                <tr>
                    <td><c:out value="${hk.tenKhoaHoc}"/></td>
                    <td><c:out value="${hk.maHocKy}"/></td>
                    <td><c:out value="${hk.tenHocKy}"/></td>
                    <td><c:out value="${hk.ngayBatDau}"/> → <c:out value="${hk.ngayKetThuc}"/></td>
                    <td>${hk.dangHoatDong ? 'Hoạt động' : 'Ngừng'}</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="toggleHocKy">
                            <input type="hidden" name="id" value="${hk.id}">
                            <button type="submit" class="btn">${hk.dangHoatDong ? 'Ẩn' : 'Bật'}</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<div class="box">
    <h2>Học phần cố định (Môn học gốc)</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu" class="inline-form">
        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
        <input type="hidden" name="action" value="addHocPhan">
        <input type="text" name="maMonHoc" placeholder="Mã môn (IT101)" required>
        <input type="text" name="tenHocPhan" placeholder="Tên học phần (Lập trình)" required>
        <select name="khoaId" required>
            <option value="">-- Chọn khoa --</option>
            <c:forEach var="k" items="${khoaList}">
                <option value="${k.id}"><c:out value="${k.tenKhoa}"/></option>
            </c:forEach>
        </select>
        <input type="number" name="soTinChi" value="3" min="1" max="20" placeholder="Số TC" required>
        <button type="submit" class="btn btn-primary">Thêm học phần</button>
    </form>
    <table>
        <thead><tr><th>Mã môn</th><th>Tên học phần</th><th>Khoa</th><th>Số tín chỉ</th><th>Trạng thái</th><th></th></tr></thead>
        <tbody>
            <c:forEach var="hp" items="${hocPhanList}">
                <tr>
                    <td><c:out value="${hp.maMonHoc}"/></td>
                    <td><c:out value="${hp.tenHocPhan}"/></td>
                    <td><c:out value="${hp.tenKhoa}"/></td>
                    <td><c:out value="${hp.soTinChi}"/></td>
                    <td>${hp.dangHoatDong ? 'Hoạt động' : 'Ngừng'}</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/admin/hoc-vu">
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="action" value="toggleHocPhan">
                            <input type="hidden" name="id" value="${hp.id}">
                            <button type="submit" class="btn">${hp.dangHoatDong ? 'Ẩn' : 'Bật'}</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>
</div>
</body>
</html>
