<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty mauDe ? 'Tạo mẫu đề' : 'Sửa mẫu đề'} | Giáo viên</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/simple.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/student.css?v=20261203-2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/teacher.css?v=20261203-1">
</head>
<body class="st-body tc-body">
<%@ include file="/WEB-INF/views/teacher/TeacherShellTop.jspf" %>
<p><a href="${pageContext.request.contextPath}/teacher/mau-de-thi">← Quay lại ngân hàng đề</a></p>
<h1>${empty mauDe ? 'Tạo mẫu đề mới' : 'Cập nhật mẫu đề'}</h1>

<c:if test="${empty mauDe}">
    <form method="get" action="${pageContext.request.contextPath}/teacher/mau-de-thi" class="inline-form">
        <input type="hidden" name="action" value="new">
        <label>Chọn học phần:</label>
        <select name="hocPhanId" onchange="this.form.submit()">
            <c:forEach var="hp" items="${hocPhanList}">
                <option value="${hp.id}" ${selectedHocPhanId eq hp.id ? 'selected' : ''}><c:out value="${hp.maMonHoc} - ${hp.tenHocPhan}"/></option>
            </c:forEach>
        </select>
    </form>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/teacher/mau-de-thi" class="box">
    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
    <input type="hidden" name="hocPhanId" value="${selectedHocPhanId}">
    <c:if test="${not empty mauDe}">
        <input type="hidden" name="id" value="${mauDe.id}">
    </c:if>

    <div class="grid-2">
        <div class="field">
            <label>Tiêu đề mẫu đề</label>
            <input type="text" name="tieuDe" required value="<c:out value='${mauDe.tieuDe}'/>">
        </div>
        <div class="field">
            <label>Chế độ tạo đề</label>
            <select id="cheDoSelect" name="cheDoTaoDe" onchange="toggleMode()">
                <option value="FIXED" ${mauDe.cheDoTaoDe eq 'FIXED' ? 'selected' : ''}>1. Đề cố định (FIXED)</option>
                <option value="MATRIX" ${empty mauDe or mauDe.cheDoTaoDe eq 'MATRIX' ? 'selected' : ''}>2. Ma trận ngẫu nhiên (MATRIX)</option>
                <option value="HYBRID" ${mauDe.cheDoTaoDe eq 'HYBRID' ? 'selected' : ''}>3. Kết hợp Ghim + Loại trừ + Ma trận (HYBRID)</option>
            </select>
        </div>
        <div class="field">
            <label>Phạm vi chia sẻ</label>
            <select name="phamViChiaSe">
                <option value="SHARED" ${empty mauDe or mauDe.phamViChiaSe eq 'SHARED' ? 'selected' : ''}>Dùng chung (SHARED)</option>
                <option value="PRIVATE" ${mauDe.phamViChiaSe eq 'PRIVATE' ? 'selected' : ''}>Riêng tôi (PRIVATE)</option>
            </select>
        </div>
        <div class="field">
            <label>Mô tả</label>
            <input type="text" name="moTa" value="<c:out value='${mauDe.moTa}'/>">
        </div>
    </div>

    <div id="matrixSection" class="box">
        <div class="actions" style="justify-content: space-between;">
            <h3>Quy tắc Ma trận rút câu ngẫu nhiên</h3>
            <button type="button" class="btn" onclick="addRuleRow()">+ Thêm dòng ma trận</button>
        </div>
        <table id="rulesTable">
            <thead><tr><th>Chương</th><th>Độ khó</th><th>Số lượng câu</th><th></th></tr></thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty mauDe and not empty mauDe.quyTacList}">
                        <c:forEach var="r" items="${mauDe.quyTacList}">
                            <tr>
                                <td>
                                    <select name="ruleChuongId">
                                        <option value="">-- Mọi chương --</option>
                                        <c:forEach var="c" items="${chuongList}">
                                            <option value="${c.id}" ${r.chuongId eq c.id ? 'selected' : ''}><c:out value="${c.tenChuong}"/></option>
                                        </c:forEach>
                                    </select>
                                </td>
                                <td>
                                    <select name="ruleDoKho">
                                        <option value="">-- Mọi độ khó --</option>
                                        <option value="EASY" ${r.doKho eq 'EASY' ? 'selected' : ''}>EASY</option>
                                        <option value="MEDIUM" ${r.doKho eq 'MEDIUM' ? 'selected' : ''}>MEDIUM</option>
                                        <option value="HARD" ${r.doKho eq 'HARD' ? 'selected' : ''}>HARD</option>
                                    </select>
                                </td>
                                <td><input type="number" name="ruleSoLuong" min="0" value="${r.soLuongCau}" style="width:90px;"></td>
                                <td><button type="button" class="btn" onclick="this.closest('tr').remove()">Xóa</button></td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td>
                                <select name="ruleChuongId">
                                    <option value="">-- Mọi chương --</option>
                                    <c:forEach var="c" items="${chuongList}">
                                        <option value="${c.id}"><c:out value="${c.tenChuong}"/></option>
                                    </c:forEach>
                                </select>
                            </td>
                            <td>
                                <select name="ruleDoKho">
                                    <option value="">-- Mọi độ khó --</option>
                                    <option value="EASY">EASY</option>
                                    <option value="MEDIUM">MEDIUM</option>
                                    <option value="HARD">HARD</option>
                                </select>
                            </td>
                            <td><input type="number" name="ruleSoLuong" min="0" value="1" style="width:90px;"></td>
                            <td><button type="button" class="btn" onclick="this.closest('tr').remove()">Xóa</button></td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>

    <div id="questionSection" class="box">
        <h3>Chọn câu hỏi từ Ngân hàng</h3>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Nội dung</th>
                    <th>Chương / Độ khó</th>
                    <th class="col-fixed">Chọn cố định</th>
                    <th class="col-hybrid">Chế độ kết hợp</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="ch" items="${cauHoiBank}">
                    <c:set var="ruleVal" value="${questionRuleMap[ch.id]}"/>
                    <tr>
                        <td>#${ch.id}<input type="hidden" name="questionIds" value="${ch.id}"></td>
                        <td><c:out value="${ch.phienBanHienTai.noiDung}"/></td>
                        <td><c:out value="${ch.tenChuong}" default="Chưa có"/> · <c:out value="${ch.phienBanHienTai.doKho}"/></td>
                        <td class="col-fixed">
                            <input type="checkbox" name="fixed_${ch.id}" value="1" ${ruleVal eq 'FIXED' ? 'checked' : ''}> Chọn
                        </td>
                        <td class="col-hybrid">
                            <select name="hybrid_${ch.id}">
                                <option value="NONE" ${empty ruleVal ? 'selected' : ''}>Để rút ngẫu nhiên</option>
                                <option value="PINNED" ${ruleVal eq 'PINNED' ? 'selected' : ''}>Ghim bắt buộc (PINNED)</option>
                                <option value="EXCLUDED" ${ruleVal eq 'EXCLUDED' ? 'selected' : ''}>Loại trừ (EXCLUDED)</option>
                            </select>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <button type="submit" class="btn btn-primary">Lưu mẫu đề &amp; Rút thử</button>
</form>

<script>
function toggleMode() {
    var mode = document.getElementById('cheDoSelect').value;
    document.getElementById('matrixSection').style.display = (mode === 'FIXED') ? 'none' : 'block';
    document.getElementById('questionSection').style.display = (mode === 'MATRIX') ? 'none' : 'block';
    document.querySelectorAll('.col-fixed').forEach(function(el) { el.style.display = (mode === 'FIXED') ? '' : 'none'; });
    document.querySelectorAll('.col-hybrid').forEach(function(el) { el.style.display = (mode === 'HYBRID') ? '' : 'none'; });
}
function addRuleRow() {
    var tbody = document.querySelector('#rulesTable tbody');
    var first = tbody.rows[0].cloneNode(true);
    first.querySelector('input[name="ruleSoLuong"]').value = 1;
    tbody.appendChild(first);
}
toggleMode();
</script>
<%@ include file="/WEB-INF/views/teacher/TeacherShellBottom.jspf" %>
</body>
</html>
