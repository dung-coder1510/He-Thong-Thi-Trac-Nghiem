package model.bo;

import java.math.BigInteger;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import model.bean.AnswerOption;
import model.bean.BankQuestion;
import model.bean.NewBankQuestion;
import model.bean.QuestionVersion;
import model.bean.Subject;
import model.bean.SubjectTopic;
import model.bo.BankBO.InputException;
import model.bo.QuestionImportExcel.Field;
import model.bo.QuestionImportExcel.RawRow;
import model.bo.QuestionImportExcel.RawSheet;
import model.dao.CatalogDAO;
import model.dao.QuestionBankDAO;

public final class QuestionImportBO {

    private static final Field[] OPTION_FIELDS = {Field.A, Field.B, Field.C, Field.D, Field.E, Field.F};
    private final CatalogDAO catalog = new CatalogDAO();
    private final QuestionBankDAO questions = new QuestionBankDAO();

    public record DraftRow(int id, int sourceLine, String reference, String subject, String topic, String difficulty,
            String questionType, String content, List<String> options, String answer, boolean allowSimilar,
            boolean invalidCell) {
        public int getId() { return id; }
        public int getSourceLine() { return sourceLine; }
        public String getReference() { return reference; }
        public String getSubject() { return subject; }
        public String getTopic() { return topic; }
        public String getDifficulty() { return difficulty; }
        public String getQuestionType() { return questionType; }
        public String getContent() { return content; }
        public List<String> getOptions() { return options; }
        public String getAnswer() { return answer; }
        public boolean isAllowSimilar() { return allowSimilar; }
    }

    public record Review(DraftRow row, NewBankQuestion question, String issue, BigInteger existingId, boolean similar) {
        public DraftRow getRow() { return row; }
        public String getIssue() { return issue; }
        public BigInteger getExistingId() { return existingId; }
        public boolean isSimilar() { return similar; }
        public boolean isValid() { return issue == null; }
    }

    private record Key(BigInteger subjectId, String content) {
    }

    private record Choice(String content, boolean correct) {
    }

    private record Variant(String type, List<Choice> choices) {
    }

    private record Existing(BigInteger id, Variant variant) {
    }

    private record Catalog(Map<String, Subject> subjects, Map<BigInteger, Map<String, SubjectTopic>> topics) {
        private Subject subject(String value) {
            return subjects.get(normalized(value));
        }

        private SubjectTopic topic(Subject subject, String value) {
            if (subject == null) return null;
            return topics.getOrDefault(subject.getId(), Map.of()).get(normalized(value));
        }
    }

    public record CatalogSelection(Subject subject, SubjectTopic topic) {
    }

    public CatalogSelection selectionFor(DraftRow row, List<Subject> subjects, List<SubjectTopic> topics) {
        Catalog catalog = catalogFrom(subjects, topics);
        Subject subject = catalog.subject(row.subject());
        return new CatalogSelection(subject, catalog.topic(subject, row.topic()));
    }

    public List<Subject> subjects() throws SQLException {
        return catalog.findSubjects();
    }

    public List<SubjectTopic> topics() throws SQLException {
        return catalog.findTopics();
    }

    public DraftRow changeDifficulty(DraftRow row, String value) throws InputException {
        String validated = BankBO.difficulty(value);
        String difficulty = validated == null ? "" : validated;
        if (difficulty.equals(row.difficulty())) return row;
        return new DraftRow(row.id(), row.sourceLine(), row.reference(), row.subject(), row.topic(),
                difficulty, row.questionType(), row.content(), row.options(), row.answer(),
                row.allowSimilar(), row.invalidCell());
    }

