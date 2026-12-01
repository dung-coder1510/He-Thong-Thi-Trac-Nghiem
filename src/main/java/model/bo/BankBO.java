package model.bo;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import model.bean.AnswerOption;
import model.bean.BankQuestion;
import model.bean.BankTest;
import model.bean.NewBankQuestion;
import model.bean.QuestionVersion;
import model.bean.Subject;
import model.bean.SubjectTopic;
import model.bean.TestSelectionRule;
import model.bean.TestTemplate;
import model.dao.CatalogDAO;
import model.dao.QuestionBankDAO;
import model.dao.TestBankDAO;
import model.dao.TestBankDAO.QuestionChange;

public final class BankBO {

    public static final int QUESTION_PAGE_SIZE = 25;
    private static final int MAX_SMALLINT = 65_535;
    private static final Pattern OPTION_WHITESPACE = Pattern.compile("(?U)\\s+");
    private static final BigInteger MAX_ID = new BigInteger("18446744073709551615");
    private final CatalogDAO catalog = new CatalogDAO();
    private final QuestionBankDAO questions = new QuestionBankDAO();
    private final TestBankDAO tests = new TestBankDAO();

    public static final class InputException extends Exception {
        private static final long serialVersionUID = 1L;

        public InputException(String message) {
            super(message);
        }
    }

    public List<Subject> subjects() throws SQLException {
        return catalog.findSubjects();
    }

    public List<SubjectTopic> topics() throws SQLException {
        return catalog.findTopics();
    }

    public void addSubject(String name) throws SQLException, InputException {
        String subjectName = name(name, "Tên môn học", 150);
        for (int attempt = 0; attempt < 3; attempt++) {
            String code = "MH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
            if (catalog.insertSubject(code, subjectName)) return;
        }
        throw new InputException("Tên môn đã tồn tại hoặc mã tự sinh bị trùng. Kiểm tra lại tên môn.");
    }

    public void addTopic(String subject, String value) throws SQLException, InputException {
        BigInteger subjectId = activeSubject(subject);
        String topicName = name(value, "Tên chủ đề", 150);
        if (!catalog.insertTopic(subjectId, topicName)) {
            throw new InputException("Chủ đề này đã tồn tại trong môn học.");
        }
    }

    public List<BankQuestion> questions(String subject, String topic, String search, int page)
            throws SQLException, InputException {
        return questions.findQuestions(id(subject), id(topic), clean(search),
                QUESTION_PAGE_SIZE + 1, (page - 1) * QUESTION_PAGE_SIZE);
    }

    public BankQuestion question(BigInteger questionId) throws SQLException {
        return questions.findQuestion(questionId);
    }

    public BigInteger saveQuestion(BigInteger questionId, String expectedVersion, String subject, String topic,
            String difficulty, String content, String questionType, String[] options, String[] correct, BigInteger author)
            throws SQLException, InputException {
        BigInteger subjectId = activeSubject(subject);
        NewBankQuestion question = validateQuestion(subjectId, topic(subjectId, topic), difficulty,
                content, questionType, options, correct);
        if (questionId == null) return questions.create(subjectId, author, question.version(), question.options());

        long versionNumber = versionNumber(expectedVersion);
        if (!questions.revise(questionId, subjectId, versionNumber, author, question.version(), question.options())) {
            throw new InputException("Câu hỏi đã thay đổi. Hãy mở lại câu hỏi trước khi lưu phiên bản mới.");
        }
        return questionId;
    }

