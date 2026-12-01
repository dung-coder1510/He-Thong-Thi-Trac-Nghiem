package controller.admin;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import controller.auth.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import model.bean.AuthenticatedUser;
import model.bean.Subject;
import model.bean.SubjectTopic;
import model.bo.BankBO.InputException;
import model.bo.QuestionImportBO;
import model.bo.QuestionImportBO.CatalogSelection;
import model.bo.QuestionImportBO.DraftRow;
import model.bo.QuestionImportBO.Review;
import model.bo.QuestionImportExcel;
import model.bo.QuestionImportExcel.Field;
import model.bo.QuestionImportExcel.Header;
import model.bo.QuestionImportExcel.RawRow;
import model.bo.QuestionImportExcel.RawSheet;

@WebServlet({"/admin/questions/import", "/admin/questions/import/template"})
@MultipartConfig(fileSizeThreshold = 256 * 1024, maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024)
public final class QuestionImportServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String PATH = "/admin/questions/import";
    private static final String VIEW = "/WEB-INF/views/admin/bank/import.jsp";
    private static final String SESSION_DRAFT = QuestionImportServlet.class.getName() + ".draft";
    private static final List<String> OPTION_LETTERS = List.of("A", "B", "C", "D", "E", "F");
    private static final Map<String, String> ANSWER_TYPE_LABELS;

    static {
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put("SINGLE_CHOICE", "Một đáp án đúng");
        labels.put("MULTIPLE_CHOICE", "Nhiều đáp án đúng");
        ANSWER_TYPE_LABELS = Collections.unmodifiableMap(labels);
    }

    private final QuestionImportExcel excel = new QuestionImportExcel();
    private final QuestionImportBO bank = new QuestionImportBO();

    private static final class Draft {
        private final String key = UUID.randomUUID().toString();
        private final BigInteger owner;
        private final String filename;
        private final String defaultSubject;
        private final List<RawSheet> worksheets;
        private List<DraftRow> rows;
        private String sourceSheet;
        private int sourceHeader;
        private List<String> recognized;
        private List<String> missing;
        private int revision = 1;
        private int nextId;
        private boolean edited;

        private Draft(BigInteger owner, String filename, String defaultSubject, List<RawSheet> worksheets) {
            this.owner = owner;
            this.filename = filename;
            this.defaultSubject = defaultSubject;
            this.worksheets = worksheets;
        }

        private void map(List<DraftRow> rows, RawSheet sheet, int line, Map<Field, Integer> fields) {
            this.rows = rows;
            sourceSheet = sheet.name();
            sourceHeader = line;
            recognized = java.util.Arrays.stream(Field.values()).filter(fields::containsKey).map(Field::getLabel).toList();
            missing = java.util.Arrays.stream(Field.values()).filter(field -> !fields.containsKey(field))
                    .map(Field::getLabel).toList();
            nextId = rows.stream().mapToInt(DraftRow::id).max().orElse(0) + 1;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if ((PATH + "/template").equals(request.getServletPath())) {
            AuthSession.noStore(response);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=StudentQuiz-CauHoi.xlsx");
            excel.template(response.getOutputStream());
            return;
        }

        AuthenticatedUser user = AuthSession.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        HttpSession session = request.getSession();
        synchronized (session) {
            try {
                show(request, response, draft(session, user));
            } catch (InputException error) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, error.getMessage());
            } catch (SQLException error) {
                databaseError(request, response, error);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        if (!PATH.equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        AuthenticatedUser user = AuthSession.getUser(request);
        try {
            if (user == null || !AuthSession.validCsrf(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } catch (IllegalStateException error) {
            response.sendError(413, "File Excel vượt quá giới hạn 5 MB.");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        synchronized (session) {
            Draft draft = draft(session, user);
            try {
                String action = param(request, "action");
                String feedback;
                if ("upload".equals(action)) {
                    if (draft != null) throw new InputException("Hãy đóng bản nháp hiện tại trước khi tải file khác.");
                    Draft uploaded = upload(request, user);
                    session.setAttribute(SESSION_DRAFT, uploaded);
                    feedback = uploaded.rows == null
                            ? "Đã tải file Excel. Chọn trang tính và ghép cột để xem trước câu hỏi."
                            : "Đã tải file Excel. Hãy rà soát câu hỏi trong bản nháp trước khi xác nhận nhập.";
                } else {
                    verifyDraft(request, draft);
                    feedback = switch (action) {
                        case "map" -> {
                            remap(request, draft);
                            yield "Đã ghép cột Excel. Hãy kiểm tra kết quả nhận dạng trong bản nháp.";
                        }
                        case "edit" -> {
                            boolean added = edit(request, draft);
                            yield added ? "Đã thêm câu hỏi vào bản nháp." : "Đã cập nhật câu hỏi trong bản nháp.";
                        }
                        case "remove" -> {
                            remove(request, draft);
                            yield "Đã bỏ câu hỏi khỏi bản nháp.";
                        }
                        case "applyCatalog" -> "Đã áp dụng phân loại cho " + applyCatalog(request, draft)
                                + " câu trong bản nháp.";
                        case "confirm" -> "Đã nhập " + confirm(request, draft, user) + " câu đã chọn vào ngân hàng câu hỏi.";
                        case "discard" -> {
                            session.removeAttribute(SESSION_DRAFT);
                            yield "Đã đóng bản nháp nhập Excel.";
                        }
                        case "check" -> {
                            updateRows(draft, readRowDifficulties(request, draft));
                            yield "Đã kiểm tra lại bản nháp. Xem trạng thái của từng câu trong bảng.";
                        }
                        case "saveDifficulty" -> {
                            int changed = updateRows(draft, readRowDifficulties(request, draft));
                            yield changed == 0 ? "Độ khó của các câu đang giữ nguyên."
                                    : "Đã cập nhật độ khó cho " + changed + " câu trong bản nháp.";
                        }
                        default -> throw new InputException("Thao tác nhập không hợp lệ.");
                    };
                }
                BankFeedback.save(request, PATH, feedback);
                response.sendRedirect(request.getContextPath() + PATH);
            } catch (InputException error) {
                response.setStatus(422);
                request.setAttribute("error", error.getMessage());
                try {
                    show(request, response, draft);
                } catch (InputException viewError) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, viewError.getMessage());
                } catch (SQLException dbError) {
                    databaseError(request, response, dbError);
                }
            } catch (SQLException error) {
                databaseError(request, response, error);
            }
        }
    }

    private Draft upload(HttpServletRequest request, AuthenticatedUser user) throws InputException {
        Part file;
        try {
            file = request.getPart("workbook");
        } catch (IllegalStateException error) {
            throw new InputException("File Excel vượt quá giới hạn 5 MB.");
        } catch (IOException | ServletException error) {
            throw new InputException("Không đọc được file tải lên. Hãy chọn lại một file .xlsx.");
        }
        if (file == null || file.getSize() == 0 || file.getSubmittedFileName() == null) {
            throw new InputException("Chọn một file Excel .xlsx.");
        }

        try {
            String path = file.getSubmittedFileName().replace('\\', '/');
            String filename = path.substring(path.lastIndexOf('/') + 1);
            if (!filename.toLowerCase(Locale.ROOT).endsWith(".xlsx") || filename.length() > 255) {
                throw new InputException("Chọn file Excel .xlsx có tên hợp lệ.");
            }
            List<RawSheet> sheets;
            try (InputStream input = file.getInputStream()) {
                sheets = excel.read(input);
            } catch (IOException | RuntimeException error) {
                throw new InputException("Không đọc được file .xlsx. Kiểm tra định dạng, mật khẩu bảo vệ hoặc dung lượng rồi thử lại.");
            }
            Draft result = new Draft(user.getId(), filename, param(request, "defaultSubject"), sheets);
            Header header = excel.detect(sheets);
            if (header != null) {
                result.map(bank.rows(header.sheet(), header.row().number(), header.fields(), result.defaultSubject),
                        header.sheet(), header.row().number(), header.fields());
            }
            return result;
        } finally {
            try {
                file.delete();
            } catch (IOException error) {
                getServletContext().log("Could not remove a temporary import upload.", error);
            }
        }
    }

    private void remap(HttpServletRequest request, Draft draft) throws InputException {
        if (draft.edited) throw new InputException("Bản nháp đã chỉnh sửa. Hãy mở lại file nếu muốn ghép cột khác.");
        RawSheet sheet = selectSheet(draft, param(request, "sheet"));
        RawRow header = sheet.header(number(param(request, "header")));
        Map<Field, Integer> fields = new EnumMap<>(Field.class);
        Set<Integer> used = new HashSet<>();
        for (Field field : Field.values()) {
            String value = param(request, "column_" + field.name());
            if (value.isBlank()) continue;
            int column = number(value) - 1;
            if (column < 0 || column >= header.cells().size() || !used.add(column)) {
                throw new InputException("Chọn một cột hợp lệ và dùng mỗi cột tối đa một lần.");
            }
            fields.put(field, column);
        }
        draft.map(bank.rows(sheet, header.number(), fields, draft.defaultSubject), sheet, header.number(), fields);
        draft.revision++;
    }

    private static boolean edit(HttpServletRequest request, Draft draft) throws InputException {
        requireRows(draft);
        int id = number(param(request, "id"));
        DraftRow current = id == 0 ? null : findRow(draft, id);
        if (id == 0 && draft.rows.size() >= QuestionImportExcel.MAX_ROWS) {
            throw new InputException("Mỗi bản nháp tối đa 2.000 câu.");
        }
        List<String> options = new ArrayList<>(6);
        for (String letter : OPTION_LETTERS) options.add(param(request, "option_" + letter));
        DraftRow change = new DraftRow(current == null ? draft.nextId : current.id(),
                current == null ? 0 : current.sourceLine(), current == null ? "" : current.reference(),
                param(request, "subject"), param(request, "topic"),
                QuestionImportBO.cleanDifficulty(param(request, "difficulty")),
                QuestionImportBO.cleanType(param(request, "questionType")), param(request, "content"), options,
                param(request, "answer"), "yes".equals(param(request, "allowSimilar")), false);
        int size = size(change);
        for (DraftRow row : draft.rows) {
            if (row != current) size += size(row);
        }
        if (size > 3_000_000) throw new InputException("Bản nháp quá dài. Hãy chia thành nhiều đợt.");
        if (current == null) {
            draft.rows.add(change);
            draft.nextId++;
        } else {
            draft.rows.set(draft.rows.indexOf(current), change);
        }
        draft.edited = true;
        draft.revision++;
        return current == null;
    }

    private static int size(DraftRow row) {
        int size = row.content().length() + row.reference().length() + row.subject().length() + row.topic().length()
                + row.answer().length() + row.difficulty().length() + row.questionType().length();
        for (String option : row.options()) size += option.length();
        return size;
    }

    private static void remove(HttpServletRequest request, Draft draft) throws InputException {
        requireRows(draft);
        draft.rows.remove(findRow(draft, number(param(request, "id"))));
        draft.edited = true;
        draft.revision++;
    }

    private int applyCatalog(HttpServletRequest request, Draft draft) throws InputException, SQLException {
        requireRows(draft);
        String mode = param(request, "catalogMode");
        if (!"blank".equals(mode) && !"all".equals(mode)) {
            throw new InputException("Chọn phạm vi áp dụng hợp lệ.");
        }
        List<DraftRow> updated = bank.applyCatalog(readRowDifficulties(request, draft), param(request, "bulkSubject"),
                param(request, "bulkTopic"), param(request, "bulkDifficulty"), "blank".equals(mode));
        int changed = updateRows(draft, updated);
        if (changed == 0) throw new InputException("Không có câu nào cần cập nhật với lựa chọn này.");
        return changed;
    }

    private List<DraftRow> readRowDifficulties(HttpServletRequest request, Draft draft) throws InputException {
        requireRows(draft);
        List<DraftRow> updated = new ArrayList<>(draft.rows.size());
        for (DraftRow row : draft.rows) {
            String value = request.getParameter("rowDifficulty_" + row.id());
            updated.add(value == null || "KEEP".equals(value) ? row : bank.changeDifficulty(row, value));
        }
        return updated;
    }

    private static int updateRows(Draft draft, List<DraftRow> updated) {
        int changed = 0;
        for (int index = 0; index < updated.size(); index++) {
            if (!updated.get(index).equals(draft.rows.get(index))) changed++;
        }
        if (changed > 0) {
            draft.rows = updated;
            draft.edited = true;
            draft.revision++;
        }
        return changed;
    }

    private int confirm(HttpServletRequest request, Draft draft, AuthenticatedUser user)
            throws InputException, SQLException {
        requireRows(draft);
        Set<Integer> ids = new HashSet<>();
        String[] values = request.getParameterValues("rows");
        if (values != null) {
            for (String value : values) ids.add(number(value));
        }
        List<DraftRow> updated = readRowDifficulties(request, draft);
        List<DraftRow> selected = updated.stream().filter(row -> ids.contains(row.id())).toList();
        if (selected.size() != ids.size()) throw new InputException("Danh sách câu được chọn đã thay đổi.");
        updateRows(draft, updated);
        bank.confirm(selected, user.getId());
        draft.rows.removeIf(row -> ids.contains(row.id()));
        draft.edited = true;
        draft.revision++;
        return selected.size();
    }

    private void show(HttpServletRequest request, HttpServletResponse response, Draft draft)
            throws IOException, ServletException, SQLException, InputException {
        List<Subject> subjects = bank.subjects();
        request.setAttribute("subjects", subjects);
        request.setAttribute("answerTypeLabels", ANSWER_TYPE_LABELS);
        if (draft != null) {
            request.setAttribute("draftKey", draft.key);
            request.setAttribute("revision", draft.revision);
            request.setAttribute("filename", draft.filename);
            request.setAttribute("sourceSheet", draft.sourceSheet);
            request.setAttribute("sourceHeader", draft.sourceHeader);
            request.setAttribute("recognizedFields", draft.recognized);
            request.setAttribute("missingFields", draft.missing);
            boolean mapping = draft.rows == null || (!draft.edited && "1".equals(param(request, "mapping")));
            request.setAttribute("canRemap", !draft.edited);
            if (mapping) {
                showMapping(request, draft);
            } else {
                String row = param(request, "row");
                if (row.isEmpty() && "edit".equals(param(request, "action")) && request.getAttribute("error") != null) {
                    row = param(request, "id");
                }
                if (!row.isEmpty()) {
                    DraftRow edit = "new".equals(row) || "0".equals(row)
                            ? new DraftRow(0, 0, "", draft.defaultSubject, "", "", "", "",
                                    QuestionImportBO.blankOptions(), "", false, false)
                            : findRow(draft, number(row));
                    request.setAttribute("editRow", edit);
                    request.setAttribute("optionLetters", OPTION_LETTERS);
                    List<SubjectTopic> topics = loadTopics(request, subjects);
                    CatalogSelection selected = bank.selectionFor(edit, subjects, topics);
                    request.setAttribute("selectedSubject", selected.subject());
                    request.setAttribute("selectedTopic", selected.topic());
                } else {
                    if (!draft.rows.isEmpty()) loadTopics(request, subjects);
                    List<Review> review = bank.review(draft.rows);
                    request.setAttribute("review", review);
                    request.setAttribute("validCount", review.stream().filter(Review::isValid).count());
                }
            }
        }
        BankView.show(request, response, VIEW);
    }

    private List<SubjectTopic> loadTopics(HttpServletRequest request, List<Subject> subjects) throws SQLException {
        List<SubjectTopic> topics = bank.topics();
        Map<BigInteger, String> activeCodes = new HashMap<>();
        Map<BigInteger, String> activeNames = new HashMap<>();
        for (Subject subject : subjects) {
            if (subject.isActive()) {
                activeCodes.put(subject.getId(), subject.getCode());
                activeNames.put(subject.getId(), subject.getName());
            }
        }
        request.setAttribute("topics", topics);
        request.setAttribute("subjectCodes", activeCodes);
        request.setAttribute("subjectNames", activeNames);
        return topics;
    }

    private void showMapping(HttpServletRequest request, Draft draft) throws InputException {
        request.setAttribute("mapping", true);
        RawSheet selected = selectSheet(draft, param(request, "sheet"));
        String header = param(request, "header");
        RawRow row = header.isEmpty() ? selected.rows().get(0) : selected.header(number(header));
        Map<Field, Integer> suggestions = excel.suggest(row);
        Map<String, Integer> columns = new HashMap<>();
        suggestions.forEach((field, index) -> columns.put(field.name(), index + 1));
        if ("map".equals(param(request, "action"))) {
            for (Field field : Field.values()) {
                String value = param(request, "column_" + field.name());
                if (value.matches("[0-9]{1,2}")) columns.put(field.name(), Integer.parseInt(value));
                else columns.remove(field.name());
            }
        }
        request.setAttribute("sheets", draft.worksheets);
        request.setAttribute("selectedSheet", selected);
        request.setAttribute("headerRow", row);
        request.setAttribute("fields", Field.values());
        request.setAttribute("suggestions", columns);
    }

    private static RawSheet selectSheet(Draft draft, String value) throws InputException {
        if (value.isEmpty()) return draft.worksheets.get(0);
        int index = number(value);
        return draft.worksheets.stream().filter(sheet -> sheet.index() == index).findFirst()
                .orElseThrow(() -> new InputException("Trang tính đã chọn không có dữ liệu."));
    }

    private static DraftRow findRow(Draft draft, int id) throws InputException {
        return draft.rows.stream().filter(row -> row.id() == id).findFirst()
                .orElseThrow(() -> new InputException("Dòng không còn trong bản nháp."));
    }

    private static void requireRows(Draft draft) throws InputException {
        if (draft.rows == null) throw new InputException("Ghép cột trước khi xử lý các câu hỏi.");
    }

    private static Draft draft(HttpSession session, AuthenticatedUser user) {
        Object value = session.getAttribute(SESSION_DRAFT);
        if (value instanceof Draft draft && draft.owner.equals(user.getId())) return draft;
        return null;
    }

    private static void verifyDraft(HttpServletRequest request, Draft draft) throws InputException {
        if (draft == null || !draft.key.equals(param(request, "draftKey"))
                || !String.valueOf(draft.revision).equals(param(request, "revision"))) {
            throw new InputException("Bản nháp đã thay đổi hoặc hết phiên. Hãy tải lại trang.");
        }
    }

    private static int number(String value) throws InputException {
        if (!value.matches("[0-9]{1,7}")) throw new InputException("Số dòng hoặc cột không hợp lệ.");
        return Integer.parseInt(value);
    }

    private static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.strip();
    }

    private void databaseError(HttpServletRequest request, HttpServletResponse response, SQLException error)
            throws IOException {
        getServletContext().log("Could not access the Excel question import.", error);
        boolean confirming = "POST".equals(request.getMethod()) && "confirm".equals(param(request, "action"));
        request.setAttribute("errorTitle", confirming ? "Chưa nhập được câu hỏi vào ngân hàng" : "Chưa xử lý được bản nháp Excel");
        request.setAttribute("errorDetail", "Hãy mở lại bản nháp để kiểm tra các câu đang chờ và thử lại.");
        request.setAttribute("errorBackPath", PATH);
        request.setAttribute("errorBackLabel", "Nhập câu hỏi từ Excel");
        response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
    }
}
