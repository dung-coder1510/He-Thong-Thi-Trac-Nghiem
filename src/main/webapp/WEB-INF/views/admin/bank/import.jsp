<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="adminSection" value="questions"/>
<!doctype html>
<html lang="vi">
<head>
    <title>Nhập câu hỏi từ Excel | StudentQuiz</title>
    <%@ include file="/WEB-INF/views/shared/assets.jspf" %>
</head>
<body>
    <header class="navbar sq-topbar">
        <div class="container-xl">
            <a class="sq-brand" href="${pageContext.request.contextPath}/admin/home"><span class="sq-mark" aria-hidden="true">S</span><span>Student<span class="sq-brand-accent">Quiz</span></span></a>
            <form method="post" action="${pageContext.request.contextPath}/logout" class="ms-auto">
                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                <button class="btn btn-outline-secondary" type="submit">Đăng xuất</button>
            </form>
        </div>
    </header>
    <div class="container-xl sq-admin">
        <%@ include file="/WEB-INF/views/admin/shared/navigation.jspf" %>
        <main class="sq-admin-main">
            <c:choose>
                <c:when test="${not empty editRow}"><ui:back path="/admin/questions/import" label="Bản nháp Excel"/></c:when>
                <c:otherwise><ui:back path="/admin/questions" label="Ngân hàng câu hỏi"/></c:otherwise>
            </c:choose>
            <h1 class="sq-page-title mb-3">Nhập câu hỏi từ Excel</h1>
            <%@ include file="/WEB-INF/views/admin/shared/feedback.jspf" %>
            <c:choose>
                <c:when test="${empty draftKey}">
                    <section class="card sq-section-card">
                        <div class="card-body">
                            <h2 class="h3">Chọn file Excel</h2>
                            <p class="text-secondary">Tải file lên để kiểm tra và chỉnh sửa. Hệ thống chỉ lưu câu hỏi khi bạn xác nhận.</p>
                            <a href="${pageContext.request.contextPath}/admin/questions/import/template" class="btn btn-outline-primary mb-3">Tải mẫu Excel</a>
                            <form action="${pageContext.request.contextPath}/admin/questions/import" method="post" enctype="multipart/form-data" class="d-grid gap-3">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <input type="hidden" name="action" value="upload">
                                <div>
                                    <label for="default-subject" class="form-label">Môn học mặc định</label>
                                    <select name="defaultSubject" id="default-subject" class="form-select">
                                        <option value="">Chọn sau hoặc dùng mã môn trong file</option>
                                        <c:forEach var="subject" items="${subjects}"><c:if test="${subject.active}">
                                            <option value="<c:out value='${subject.code}'/>"><c:out value="${subject.name}"/></option>
                                        </c:if></c:forEach>
                                    </select>
                                </div>
                                <div>
                                    <label for="workbook" class="form-label">File .xlsx</label>
                                    <input id="workbook" type="file" name="workbook" class="form-control" accept=".xlsx" required>
                                    <div class="form-hint">Tối đa 5 MB và 2.000 câu mỗi đợt.</div>
                                </div>
                                <div><button class="btn btn-primary" type="submit">Tải lên để kiểm tra</button></div>
                            </form>
                        </div>
                    </section>
                </c:when>
                <c:when test="${mapping}">
                    <p class="text-secondary"><c:out value="${filename}"/></p>
                    <section class="card sq-section-card mb-3">
                        <div class="card-body">
                            <h2 class="h3">Chọn trang tính và dòng tiêu đề</h2>
                            <form action="${pageContext.request.contextPath}/admin/questions/import" method="get" class="row g-3 align-items-end">
                                <input type="hidden" name="mapping" value="1">
                                <div class="col-sm">
                                    <label for="sheet" class="form-label">Trang tính</label>
                                    <select id="sheet" name="sheet" class="form-select">
                                        <c:forEach var="sheet" items="${sheets}">
                                            <option value="${sheet.index}" <c:if test="${sheet.index eq selectedSheet.index}">selected</c:if>><c:out value="${sheet.name}"/></option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-sm">
                                    <label for="header" class="form-label">Dòng tiêu đề</label>
                                    <input id="header" name="header" type="number" class="form-control" min="1" placeholder="${headerRow.number}">
                                </div>
                                <div class="col-auto"><button class="btn btn-outline-primary" type="submit">Xem cột</button></div>
                            </form>
                            <p class="form-hint mt-2 mb-0">Để trống số dòng để chọn dòng đầu có dữ liệu của trang tính.</p>
                        </div>
                    </section>
                    <section class="card sq-section-card">
                        <div class="card-body">
                            <h2 class="h3">Ghép cột từ dòng ${headerRow.number}</h2>
                            <p class="text-secondary">Nếu file thiếu cột, để trống trường đó và bổ sung ở bản nháp.</p>
                            <form method="post" action="${pageContext.request.contextPath}/admin/questions/import" class="d-grid gap-3">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="draftKey" value="<c:out value='${draftKey}'/>">
                        <input type="hidden" name="revision" value="${revision}">
                                <input type="hidden" name="action" value="map">
                                <input type="hidden" name="mapping" value="1">
                                <input type="hidden" name="sheet" value="${selectedSheet.index}">
                                <input type="hidden" name="header" value="${headerRow.number}">
                                <div class="row g-3">
                                    <c:forEach var="field" items="${fields}">
                                        <div class="col-md-6">
                                            <label class="form-label" for="col-${field.key}"><c:out value="${field.label}"/></label>
                                            <select class="form-select" id="col-${field.key}" name="column_${field.key}">
                                                <option value="">— Để trống —</option>
                                                <c:forEach var="cell" items="${headerRow.cells}" varStatus="col">
                                                    <option value="${col.count}" <c:if test="${suggestions[field.key] eq col.count}">selected</c:if>><c:out value="${col.count}"/> · <c:out value="${cell}"/></option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                    </c:forEach>
                                </div>
                                <div><button class="btn btn-primary" type="submit">Tạo bản xem trước</button></div>
                            </form>
                        </div>
                    </section>
                </c:when>
                <c:when test="${not empty editRow}">
                    <section class="card sq-section-card">
                        <div class="card-body">
                            <h2 class="h3">${editRow.sourceLine gt 0 ? 'Sửa dòng Excel ' : 'Câu hỏi thêm trên web'}<c:if test="${editRow.sourceLine gt 0}">${editRow.sourceLine}</c:if></h2>
                            <form action="${pageContext.request.contextPath}/admin/questions/import" method="post" class="d-grid gap-3">
                                <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="draftKey" value="<c:out value='${draftKey}'/>">
                        <input type="hidden" name="revision" value="${revision}">
                                <input type="hidden" name="id" value="${editRow.id}">
                                <div class="row g-3" data-import-catalog>
                                    <div class="col-sm-6">
                                        <label for="edit-subject" class="form-label">Môn học</label>
                                        <select id="edit-subject" class="form-select" name="subject" data-import-subject>
                                            <option value="">Chọn môn học</option>
                                            <c:if test="${empty selectedSubject and not empty editRow.subject}">
                                                <option value="<c:out value='${editRow.subject}'/>" selected data-unmatched>Chưa khớp với danh mục</option>
                                            </c:if>
                                            <c:forEach var="subject" items="${subjects}"><c:if test="${subject.active}">
                                                <option value="<c:out value='${subject.code}'/>" <c:if test="${subject.id eq selectedSubject.id}">selected</c:if>><c:out value="${subject.name}"/></option>
                                            </c:if></c:forEach>
                                        </select>
                                        <c:if test="${empty selectedSubject and not empty editRow.subject}">
                                            <div class="form-hint">Giá trị trong bản nháp <strong><c:out value="${editRow.subject}"/></strong>. Hãy chọn môn tương ứng.</div>
                                        </c:if>
                                    </div>
                                    <div class="col-sm-6">
                                        <label for="edit-topic" class="form-label">Chủ đề</label>
                                        <select id="edit-topic" class="form-select" name="topic" data-import-topic>
                                            <option value="">Chưa phân chủ đề</option>
                                            <c:if test="${empty selectedTopic and not empty editRow.topic}">
                                                <option value="<c:out value='${editRow.topic}'/>" selected data-unmatched>Chưa khớp với danh mục</option>
                                            </c:if>
                                            <c:forEach var="topic" items="${topics}"><c:if test="${topic.active and not empty subjectCodes[topic.subjectId]}">
                                                <option value="<c:out value='${topic.name}'/>" data-subject-code="<c:out value='${subjectCodes[topic.subjectId]}'/>"
                                                        <c:if test="${topic.id eq selectedTopic.id}">selected</c:if>><c:out value="${topic.name}"/></option>
                                            </c:if></c:forEach>
                                        </select>
                                        <c:if test="${empty selectedTopic and not empty editRow.topic}">
                                            <div class="form-hint">Giá trị trong bản nháp <strong><c:out value="${editRow.topic}"/></strong>. Hãy chọn chủ đề tương ứng.</div>
                                        </c:if>
                                        <div class="form-hint"><a href="${pageContext.request.contextPath}/admin/subjects" target="_blank" rel="noopener">Mở danh mục môn học</a></div>
                                    </div>
                                    <div class="col-sm-6">
                                        <label for="edit-difficulty" class="form-label">Độ khó</label>
                                        <select id="edit-difficulty" class="form-select" name="difficulty">
                                            <option value="">Chưa đặt</option>
                                            <c:if test="${not empty editRow.difficulty and empty difficultyLabels[editRow.difficulty]}">
                                                <option value="<c:out value='${editRow.difficulty}'/>" selected><c:out value="${editRow.difficulty}"/> (cần sửa)</option>
                                            </c:if>
                                            <c:forEach var="entry" items="${difficultyLabels}">
                                                <option value="${entry.key}" <c:if test="${entry.key eq editRow.difficulty}">selected</c:if>><c:out value="${entry.value}"/></option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-sm-6">
                                        <label for="edit-type" class="form-label">Dạng câu</label>
                                        <select id="edit-type" class="form-select" name="questionType">
                                            <option value="">Suy ra từ đáp án</option>
                                            <c:if test="${not empty editRow.questionType and empty answerTypeLabels[editRow.questionType]}">
                                                <option value="<c:out value='${editRow.questionType}'/>" selected><c:out value="${editRow.questionType}"/> (cần sửa)</option>
                                            </c:if>
                                            <c:forEach var="entry" items="${answerTypeLabels}">
                                                <option value="${entry.key}" <c:if test="${entry.key eq editRow.questionType}">selected</c:if>><c:out value="${entry.value}"/></option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                </div>
                                <div><label for="edit-content" class="form-label">Nội dung câu hỏi</label><textarea id="edit-content" name="content" rows="3" class="form-control"><c:out value="${editRow.content}"/></textarea></div>
                                <div class="row g-2">
                                    <c:forEach var="option" items="${editRow.options}" varStatus="loop">
                                        <div class="col-sm-6">
                                            <label class="form-label" for="edit-option-${loop.count}">Phương án ${optionLetters[loop.index]}</label>
                                            <input id="edit-option-${loop.count}" class="form-control" name="option_${optionLetters[loop.index]}" value="<c:out value='${option}'/>">
                                        </div>
                                    </c:forEach>
                                </div>
                                <div><label for="edit-answer" class="form-label">Đáp án đúng</label><input id="edit-answer" class="form-control" name="answer" placeholder="B hoặc A,C" value="<c:out value='${editRow.answer}'/>"></div>
                                <label class="form-check"><input type="checkbox" class="form-check-input" name="allowSimilar" value="yes" <c:if test="${editRow.allowSimilar}">checked</c:if>><span class="form-check-label">Tôi đã đối chiếu và muốn nhập nếu câu cùng nội dung nhưng khác phương án hoặc đáp án.</span></label>
                                <div class="d-flex flex-wrap gap-2">
                                    <button class="btn btn-primary" type="submit" name="action" value="edit">Lưu thay đổi vào bản nháp</button>
                                    <c:if test="${editRow.id ne 0}"><button class="btn btn-outline-danger" type="submit" name="action" value="remove">Bỏ dòng này</button></c:if>
                                </div>
                            </form>
                        </div>
                    </section>
                </c:when>
                <c:otherwise>
                    <p class="text-secondary"><c:out value="${filename}"/></p>
                    <details class="text-secondary mb-3">
                        <summary>Các cột đã ghép</summary>
                        <p class="mb-1">Trang tính <strong><c:out value="${sourceSheet}"/></strong> · Tiêu đề ở dòng ${sourceHeader}</p>
                        <p class="mb-1">Đã ghép
                            <c:forEach var="field" items="${recognizedFields}" varStatus="loop"><c:if test="${not loop.first}">, </c:if><c:out value="${field}"/></c:forEach>
                        </p>
                        <c:if test="${not empty missingFields}">
                            <p class="mb-0">Cột để trống hoặc dùng giá trị mặc định
                                <c:forEach var="field" items="${missingFields}" varStatus="loop"><c:if test="${not loop.first}">, </c:if><c:out value="${field}"/></c:forEach>
                            </p>
                        </c:if>
                    </details>
                    <div class="d-flex flex-wrap gap-2 mb-3">
                        <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/admin/questions/import?row=new">Thêm câu trong bản nháp</a>
                        <c:if test="${canRemap}"><a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/questions/import?mapping=1">Ghép cột lại</a></c:if>
                    </div>
                    <c:if test="${not empty review}">
                        <section class="card sq-section-card mb-3" aria-labelledby="bulk-catalog-title">
                            <div class="card-body">
                                <h2 class="h3" id="bulk-catalog-title">Gán môn học, chủ đề và độ khó hàng loạt</h2>
                                <p class="text-secondary">Áp dụng cho các câu đang chờ nhập trong file. Để trống mục nào nếu muốn giữ nguyên mục đó.</p>
                                <div class="row g-3 align-items-end" data-import-catalog data-topics-without-subject>
                                    <div class="col-sm-6 col-xl-3">
                                        <label for="bulk-subject" class="form-label">Môn học</label>
                                        <select id="bulk-subject" name="bulkSubject" class="form-select" form="import-review" data-import-subject>
                                            <option value="">Giữ nguyên môn học</option>
                                            <c:forEach var="subject" items="${subjects}"><c:if test="${subject.active}">
                                                <option value="<c:out value='${subject.code}'/>" <c:if test="${subject.code eq param.bulkSubject}">selected</c:if>><c:out value="${subject.name}"/></option>
                                            </c:if></c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-sm-6 col-xl-3">
                                        <label for="bulk-topic" class="form-label">Chủ đề</label>
                                        <select id="bulk-topic" name="bulkTopic" class="form-select" form="import-review" data-import-topic>
                                            <option value="">Giữ nguyên chủ đề</option>
                                            <c:forEach var="topic" items="${topics}"><c:if test="${topic.active and not empty subjectCodes[topic.subjectId]}">
                                                <option value="${topic.id}" data-subject-code="<c:out value='${subjectCodes[topic.subjectId]}'/>"
                                                        <c:if test="${topic.id.toString() eq param.bulkTopic}">selected</c:if>><c:out value="${topic.name}"/> · <c:out value="${subjectNames[topic.subjectId]}"/></option>
                                            </c:if></c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-sm-6 col-xl-3">
                                        <label for="bulk-difficulty" class="form-label">Độ khó</label>
                                        <select id="bulk-difficulty" name="bulkDifficulty" class="form-select" form="import-review">
                                            <option value="">Giữ nguyên độ khó</option>
                                            <option value="EASY" <c:if test="${param.bulkDifficulty eq 'EASY'}">selected</c:if>>Dễ</option>
                                            <option value="MEDIUM" <c:if test="${param.bulkDifficulty eq 'MEDIUM'}">selected</c:if>>Trung bình</option>
                                            <option value="HARD" <c:if test="${param.bulkDifficulty eq 'HARD'}">selected</c:if>>Khó</option>
                                        </select>
                                    </div>
                                    <div class="col-sm-6 col-xl-3">
                                        <label for="bulk-mode" class="form-label">Phạm vi</label>
                                        <select class="form-select" id="bulk-mode" name="catalogMode" form="import-review">
                                            <option value="blank">Chỉ điền ô còn trống</option>
                                            <option value="all" <c:if test="${param.catalogMode eq 'all'}">selected</c:if>>Thay giá trị cho toàn bộ câu</option>
                                        </select>
                                    </div>
                                    <div class="col-12"><button class="btn btn-outline-primary" type="submit" name="action" value="applyCatalog" form="import-review">Áp dụng vào bản nháp</button></div>
                                </div>
                            </div>
                        </section>
                    </c:if>
                    <form id="import-review" method="post" action="${pageContext.request.contextPath}/admin/questions/import" class="card sq-section-card">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="draftKey" value="<c:out value='${draftKey}'/>">
                        <input type="hidden" name="revision" value="${revision}">
                        <div class="card-header d-flex flex-wrap gap-2">
                            <h2 class="card-title">Bản xem trước</h2>
                            <c:if test="${not empty review}">
                                <button class="btn btn-sm btn-outline-primary ms-auto" type="submit" name="action" value="saveDifficulty">Lưu độ khó từng câu</button>
                            </c:if>
                        </div>
                        <c:choose>
                            <c:when test="${empty review}"><p class="card-body mb-0">Bản nháp đã hết câu chờ xử lý.</p></c:when>
                            <c:otherwise>
                                <p class="px-3 pt-3 mb-2 text-secondary">${review.size()} câu đang chờ · ${validCount} câu đủ điều kiện · ${review.size() - validCount} câu cần xem lại</p>
                                <div class="table-responsive">
                                    <table class="table table-vcenter card-table">
                                        <thead><tr>
                                            <th scope="col"><input type="checkbox" class="form-check-input" aria-label="Chọn mọi câu hợp lệ" data-select-import <c:if test="${validCount gt 0}">checked</c:if>></th>
                                            <th scope="col">Dòng</th><th scope="col">Câu hỏi</th><th scope="col">Độ khó</th><th scope="col">Kiểm tra</th><th scope="col">Thao tác</th>
                                        </tr></thead>
                                        <tbody>
                                            <c:forEach var="item" items="${review}">
                                                <tr>
                                                    <td><input type="checkbox" class="form-check-input" name="rows" value="${item.row.id}"
                                                               aria-label="Chọn câu ${item.row.id}" <c:choose><c:when test="${item.valid}">checked</c:when><c:otherwise>disabled</c:otherwise></c:choose>></td>
                                                    <td>${item.row.sourceLine gt 0 ? item.row.sourceLine : 'Thêm mới'}
                                                        <c:if test="${not empty item.row.reference}"><small class="d-block text-secondary">STT <c:out value="${item.row.reference}"/></small></c:if>
                                                    </td>
                                                    <td>
                                                        <span class="sq-bank-content"><c:out value="${item.row.content}" default=""/></span>
                                                        <small class="text-secondary"><c:out value="${item.row.subject}"/> <c:out value="${item.row.topic}"/>
                                                            · <c:out value="${answerTypeLabels[item.row.questionType]}" default="Chưa xác định dạng"/>
                                                        </small>
                                                        <details class="mt-1">
                                                            <summary>Phương án và đáp án</summary>
                                                            <ol type="A" class="mb-1">
                                                                <c:forEach var="option" items="${item.row.options}"><li class="sq-bank-content"><c:out value="${option}"/></li></c:forEach>
                                                            </ol>
                                                            <small>Đáp án đúng <c:out value="${item.row.answer}"/></small>
                                                        </details>
                                                    </td>
                                                    <td>
                                                        <select class="form-select form-select-sm" name="rowDifficulty_${item.row.id}"
                                                                aria-label="Độ khó của câu ${item.row.id}">
                                                            <option value="" <c:if test="${empty item.row.difficulty}">selected</c:if>>Chưa đặt</option>
                                                            <option value="EASY" <c:if test="${item.row.difficulty eq 'EASY'}">selected</c:if>>Dễ</option>
                                                            <option value="MEDIUM" <c:if test="${item.row.difficulty eq 'MEDIUM'}">selected</c:if>>Trung bình</option>
                                                            <option value="HARD" <c:if test="${item.row.difficulty eq 'HARD'}">selected</c:if>>Khó</option>
                                                            <c:if test="${not empty item.row.difficulty and empty difficultyLabels[item.row.difficulty]}">
                                                                <option value="KEEP" selected>Cần sửa</option>
                                                            </c:if>
                                                        </select>
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${item.valid}"><span class="badge bg-green-lt">Hợp lệ</span></c:when>
                                                            <c:otherwise><span class="text-danger"><c:out value="${item.issue}"/></span>
                                                                <c:if test="${not empty item.existingId}"><a class="d-block" href="${pageContext.request.contextPath}/admin/questions/edit?id=${item.existingId}">Xem câu trong ngân hàng</a></c:if>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td><a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/questions/import?row=${item.row.id}">Sửa</a></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                                <div class="card-footer d-flex flex-wrap gap-2">
                                    <button class="btn btn-outline-secondary" type="submit" name="action" value="check">Kiểm tra lại</button>
                                    <button class="btn btn-primary" type="submit" name="action" value="confirm" <c:if test="${validCount eq 0}">disabled</c:if>>Xác nhận nhập các câu đã chọn</button>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </form>
                </c:otherwise>
            </c:choose>
            <c:if test="${not empty draftKey}">
                <form action="${pageContext.request.contextPath}/admin/questions/import" method="post" class="mt-3">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="draftKey" value="<c:out value='${draftKey}'/>">
                        <input type="hidden" name="revision" value="${revision}">
                    <button class="btn btn-outline-secondary" type="submit" name="action" value="discard">Đóng bản nháp</button>
                    <small class="text-secondary">Các dòng chưa nhập sẽ bị bỏ.</small>
                </form>
            </c:if>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/assets/vendor/tabler/tabler.min.js"></script>
    <script defer src="${pageContext.request.contextPath}/assets/js/question-import.js"></script>
</body>
</html>