    static NewBankQuestion validateQuestion(BigInteger subjectId, BigInteger topicId, String difficulty, String content,
            String questionType, String[] options, String[] correct) throws InputException {
        QuestionVersion version = new QuestionVersion();
        version.setTopicId(topicId);
        version.setDifficulty(difficulty(difficulty));
        version.setContent(text(content, "Nội dung câu hỏi", true));
        boolean multiple = "MULTIPLE_CHOICE".equals(questionType);
        if (!multiple && !"SINGLE_CHOICE".equals(questionType)) {
            throw new InputException("Chọn dạng câu hỏi hợp lệ.");
        }
        version.setQuestionType(questionType);

        Set<Integer> correctIndices = new HashSet<>();
        if (correct != null) {
            for (String index : correct) {
                correctIndices.add(positiveInt(index, "Chọn các phương án đúng hợp lệ."));
            }
        }
        List<AnswerOption> answers = new ArrayList<>();
        int correctCount = 0;
        if (options != null && options.length <= MAX_SMALLINT) {
            String duplicate = duplicateOptionMessage(Arrays.asList(options));
            if (duplicate != null) throw new InputException(duplicate);
            for (int index = 0; index < options.length; index++) {
                String value = text(options[index], "Nội dung phương án", false);
                if (value.isEmpty() || OPTION_WHITESPACE.matcher(value).matches()) continue;

                AnswerOption option = new AnswerOption();
                option.setContent(value);
                option.setDisplayOrder(answers.size() + 1);
                option.setCorrect(correctIndices.contains(index + 1));
                answers.add(option);
                if (option.isCorrect()) correctCount++;
            }
        }

        if (answers.size() < 2) throw new InputException("Nhập ít nhất hai phương án trả lời.");
        if (correctCount != correctIndices.size()) {
            throw new InputException("Mỗi phương án được chọn là đáp án đúng phải có nội dung.");
        }
        if (multiple ? correctCount < 2 : correctCount != 1) {
            throw new InputException(multiple ? "Chọn ít nhất hai đáp án đúng." : "Chọn đúng một đáp án đúng.");
        }

        return new NewBankQuestion(subjectId, version, answers);
    }

    private static String duplicateOptionMessage(List<String> options) {
        Map<String, Integer> firstPositions = new HashMap<>();
        for (int index = 0; index < options.size(); index++) {
            String normalized = OPTION_WHITESPACE.matcher(clean(options.get(index))).replaceAll(" ").strip();
            if (normalized.isEmpty()) continue;
            String key = Normalizer.normalize(normalized.toLowerCase(Locale.ROOT), Normalizer.Form.NFC);
            Integer first = firstPositions.putIfAbsent(key, index + 1);
            if (first != null) {
                return "Phương án " + first + " và phương án " + (index + 1) + " có nội dung trùng nhau.";
            }
        }
        return null;
    }

    public static String duplicateOptionMessage(BankQuestion question) {
        return duplicateOptionMessage(question.getOptions().stream().map(AnswerOption::getContent).toList());
    }

    public List<BankTest> templates() throws SQLException {
        return tests.findTemplates();
    }

    public BigInteger createRandomTest(String subject, String title, String description, String topic,
            String difficulty, String count, BigInteger author) throws SQLException, InputException {
        BigInteger subjectId = activeSubject(subject);
        TestSelectionRule rule = selectionRule(subjectId, topic, difficulty, count);
        int available = questions.countEligible(subjectId, rule.getTopicId(), rule.getDifficulty());
        if (available < rule.getQuestionCount()) throw new InputException(insufficient(available, rule.getQuestionCount()));
        return tests.createRandom(testDetails(subjectId, title, description), rule, author);
    }

    public BigInteger reviseRandomTest(BankTest previous, BigInteger expectedVersion, String title,
            String description, String topic, String difficulty, String count, BigInteger author)
            throws SQLException, InputException {
        if (!previous.getId().equals(expectedVersion)) throw staleTest();
        randomRule(previous);
        BigInteger subjectId = activeSubject(previous.getTemplate().getSubjectId().toString());
        TestSelectionRule rule = selectionRule(subjectId, topic, difficulty, count);
        return revised(tests.reviseRandom(previous, testDetails(subjectId, title, description), rule, author, null), rule);
    }

    public BigInteger changeTestQuestion(BankTest test, BigInteger expected, String action, BigInteger sourceId,
            BigInteger author) throws SQLException, InputException {
        if (!test.getId().equals(expected)) throw staleTest();
        TestSelectionRule rule = randomRule(test);
        if (sourceId == null) throw new InputException("Chọn một câu hỏi.");
        QuestionChange change;
        switch (action) {
            case "pin":
                BankQuestion shared = questions.findQuestion(sourceId);
                if (shared == null || !shared.getSubjectId().equals(test.getTemplate().getSubjectId())
                        || !"READY".equals(shared.getVersion().getStatus())) {
                    throw new InputException("Chọn câu hỏi đã sẵn sàng trong cùng môn học.");
                }
                String duplicate = duplicateOptionMessage(shared);
                if (duplicate != null) {
                    throw new InputException(duplicate + " Hãy sửa trong Ngân hàng câu hỏi trước khi ghim.");
                }
                BankQuestion current = testQuestion(test, sourceId);
                if (current != null && current.isPinned()) throw new InputException("Câu hỏi đã được ghim trong đề.");
                change = new QuestionChange(sourceId, shared.getVersion().getId(), null, false, false);
                break;
            case "remove":
                requireTestQuestion(test, sourceId);
                change = new QuestionChange(sourceId, null, null, false, true);
                break;
            case "restore":
                if (!tests.isExcluded(test.getId(), sourceId)) throw new InputException("Câu hỏi chưa bị loại khỏi đề.");
                change = new QuestionChange(sourceId, null, null, true, false);
                break;
            default:
                throw new InputException("Thao tác câu hỏi không hợp lệ.");
        }
        return revised(tests.reviseRandom(test, null, rule, author, change), rule);
    }