    public List<DraftRow> applyCatalog(List<DraftRow> rows, String subjectCode, String topicValue,
            String difficultyValue, boolean blanksOnly) throws SQLException, InputException {
        BigInteger topicId = BankBO.id(topicValue);
        String difficulty = BankBO.difficulty(cleanDifficulty(difficultyValue));
        if (subjectCode.isBlank() && topicId == null && difficulty == null) {
            throw new InputException("Chọn ít nhất một mục để áp dụng: môn học, chủ đề hoặc độ khó.");
        }

        List<SubjectTopic> topics = topics();
        Catalog current = catalogFrom(subjects(), topics);
        Subject subject = current.subject(subjectCode);
        if (!subjectCode.isBlank() && subject == null) {
            throw new InputException("Chọn một môn học đang hoạt động.");
        }
        SubjectTopic topic = topicId == null ? null : topics.stream()
                .filter(item -> item.isActive() && item.getId().equals(topicId))
                .findFirst().orElseThrow(() -> new InputException("Chọn một chủ đề đang hoạt động."));
        if (subject != null && topic != null && !subject.getId().equals(topic.getSubjectId())) {
            throw new InputException("Chủ đề phải thuộc môn học đã chọn.");
        }

        List<DraftRow> updated = new ArrayList<>(rows.size());
        for (DraftRow row : rows) {
            String rowSubject = subject != null && (!blanksOnly || row.subject().isBlank())
                    ? subject.getCode() : row.subject();
            String rowTopic = row.topic();
            if (topic != null && (!blanksOnly || rowTopic.isBlank())) {
                Subject effectiveSubject = current.subject(rowSubject);
                if (effectiveSubject == null || !effectiveSubject.getId().equals(topic.getSubjectId())) {
                    String source = row.sourceLine() == 0 ? "Câu thêm trên web" : "Dòng Excel " + row.sourceLine();
                    throw new InputException(source + " không thuộc môn của chủ đề đã chọn. "
                            + "Hãy gán đúng môn cho các câu này rồi thử lại.");
                }
                rowTopic = topic.getName();
            }

            String rowDifficulty = difficulty != null && (!blanksOnly || row.difficulty().isBlank())
                    ? difficulty : row.difficulty();
            if (rowSubject.equals(row.subject()) && rowTopic.equals(row.topic()) && rowDifficulty.equals(row.difficulty())) {
                updated.add(row);
            } else {
                Subject before = current.subject(row.subject());
                Subject after = current.subject(rowSubject);
                boolean sameSubject = rowSubject.equals(row.subject())
                        || (before != null && after != null && before.getId().equals(after.getId()));
                updated.add(new DraftRow(row.id(), row.sourceLine(), row.reference(), rowSubject, rowTopic,
                        rowDifficulty, row.questionType(), row.content(), row.options(), row.answer(),
                        row.allowSimilar() && sameSubject, row.invalidCell()));
            }
        }
        return updated;
    }

    public List<DraftRow> rows(RawSheet sheet, int headerLine, Map<Field, Integer> fields, String defaultSubject)
            throws InputException {
        if (fields.isEmpty()) throw new InputException("Ghép ít nhất một cột để tạo bản nháp.");
        List<DraftRow> rows = new ArrayList<>();
        for (RawRow raw : sheet.rows()) {
            if (raw.number() <= headerLine) continue;
            List<String> options = new ArrayList<>(OPTION_FIELDS.length);
            for (Field field : OPTION_FIELDS) options.add(cell(raw, fields.get(field)));
            String subject = cell(raw, fields.get(Field.SUBJECT));
            String answer = cell(raw, fields.get(Field.ANSWER));
            String type = cell(raw, fields.get(Field.TYPE));
            if (type.isBlank()) {
                try {
                    type = answerIndices(answer).length == 1 ? "SINGLE_CHOICE" : "MULTIPLE_CHOICE";
                } catch (InputException error) {
                    // Leave an ambiguous type unfilled so the administrator can review it.
                }
            }
            boolean badCell = fields.entrySet().stream().anyMatch(entry ->
                    entry.getKey() != Field.REFERENCE && raw.invalidColumns().contains(entry.getValue()));
            rows.add(new DraftRow(raw.number(), raw.number(), cell(raw, fields.get(Field.REFERENCE)),
                    subject.isBlank() ? defaultSubject : subject,
                    cell(raw, fields.get(Field.TOPIC)), cleanDifficulty(cell(raw, fields.get(Field.DIFFICULTY))),
                    cleanType(type), cell(raw, fields.get(Field.QUESTION)), options, answer, false, badCell));
        }
        if (rows.isEmpty()) throw new InputException("Không có câu hỏi nào sau dòng tiêu đề đã chọn.");
        if (rows.size() > QuestionImportExcel.MAX_ROWS) throw new InputException("Mỗi đợt tối đa 2.000 câu.");
        return rows;
    }

