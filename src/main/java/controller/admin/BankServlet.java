package controller.admin;

import java.io.IOException;
import java.math.BigInteger;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import controller.auth.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.AnswerOption;
import model.bean.AuthenticatedUser;
import model.bean.BankQuestion;
import model.bean.BankTest;
import model.bean.SubjectTopic;
import model.bean.TestSelectionRule;
import model.bo.BankBO;
import model.bo.BankBO.InputException;

@WebServlet({"/admin/subjects", "/admin/questions", "/admin/questions/edit", "/admin/tests",
        "/admin/tests/preview", "/admin/tests/pool", "/admin/tests/edit",
        "/admin/tests/questions", "/admin/tests/questions/edit"})
public final class BankServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEWS = "/WEB-INF/views/admin/bank/";
    private final BankBO bank = new BankBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/admin/subjects":
                    showSubjects(request, response);
                    break;
                case "/admin/questions":
                    showQuestions(request, response);
                    break;
                case "/admin/questions/edit":
                    openQuestion(request, response);
                    break;
                case "/admin/tests":
                    showTests(request, response);
                    break;
                case "/admin/tests/preview":
                    showPreview(request, response);
                    break;
                case "/admin/tests/pool":
                    showPool(request, response);
                    break;
                case "/admin/tests/edit":
                    BankTest test = editableTest(request, response);
                    if (test != null) showEdit(request, response, test, false);
                    break;
                case "/admin/tests/questions":
                    BankTest pickerTest = editableTest(request, response);
                    if (pickerTest != null) showTestQuestionPicker(request, response, pickerTest);
                    break;
                case "/admin/tests/questions/edit":
                    BankTest questionTest = editableTest(request, response);
                    if (questionTest != null) openTestQuestion(request, response, questionTest);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (InputException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException error) {
            databaseError(request, response, error);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        AuthenticatedUser author = AuthSession.getUser(request);
        if (author == null || !AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String path = request.getServletPath();
        try {
            switch (path) {
                case "/admin/subjects":
                    redirect(request, response, "/admin/subjects", saveSubject(request));
                    break;
                case "/admin/questions/edit":
                    BigInteger questionId = BankBO.id(request.getParameter("id"));
                    bank.saveQuestion(questionId, request.getParameter("versionNo"), request.getParameter("subjectId"),
                            request.getParameter("topicId"), request.getParameter("difficulty"), request.getParameter("content"),
                            request.getParameter("questionType"), request.getParameterValues("option"),
                            request.getParameterValues("correct"), author.getId());
                    redirect(request, response, "/admin/questions", questionId == null
                            ? "Đã thêm câu hỏi vào ngân hàng." : "Đã cập nhật câu hỏi trong ngân hàng.");
                    break;
                case "/admin/tests":
                    BigInteger savedVersion = bank.createRandomTest(request.getParameter("subjectId"),
                            request.getParameter("title"), request.getParameter("description"), request.getParameter("topicId"),
                            request.getParameter("difficulty"), request.getParameter("questionCount"), author.getId());
                    redirect(request, response, "/admin/tests/preview?id=" + savedVersion,
                            "Đã tạo đề và cấu hình rút câu.");
                    break;
                case "/admin/tests/edit":
                    reviseTest(request, response, author);
                    break;
                case "/admin/tests/questions":
                    changeTestQuestion(request, response, author);
                    break;
                case "/admin/tests/questions/edit":
                    saveTestQuestion(request, response, author);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (InputException error) {
            showInputError(request, response, path, error.getMessage());
        } catch (SQLException error) {
            databaseError(request, response, error);
        }
    }

    private String saveSubject(HttpServletRequest request) throws SQLException, InputException {
        String action = request.getParameter("action");
        if ("addSubject".equals(action)) {
            bank.addSubject(request.getParameter("name"));
            return "Đã thêm môn học mới.";
        } else if ("addTopic".equals(action)) {
            bank.addTopic(request.getParameter("subjectId"), request.getParameter("topicName"));
            return "Đã thêm chủ đề vào môn học.";
        } else {
            throw new InputException("Thao tác danh mục không hợp lệ.");
        }
    }

    private void showSubjects(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        loadCatalog(request);
        show(request, response, "subjects.jsp");
    }

    private void showQuestions(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, InputException, ServletException, IOException {
        int page = page(request.getParameter("page"));
        List<BankQuestion> items = bank.questions(request.getParameter("subjectId"),
                request.getParameter("topicId"), request.getParameter("q"), page);
        int max = BankBO.QUESTION_PAGE_SIZE;
        request.setAttribute("questionItems", items.subList(0, Math.min(items.size(), max)));
        request.setAttribute("hasNext", items.size() > max);
        request.setAttribute("pageNo", page);
        loadCatalog(request);
        show(request, response, "questions.jsp");
    }

    private void openQuestion(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, InputException, ServletException, IOException {
        BigInteger id = BankBO.id(request.getParameter("id"));
        if (id == null) {
            setOptionFields(request, new ArrayList<>(Arrays.asList("", "", "", "")), new HashSet<>());
        } else {
            BankQuestion question = bank.question(id);
            if (question == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("formId", id.toString());
            request.setAttribute("formVersion", question.getVersion().getVersionNo());
            request.setAttribute("formSubjectId", question.getSubjectId().toString());
            loadQuestionFields(request, question);
        }
        showQuestionForm(request, response);
    }

    private static void loadQuestionFields(HttpServletRequest request, BankQuestion question) {
        BigInteger topicId = question.getVersion().getTopicId();
        request.setAttribute("formTopicId", topicId == null ? "" : topicId.toString());
        request.setAttribute("formDifficulty", question.getVersion().getDifficulty());
        request.setAttribute("formContent", question.getVersion().getContent());
        request.setAttribute("formQuestionType", question.getVersion().getQuestionType());
        List<String> options = new ArrayList<>();
        Set<Integer> correct = new HashSet<>();
        for (AnswerOption option : question.getOptions()) {
            options.add(option.getContent());
            if (option.isCorrect()) correct.add(options.size());
        }
        setOptionFields(request, options, correct);
    }

    private static void submittedQuestionFields(HttpServletRequest request) {
        request.setAttribute("formTopicId", request.getParameter("topicId"));
        request.setAttribute("formDifficulty", request.getParameter("difficulty"));
        request.setAttribute("formContent", request.getParameter("content"));
        request.setAttribute("formQuestionType", request.getParameter("questionType"));
        Set<Integer> correct = new HashSet<>();
        String[] submitted = request.getParameterValues("correct");
        if (submitted != null) {
            for (String value : submitted) {
                if (value.matches("[0-9]{1,5}")) correct.add(Integer.parseInt(value));
            }
        }
        String[] options = request.getParameterValues("option");
        setOptionFields(request, options == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(options)), correct);
    }

    private void showQuestionForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        loadCatalog(request);
        show(request, response, "question-form.jsp");
    }

    private void showTests(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        loadCatalog(request);
        request.setAttribute("testItems", bank.templates());
        show(request, response, "tests.jsp");
    }

    private void showPreview(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, InputException, ServletException, IOException {
        BigInteger id = BankBO.id(request.getParameter("id"));
        BankTest test = id == null ? null : bank.test(id);
        if (test == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        request.setAttribute("test", test);
        try {
            showQuestionItems(request, bank.draw(test));
            request.setAttribute("questionOffset", 0);
        } catch (InputException error) {
            request.setAttribute("error", error.getMessage());
        }
        show(request, response, "test-preview.jsp");
    }

    private void showPool(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, InputException, ServletException, IOException {
        BigInteger id = BankBO.id(request.getParameter("id"));
        BankTest test = id == null ? null : bank.test(id);
        if (test == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        showPool(request, response, test);
    }

    private void showPool(HttpServletRequest request, HttpServletResponse response, BankTest test)
            throws SQLException, InputException, ServletException, IOException {
        int page = page(request.getParameter("page"));
        int size = BankBO.QUESTION_PAGE_SIZE;
        List<BankQuestion> items = bank.eligibleQuestions(test, page);
        request.setAttribute("test", test);
        request.setAttribute("eligibleCount", bank.eligibleCount(test));
        showQuestionItems(request, items.subList(0, Math.min(items.size(), size)));
        request.setAttribute("questionOffset", (page - 1) * size);
        request.setAttribute("pageNo", page);
        request.setAttribute("hasNext", items.size() > size);
        BankTest latest = bank.latestTest(test.getTemplate().getId());
        request.setAttribute("editablePool", latest != null && test.getId().equals(latest.getId()));
        show(request, response, "test-pool.jsp");
    }

    private static void showQuestionItems(HttpServletRequest request, List<BankQuestion> items) {
        Map<BigInteger, String> duplicateOptionWarnings = new HashMap<>();
        for (BankQuestion item : items) {
            String warning = BankBO.duplicateOptionMessage(item);
            if (warning != null) duplicateOptionWarnings.put(item.getVersion().getId(), warning);
        }
        request.setAttribute("duplicateOptionWarnings", duplicateOptionWarnings);
        request.setAttribute("questionItems", items);
    }

    private void showTestQuestionPicker(HttpServletRequest request, HttpServletResponse response, BankTest test)
            throws SQLException, InputException, ServletException, IOException {
        int page = page(request.getParameter("page"));
        boolean excluded = "excluded".equals(request.getParameter("mode"));
        List<BankQuestion> items = excluded ? bank.excludedQuestions(test, page)
                : bank.questions(test.getTemplate().getSubjectId().toString(), null, request.getParameter("q"), page);
        int size = BankBO.QUESTION_PAGE_SIZE;
        request.setAttribute("test", test);
        request.setAttribute("excluded", excluded);
        if (!excluded) request.setAttribute("pinnedQuestionIds", bank.pinnedQuestionIds(test));
        request.setAttribute("questionItems", items.subList(0, Math.min(items.size(), size)));
        request.setAttribute("pageNo", page);
        request.setAttribute("hasNext", items.size() > size);
        show(request, response, "test-question-picker.jsp");
    }

    private void changeTestQuestion(HttpServletRequest request, HttpServletResponse response, AuthenticatedUser author)
            throws SQLException, InputException, ServletException, IOException {
        BankTest test = editableTest(request, response);
        if (test == null) return;
        String action = request.getParameter("action");
        try {
            BigInteger version = bank.changeTestQuestion(test, BankBO.id(request.getParameter("versionId")),
                    action == null ? "" : action, BankBO.id(request.getParameter("questionId")), author.getId());
            String message = switch (action) {
                case "pin" -> "Đã ghim câu hỏi từ ngân hàng vào đề.";
                case "remove" -> "Đã bỏ câu hỏi khỏi nguồn rút của đề.";
                case "restore" -> "Đã khôi phục câu hỏi vào nguồn rút theo quy tắc của đề.";
                default -> throw new IllegalStateException("Unexpected successful test question action");
            };
            redirect(request, response, "/admin/tests/pool?id=" + version, message);
        } catch (InputException error) {
            response.setStatus(422);
            request.setAttribute("error", error.getMessage());
            if ("remove".equals(action)) {
                showPool(request, response, test);
            } else {
                showTestQuestionPicker(request, response, test);
            }
        }
    }

    private void openTestQuestion(HttpServletRequest request, HttpServletResponse response, BankTest test)
            throws SQLException, InputException, ServletException, IOException {
        BigInteger source = BankBO.id(request.getParameter("questionId"));
        if (source == null) {
            setOptionFields(request, new ArrayList<>(Arrays.asList("", "", "", "")), new HashSet<>());
        } else {
            BankQuestion question = bank.testQuestion(test, source);
            if (question == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            loadQuestionFields(request, question);
        }
        showTestQuestionForm(request, response, test, source, test.getId().toString());
    }

    private void saveTestQuestion(HttpServletRequest request, HttpServletResponse response, AuthenticatedUser author)
            throws SQLException, InputException, ServletException, IOException {
        BankTest test = editableTest(request, response);
        if (test == null) return;
        BigInteger source = BankBO.id(request.getParameter("questionId"));
        String expected = request.getParameter("versionId");
        try {
            BigInteger version = bank.saveTestQuestion(test, BankBO.id(expected), source,
                    request.getParameter("topicId"), request.getParameter("difficulty"), request.getParameter("content"),
                    request.getParameter("questionType"), request.getParameterValues("option"),
                    request.getParameterValues("correct"), author.getId());
            redirect(request, response, "/admin/tests/pool?id=" + version, source == null
                    ? "Đã tạo và ghim câu hỏi mới vào đề." : "Đã lưu nội dung câu hỏi riêng cho đề này.");
        } catch (InputException error) {
            response.setStatus(422);
            request.setAttribute("error", error.getMessage());
            submittedQuestionFields(request);
            showTestQuestionForm(request, response, test, source, expected);
        }
    }

    private void showTestQuestionForm(HttpServletRequest request, HttpServletResponse response, BankTest test,
            BigInteger source, String expected) throws SQLException, ServletException, IOException {
        request.setAttribute("testQuestionForm", true);
        request.setAttribute("test", test);
        request.setAttribute("sourceId", source);
        request.setAttribute("formVersion", expected);
        request.setAttribute("formSubjectId", test.getTemplate().getSubjectId().toString());
        showQuestionForm(request, response);
    }

    private BankTest editableTest(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        BigInteger id;
        try {
            id = BankBO.id(request.getParameter("id"));
        } catch (InputException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
        BankTest test = id == null ? null : bank.latestTest(id);
        if (test == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        try {
            BankBO.randomRule(test);
            return test;
        } catch (InputException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
    }

    private void reviseTest(HttpServletRequest request, HttpServletResponse response, AuthenticatedUser author)
            throws SQLException, ServletException, IOException {
        BankTest test = editableTest(request, response);
        if (test == null) return;
        try {
            BigInteger version = bank.reviseRandomTest(test, BankBO.id(request.getParameter("versionId")),
                    request.getParameter("title"), request.getParameter("description"), request.getParameter("topicId"),
                    request.getParameter("difficulty"), request.getParameter("questionCount"), author.getId());
            redirect(request, response, "/admin/tests/pool?id=" + version, "Đã cập nhật thông tin và quy tắc rút câu của đề.");
        } catch (InputException error) {
            response.setStatus(422);
            request.setAttribute("error", error.getMessage());
            showEdit(request, response, test, true);
        }
    }

    private void showEdit(HttpServletRequest request, HttpServletResponse response, BankTest test, boolean submitted)
            throws SQLException, ServletException, IOException {
        TestSelectionRule rule = test.getRule();
        request.setAttribute("test", test);
        BigInteger subjectId = test.getTemplate().getSubjectId();
        String formTopic = submitted ? request.getParameter("topicId")
                : rule.getTopicId() == null ? "" : rule.getTopicId().toString();
        List<SubjectTopic> topics = bank.topics().stream()
                .filter(topic -> subjectId.equals(topic.getSubjectId()))
                .filter(topic -> topic.isActive() || topic.getId().toString().equals(formTopic))
                .toList();
        request.setAttribute("topics", topics);
        request.setAttribute("formVersion", submitted ? request.getParameter("versionId") : test.getId().toString());
        request.setAttribute("formTitle", submitted ? request.getParameter("title") : test.getTemplate().getTitle());
        request.setAttribute("formDescription",
                submitted ? request.getParameter("description") : test.getTemplate().getDescription());
        request.setAttribute("selectedTopicId", topics.stream().map(SubjectTopic::getId)
                .filter(topicId -> topicId.toString().equals(formTopic)).findFirst().orElse(null));
        request.setAttribute("formDifficulty", submitted ? request.getParameter("difficulty") : rule.getDifficulty());
        request.setAttribute("formCount", submitted ? request.getParameter("questionCount") : rule.getQuestionCount());
        show(request, response, "test-edit.jsp");
    }

    private void showInputError(HttpServletRequest request, HttpServletResponse response, String path, String message)
            throws ServletException, IOException {
        response.setStatus(422);
        request.setAttribute("error", message);
        try {
            if ("/admin/subjects".equals(path)) {
                showSubjects(request, response);
            } else if ("/admin/questions/edit".equals(path)) {
                request.setAttribute("formId", request.getParameter("id"));
                request.setAttribute("formVersion", request.getParameter("versionNo"));
                request.setAttribute("formSubjectId", request.getParameter("subjectId"));
                submittedQuestionFields(request);
                showQuestionForm(request, response);
            } else {
                showTests(request, response);
            }
        } catch (SQLException error) {
            databaseError(request, response, error);
        }
    }

    private static void setOptionFields(HttpServletRequest request, List<String> options, Set<Integer> correct) {
        while (options.size() < 2) options.add("");
        request.setAttribute("formOptions", options);
        request.setAttribute("formCorrect", correct);
    }

    private void loadCatalog(HttpServletRequest request) throws SQLException {
        request.setAttribute("subjects", bank.subjects());
        request.setAttribute("topics", bank.topics());
    }

    private static int page(String value) throws InputException {
        if (value == null || value.isEmpty()) return 1;
        if (value.matches("[0-9]{1,7}")) {
            int result = Integer.parseInt(value);
            if (result > 0) return result;
        }
        throw new InputException("Số trang không hợp lệ.");
    }

    private static void redirect(HttpServletRequest request, HttpServletResponse response, String path, String message)
            throws IOException {
        BankFeedback.save(request, path, message);
        response.sendRedirect(request.getContextPath() + path);
    }

    private static void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        BankView.show(request, response, VIEWS + view);
    }

    private void databaseError(HttpServletRequest request, HttpServletResponse response, SQLException error)
            throws IOException {
        getServletContext().log("Could not access the administrative question or test bank.", error);
        String path = request.getServletPath();
        boolean saving = "POST".equals(request.getMethod());
        if (path.startsWith("/admin/tests")) {
            request.setAttribute("errorTitle", saving ? "Chưa lưu được thay đổi của đề" : "Chưa tải được ngân hàng đề");
            request.setAttribute("errorBackPath", "/admin/tests");
            request.setAttribute("errorBackLabel", "Ngân hàng đề");
        } else if (path.startsWith("/admin/questions")) {
            request.setAttribute("errorTitle", saving ? "Chưa lưu được câu hỏi" : "Chưa tải được ngân hàng câu hỏi");
            request.setAttribute("errorBackPath", "/admin/questions");
            request.setAttribute("errorBackLabel", "Ngân hàng câu hỏi");
        } else {
            request.setAttribute("errorTitle", saving ? "Chưa lưu được danh mục" : "Chưa tải được danh mục môn học");
            request.setAttribute("errorBackPath", "/admin/subjects");
            request.setAttribute("errorBackLabel", "Môn học và chủ đề");
        }
        request.setAttribute("errorDetail", "Kết nối dữ liệu đang gặp sự cố. Hãy thử lại sau ít phút.");
        response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
    }
}