    public BigInteger saveTestQuestion(BankTest test, BigInteger expected, BigInteger sourceId,
            String topic, String difficulty, String content, String type, String[] options, String[] correct,
            BigInteger author) throws SQLException, InputException {
        if (!test.getId().equals(expected)) throw staleTest();
        TestSelectionRule rule = randomRule(test);
        if (sourceId != null) requireTestQuestion(test, sourceId);
        BigInteger subjectId = activeSubject(test.getTemplate().getSubjectId().toString());
        NewBankQuestion question = validateQuestion(subjectId, topic(subjectId, topic), difficulty, content, type, options, correct);
        QuestionChange change = new QuestionChange(sourceId, null, question, false, false);
        return revised(tests.reviseRandom(test, null, rule, author, change), rule);
    }

    private BankQuestion requireTestQuestion(BankTest test, BigInteger sourceId) throws SQLException, InputException {
        BankQuestion question = testQuestion(test, sourceId);
        if (question == null) throw new InputException("Câu hỏi không có trong nguồn câu của phiên bản này.");
        return question;
    }

    private static BigInteger revised(TestBankDAO.Revision revision, TestSelectionRule rule) throws InputException {
        if (revision.versionId() != null) return revision.versionId();
        QuestionBankDAO.PoolSize pool = revision.invalidPool();
        if (pool == null) throw staleTest();
        if (pool.total() == 0) throw new InputException("Đề cần giữ ít nhất một câu hỏi đủ điều kiện.");
        if (pool.pinned() > rule.getQuestionCount()) {
            throw new InputException("Số câu cần rút phải đủ cho " + pool.pinned() + " câu đã ghim.");
        }
        throw new InputException(insufficient(pool.total(), rule.getQuestionCount()));
    }

    private static InputException staleTest() {
        return new InputException("Đề đã có phiên bản mới. Hãy mở lại trang chỉnh sửa để xem thay đổi.");
    }

    private static TestTemplate testDetails(BigInteger subjectId, String title, String description) throws InputException {
        TestTemplate template = new TestTemplate();
        template.setSubjectId(subjectId);
        template.setTitle(name(title, "Tên đề", 200));
        String details = text(description, "Mô tả", false);
        template.setDescription(details.isEmpty() ? null : details);
        return template;
    }

    private TestSelectionRule selectionRule(BigInteger subjectId, String topic, String difficulty, String count)
            throws SQLException, InputException {
        TestSelectionRule rule = new TestSelectionRule();
        rule.setTopicId(topic(subjectId, topic));
        rule.setDifficulty(difficulty(difficulty));
        rule.setQuestionCount(positiveInt(count, "Nhập số câu cần rút từ 1 đến 65.535."));

        return rule;
    }

    public BankTest test(BigInteger versionId) throws SQLException {
        return tests.findVersion(versionId);
    }

    public BankTest latestTest(BigInteger templateId) throws SQLException {
        return tests.findLatest(templateId);
    }

    public int eligibleCount(BankTest test) throws SQLException, InputException {
        TestSelectionRule rule = randomRule(test);
        return questions.testPoolSize(test.getId(), test.getTemplate().getSubjectId(),
                rule.getTopicId(), rule.getDifficulty()).total();
    }

    public List<BankQuestion> eligibleQuestions(BankTest test, int page) throws SQLException, InputException {
        TestSelectionRule rule = randomRule(test);
        return questions.testQuestions(test.getId(), test.getTemplate().getSubjectId(), rule.getTopicId(), rule.getDifficulty(),
                QUESTION_PAGE_SIZE + 1, (page - 1) * QUESTION_PAGE_SIZE, false);
    }