    private static String cell(RawRow row, Integer column) {
        return column != null && column < row.cells().size() ? row.cells().get(column).strip() : "";
    }

    public List<Review> review(List<DraftRow> rows) throws SQLException {
        Catalog current = loadCatalog();
        Map<Integer, NewBankQuestion> prepared = new HashMap<>();
        Map<Integer, String> invalid = new HashMap<>();
        Set<BigInteger> subjectIds = new HashSet<>();
        for (DraftRow row : rows) {
            try {
                NewBankQuestion question = validate(row, current);
                prepared.put(row.id(), question);
                subjectIds.add(question.subjectId());
            } catch (InputException error) {
                invalid.put(row.id(), error.getMessage());
            }
        }

        Map<Key, List<Existing>> seen = index(questions.importCandidates(subjectIds));
        List<Review> result = new ArrayList<>();
        for (DraftRow row : rows) {
            NewBankQuestion question = prepared.get(row.id());
            if (question == null) result.add(new Review(row, null, invalid.get(row.id()), null, false));
            else result.add(checkDuplicate(row, question, seen));
        }
        return result;
    }

    public void confirm(List<DraftRow> selected, BigInteger author) throws SQLException, InputException {
        if (selected.isEmpty()) throw new InputException("Chọn ít nhất một câu để xác nhận nhập.");
        List<Review> checked = review(selected);
        List<NewBankQuestion> questionsToSave = new ArrayList<>();
        for (Review row : checked) {
            if (!row.isValid()) {
                String label = row.row().sourceLine() == 0 ? "Dòng thêm trên web" : "Dòng " + row.row().sourceLine();
                throw new InputException(label + " — " + row.issue());
            }
            questionsToSave.add(row.question());
        }

        boolean saved = questions.importAll(questionsToSave, author, existing -> {
            Map<Key, List<Existing>> seen = index(existing);
            return checked.stream().allMatch(row -> checkDuplicate(row.row(), row.question(), seen).isValid());
        });
        if (!saved) throw new InputException("Ngân hàng hoặc danh mục vừa thay đổi. Hãy kiểm tra lại các dòng trước khi nhập.");
    }

    private static Review checkDuplicate(DraftRow row, NewBankQuestion question, Map<Key, List<Existing>> seen) {
        Key key = new Key(question.subjectId(), normalized(question.version().getContent()));
        Variant variant = variant(question.version(), question.options());
        List<Existing> matches = seen.computeIfAbsent(key, ignored -> new ArrayList<>());
        for (Existing match : matches) {
            if (match.variant().equals(variant)) {
                String message = match.id() == null ? "Trùng câu và đáp án với một dòng khác trong đợt nhập."
                        : "Câu hỏi và đáp án đã tồn tại trong ngân hàng.";
                return new Review(row, question, message, match.id(), false);
            }
        }
        if (!matches.isEmpty() && !row.allowSimilar()) {
            return new Review(row, question, "Cùng nội dung với câu khác. Hãy đối chiếu trước khi nhập.",
                    matches.get(0).id(), true);
        }
        matches.add(new Existing(null, variant));
        return new Review(row, question, null, null, false);
    }

    private static Map<Key, List<Existing>> index(List<BankQuestion> existing) {
        Map<Key, List<Existing>> byContent = new HashMap<>();
        for (BankQuestion question : existing) {
            Key key = new Key(question.getSubjectId(), normalized(question.getVersion().getContent()));
            byContent.computeIfAbsent(key, ignored -> new ArrayList<>()).add(
                    new Existing(question.getVersion().getQuestionId(), variant(question.getVersion(), question.getOptions())));
        }
        return byContent;
    }