    public BankQuestion testQuestion(BankTest test, BigInteger sourceId) throws SQLException, InputException {
        TestSelectionRule rule = randomRule(test);
        return questions.testQuestion(test.getId(), test.getTemplate().getSubjectId(), rule.getTopicId(),
                rule.getDifficulty(), sourceId);
    }

    public List<BankQuestion> excludedQuestions(BankTest test, int page) throws SQLException {
        return questions.excludedQuestions(test.getId(), QUESTION_PAGE_SIZE + 1, (page - 1) * QUESTION_PAGE_SIZE);
    }

    public Set<BigInteger> pinnedQuestionIds(BankTest test) throws SQLException {
        return tests.pinnedQuestionIds(test.getId());
    }

    public List<BankQuestion> draw(BankTest test) throws SQLException, InputException {
        TestSelectionRule rule = randomRule(test);
        List<BankQuestion> drawn = questions.testQuestions(test.getId(), test.getTemplate().getSubjectId(),
                rule.getTopicId(), rule.getDifficulty(), rule.getQuestionCount(), 0, true);
        if (drawn.size() < rule.getQuestionCount()) {
            throw new InputException(insufficient(drawn.size(), rule.getQuestionCount()));
        }
        return drawn;
    }

    public static TestSelectionRule randomRule(BankTest test) throws InputException {
        TestSelectionRule rule = test.getRule();
        if (rule == null || !"READY".equals(test.getVersion().getStatus())
                || !"RANDOM".equals(test.getVersion().getSelectionMode())) {
            throw new InputException("Chọn một phiên bản đề ngẫu nhiên đã sẵn sàng.");
        }
        return rule;
    }

    public static BigInteger id(String input) throws InputException {
        String value = clean(input);
        if (value.isEmpty()) return null;
        if (value.matches("[0-9]{1,20}")) {
            BigInteger number = new BigInteger(value);
            if (number.signum() > 0 && number.compareTo(MAX_ID) <= 0) return number;
        }
        throw new InputException("Mã định danh không hợp lệ.");
    }

    private BigInteger activeSubject(String value) throws SQLException, InputException {
        BigInteger id = id(value);
        if (id == null || !catalog.activeSubject(id)) throw new InputException("Chọn một môn học đang hoạt động.");
        return id;
    }

    private BigInteger topic(BigInteger subjectId, String value) throws SQLException, InputException {
        BigInteger id = id(value);
        if (id != null && !catalog.activeTopic(subjectId, id)) {
            throw new InputException("Chủ đề phải đang hoạt động và thuộc môn học đã chọn.");
        }
        return id;
    }

    static String difficulty(String input) throws InputException {
        String value = clean(input);
        if (value.isEmpty()) return null;
        if ("EASY".equals(value) || "MEDIUM".equals(value) || "HARD".equals(value)) return value;
        throw new InputException("Chọn độ khó hợp lệ.");
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static String name(String value, String field, int limit) throws InputException {
        String result = clean(value);
        if (result.isEmpty() || result.codePointCount(0, result.length()) > limit
                || result.codePoints().anyMatch(Character::isISOControl)) {
            throw new InputException(field + " cần có từ 1 đến " + limit + " ký tự hợp lệ.");
        }
        return result;
    }

    private static String text(String value, String field, boolean required) throws InputException {
        String result = clean(value);
        if (required && result.isEmpty()) throw new InputException("Nhập " + field.toLowerCase(Locale.ROOT) + ".");
        if (result.getBytes(StandardCharsets.UTF_8).length > 65_535) throw new InputException(field + " quá dài.");
        return result;
    }

    private static int positiveInt(String input, String message) throws InputException {
        String value = clean(input);
        if (value.matches("[0-9]{1,5}")) {
            int parsed = Integer.parseInt(value);
            if (parsed > 0 && parsed <= MAX_SMALLINT) return parsed;
        }
        throw new InputException(message);
    }

    private static long versionNumber(String value) throws InputException {
        if (value != null && value.matches("[0-9]{1,10}")) {
            long number = Long.parseLong(value);
            if (number > 0 && number < 4_294_967_295L) return number;
        }
        throw new InputException("Phiên bản câu hỏi không hợp lệ hoặc đã hết số phiên bản.");
    }

    private static String insufficient(int available, int required) {
        return "Có " + available + " câu đủ điều kiện, cần " + required + " câu. Hãy đổi bộ lọc hoặc bổ sung câu hỏi.";
    }
}