    private static Variant variant(QuestionVersion version, List<AnswerOption> options) {
        List<Choice> choices = options.stream()
                .map(option -> new Choice(normalized(option.getContent()), option.isCorrect()))
                .sorted(java.util.Comparator.comparing(Choice::content).thenComparing(Choice::correct))
                .toList();
        return new Variant(version.getQuestionType(), choices);
    }

    private Catalog loadCatalog() throws SQLException {
        return catalogFrom(subjects(), topics());
    }

    private static Catalog catalogFrom(List<Subject> subjects, List<SubjectTopic> topics) {
        Map<String, Subject> byCode = new HashMap<>();
        for (Subject subject : subjects) {
            if (subject.isActive()) byCode.put(normalized(subject.getCode()), subject);
        }
        for (Subject subject : List.copyOf(byCode.values())) {
            byCode.putIfAbsent(normalized(subject.getName()), subject);
        }
        Map<BigInteger, Map<String, SubjectTopic>> bySubject = new HashMap<>();
        for (SubjectTopic topic : topics) {
            if (topic.isActive()) bySubject.computeIfAbsent(topic.getSubjectId(), ignored -> new HashMap<>())
                    .put(normalized(topic.getName()), topic);
        }
        return new Catalog(byCode, bySubject);
    }

    private static NewBankQuestion validate(DraftRow row, Catalog current) throws InputException {
        if (row.invalidCell()) {
            throw new InputException("Dòng có ô công thức hoặc ô Excel báo lỗi. Mở dòng và thay bằng giá trị cần nhập.");
        }

        Subject subject = current.subject(row.subject());
        if (subject == null) throw new InputException("Chọn một môn học đang hoạt động trong danh mục.");
        BigInteger topicId = null;
        if (!row.topic().isBlank()) {
            SubjectTopic topic = current.topic(subject, row.topic());
            if (topic == null) throw new InputException("Chủ đề không thuộc môn đã chọn hoặc chưa có trong danh mục.");
            topicId = topic.getId();
        }

        boolean blankOption = false;
        for (String option : row.options()) {
            if (option.isBlank()) blankOption = true;
            else if (blankOption) throw new InputException("Điền các phương án liên tiếp từ A.");
        }
        String[] correct = answerIndices(row.answer());
        String type = row.questionType().isBlank()
                ? (correct.length == 1 ? "SINGLE_CHOICE" : "MULTIPLE_CHOICE") : cleanType(row.questionType());
        return BankBO.validateQuestion(subject.getId(), topicId, cleanDifficulty(row.difficulty()), row.content(),
                type, row.options().toArray(String[]::new), correct);
    }

    private static String[] answerIndices(String answer) throws InputException {
        Set<String> indices = new LinkedHashSet<>();
        for (String part : answer.toUpperCase(Locale.ROOT).split(",", -1)) {
            String letter = part.strip();
            if (!letter.matches("[A-F]") || !indices.add(String.valueOf(letter.charAt(0) - 'A' + 1))) {
                throw new InputException("Đáp án đúng phải là chữ A–F, phân cách bằng dấu phẩy và không lặp.");
            }
        }
        return indices.toArray(String[]::new);
    }

    public static String cleanType(String type) {
        return switch (QuestionImportExcel.key(type)) {
            case "mot dap an", "mot dap an dung", "single", "single choice" -> "SINGLE_CHOICE";
            case "nhieu dap an", "nhieu dap an dung", "multiple", "multiple choice" -> "MULTIPLE_CHOICE";
            default -> type.strip();
        };
    }

    public static String cleanDifficulty(String difficulty) {
        return switch (QuestionImportExcel.key(difficulty)) {
            case "de", "easy" -> "EASY";
            case "trung binh", "medium" -> "MEDIUM";
            case "kho", "hard" -> "HARD";
            default -> difficulty.strip();
        };
    }

    public static List<String> blankOptions() {
        return Arrays.asList("", "", "", "", "", "");
    }

    private static String normalized(String value) {
        return Normalizer.normalize(value.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFC)
                .replaceAll("(?U)\\s+", " ");
    }
}
