package model.dao;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

import model.bean.AnswerOption;
import model.bean.BankQuestion;
import model.bean.BankTest;
import model.bean.NewBankQuestion;
import model.bean.QuestionVersion;

public final class QuestionBankDAO {

    private static final String COLUMNS = "SELECT q.subject_id, s.name AS subject_name, t.name AS topic_name,"
            + " v.id, v.question_id, v.version_no, v.topic_id, v.difficulty, v.content, v.question_type, v.status";

    private static final String QUESTION_TABLES = " FROM questions q JOIN subjects s ON s.id = q.subject_id";
    private static final String SHARED = " AND NOT EXISTS (SELECT 1 FROM test_private_questions private_q"
            + " WHERE private_q.question_id = q.id)";
    private static final String TOPIC = " LEFT JOIN subject_topics t ON t.id = v.topic_id";
    private static final String PUBLISHED_POOL = QUESTION_TABLES
            + " JOIN question_versions v ON v.id = (SELECT qv.id FROM question_versions qv"
            + " WHERE qv.question_id = q.id AND qv.status = 'READY' ORDER BY qv.version_no DESC LIMIT 1)"
            + TOPIC + " WHERE q.archived_at IS NULL AND q.subject_id = ? AND s.is_active = 1" + SHARED
            + " AND (? IS NULL OR v.topic_id = ?) AND (? IS NULL OR v.difficulty = ?)";
    private static final String TEST_POOL = COLUMNS + ", q.id AS source_question_id, 0 AS pinned" + PUBLISHED_POOL
            + " AND NOT EXISTS (SELECT 1 FROM test_question_overrides override_q"
            + " WHERE override_q.test_version_id = ? AND override_q.source_question_id = q.id)"
            + " UNION ALL " + COLUMNS + ", override_q.source_question_id, 1 AS pinned" + QUESTION_TABLES
            + " JOIN question_versions v ON v.question_id = q.id" + TOPIC
            + " JOIN test_question_overrides override_q ON override_q.question_version_id = v.id"
            + " WHERE override_q.test_version_id = ?";

    public List<BankQuestion> findQuestions(BigInteger subjectId, BigInteger topicId, String search,
            int limit, int offset) throws SQLException {
        String sql = COLUMNS + QUESTION_TABLES
                + " JOIN question_versions v ON v.id = (SELECT qv.id FROM question_versions qv"
                + " WHERE qv.question_id = q.id ORDER BY qv.version_no DESC LIMIT 1)" + TOPIC
                + " WHERE q.archived_at IS NULL" + SHARED + " AND (? IS NULL OR q.subject_id = ?)"
                + " AND (? IS NULL OR v.topic_id = ?) AND LOCATE(?, v.content) > 0"
                + " ORDER BY q.id DESC LIMIT ? OFFSET ?";
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, subjectId);
            BankSql.id(statement, 2, subjectId);
            BankSql.id(statement, 3, topicId);
            BankSql.id(statement, 4, topicId);
            statement.setString(5, search);
            statement.setInt(6, limit);
            statement.setInt(7, offset);
            return readQuestions(statement);
        }
    }

    public BankQuestion findQuestion(BigInteger questionId) throws SQLException {
        String sql = COLUMNS + QUESTION_TABLES
                + " JOIN question_versions v ON v.question_id = q.id" + TOPIC
                + " WHERE q.id = ? AND q.archived_at IS NULL" + SHARED + " ORDER BY v.version_no DESC LIMIT 1";
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, questionId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return question(result, findOptions(connection, BankSql.id(result, "id")));
            }
        }
    }

    public BigInteger create(BigInteger subjectId, BigInteger author, QuestionVersion version,
            List<AnswerOption> options) throws SQLException {
        try (Connection connection = BankSql.open()) {
            connection.setAutoCommit(false);
            try {
                BigInteger questionId = insertQuestion(connection, subjectId, author, version, options);
                connection.commit();
                return questionId;
            } catch (SQLException | RuntimeException error) {
                BankSql.rollback(connection, error);
                throw error;
            }
        }
    }

    public List<BankQuestion> importCandidates(Set<BigInteger> subjects) throws SQLException {
        try (Connection connection = BankSql.open()) {
            return importCandidates(connection, subjects);
        }
    }

    public boolean importAll(List<NewBankQuestion> batch, BigInteger author,
            Predicate<List<BankQuestion>> allowed) throws SQLException {
        Set<BigInteger> subjects = new TreeSet<>();
        Map<BigInteger, BigInteger> topics = new java.util.TreeMap<>();
        for (NewBankQuestion question : batch) {
            subjects.add(question.subjectId());
            if (question.version().getTopicId() != null) {
                topics.put(question.version().getTopicId(), question.subjectId());
            }
        }

        try (Connection connection = BankSql.open()) {
            connection.setAutoCommit(false);
            try {
                if (!lockCatalog(connection, subjects, topics) || !allowed.test(importCandidates(connection, subjects))) {
                    connection.rollback();
                    return false;
                }
                for (NewBankQuestion question : batch) {
                    insertQuestion(connection, question.subjectId(), author, question.version(), question.options());
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException error) {
                BankSql.rollback(connection, error);
                throw error;
            }
        }
    }

    private static boolean lockCatalog(Connection connection, Set<BigInteger> subjects,
            Map<BigInteger, BigInteger> topics) throws SQLException {
        String sql = "SELECT id FROM subjects WHERE is_active = 1 AND id IN (" + placeholders(subjects.size())
                + ") ORDER BY id FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindIds(statement, subjects);
            int count = 0;
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) count++;
            }
            if (count != subjects.size()) return false;
        }
        if (topics.isEmpty()) return true;

        sql = "SELECT id, subject_id FROM subject_topics WHERE is_active = 1 AND id IN (" + placeholders(topics.size())
                + ") ORDER BY id FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindIds(statement, topics.keySet());
            int count = 0;
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    if (!BankSql.id(rows, "subject_id").equals(topics.get(BankSql.id(rows, "id")))) return false;
                    count++;
                }
            }
            return count == topics.size();
        }
    }

    private static List<BankQuestion> importCandidates(Connection connection, Set<BigInteger> subjects)
            throws SQLException {
        if (subjects.isEmpty()) return Collections.emptyList();
        String sql = COLUMNS + ", o.id AS option_id, o.content AS option_content, o.display_order, o.is_correct"
                + QUESTION_TABLES + " JOIN question_versions v ON v.id = (SELECT ready.id FROM question_versions ready"
                + " WHERE ready.question_id = q.id AND ready.status = 'READY' ORDER BY ready.version_no DESC LIMIT 1)"
                + TOPIC + " LEFT JOIN answer_options o ON o.question_version_id = v.id"
                + " WHERE q.archived_at IS NULL" + SHARED + " AND q.subject_id IN (" + placeholders(subjects.size()) + ")"
                + " ORDER BY v.id, o.display_order";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bindIds(statement, subjects);
            return readWithOptions(statement);
        }
    }

    private static String placeholders(int count) {
        return String.join(",", Collections.nCopies(count, "?"));
    }

    private static void bindIds(PreparedStatement statement, Set<BigInteger> ids) throws SQLException {
        int index = 1;
        for (BigInteger id : ids) BankSql.id(statement, index++, id);
    }

    private static BigInteger insertQuestion(Connection connection, BigInteger subjectId, BigInteger author,
            QuestionVersion version, List<AnswerOption> options) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO questions (subject_id, created_by, created_at) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            BankSql.id(statement, 1, subjectId);
            BankSql.id(statement, 2, author);
            statement.setObject(3, BankSql.now());
            BigInteger id = BankSql.insert(statement);
            insertVersion(connection, id, 1L, author, version, options);
            return id;
        }
    }

    static QuestionVersion insertPrivateQuestion(Connection connection, BigInteger templateId,
            NewBankQuestion question, BigInteger author) throws SQLException {
        BigInteger questionId = insertQuestion(connection, question.subjectId(), author, question.version(), question.options());
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO test_private_questions (question_id, template_id) VALUES (?, ?)")) {
            BankSql.id(statement, 1, questionId);
            BankSql.id(statement, 2, templateId);
            statement.executeUpdate();
        }
        return question.version();
    }

    public boolean revise(BigInteger questionId, BigInteger subjectId, long expectedVersion, BigInteger author,
            QuestionVersion version, List<AnswerOption> options) throws SQLException {
        try (Connection connection = BankSql.open()) {
            connection.setAutoCommit(false);
            try {
                long latest = lockLatestVersion(connection, questionId, subjectId);
                if (latest != expectedVersion) {
                    connection.rollback();
                    return false;
                }
                insertVersion(connection, questionId, latest + 1, author, version, options);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException error) {
                BankSql.rollback(connection, error);
                throw error;
            }
        }
    }

    public int countEligible(BigInteger subjectId, BigInteger topicId, String difficulty) throws SQLException {
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*)" + PUBLISHED_POOL)) {
            eligibleParameters(statement, subjectId, topicId, difficulty);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    public record PoolSize(int total, int pinned) {}

    static int freezeExamPool(Connection connection, BigInteger examId, BankTest source) throws SQLException {
        String sql = "INSERT INTO exam_question_pool (exam_id, question_id, question_version_id, display_order)"
                + " SELECT ?, question_id, id, CASE WHEN pinned = 1 THEN"
                + " ROW_NUMBER() OVER (ORDER BY pinned DESC, source_question_id) ELSE NULL END"
                + " FROM (" + TEST_POOL + ") candidates";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, examId);
            testPoolParameters(statement, 2, source.getId(), source.getTemplate().getSubjectId(),
                    source.getRule().getTopicId(), source.getRule().getDifficulty());
            return statement.executeUpdate();
        }
    }

    static int frozenPinnedCount(Connection connection, BigInteger examId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM exam_question_pool WHERE exam_id=? AND display_order IS NOT NULL")) {
            BankSql.id(statement, 1, examId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    static PoolSize testPoolSize(Connection connection, BigInteger versionId, BigInteger subjectId,
            BigInteger topicId, String difficulty) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*), COALESCE(SUM(pinned), 0) FROM (" + TEST_POOL + ") candidates")) {
            testPoolParameters(statement, versionId, subjectId, topicId, difficulty);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return new PoolSize(result.getInt(1), result.getInt(2));
            }
        }
    }

    public PoolSize testPoolSize(BigInteger versionId, BigInteger subjectId, BigInteger topicId, String difficulty)
            throws SQLException {
        try (Connection connection = BankSql.open()) {
            return testPoolSize(connection, versionId, subjectId, topicId, difficulty);
        }
    }

    public List<BankQuestion> testQuestions(BigInteger versionId, BigInteger subjectId, BigInteger topicId,
            String difficulty, int limit, int offset, boolean draw) throws SQLException {
        String order = draw ? "draw_order, source_question_id" : "source_question_id";
        String pool = "SELECT candidates.*" + (draw ? ", RAND() AS draw_order" : "")
                + " FROM (" + TEST_POOL + ") candidates ORDER BY pinned DESC, " + order + " LIMIT ? OFFSET ?";
        String sql = withTestOptions(pool, draw ? "pool.draw_order, pool.source_question_id"
                : "pool.pinned DESC, pool.source_question_id");
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            testPoolParameters(statement, versionId, subjectId, topicId, difficulty);
            statement.setInt(8, limit);
            statement.setInt(9, offset);
            return readWithOptions(statement, true);
        }
    }

    public BankQuestion testQuestion(BigInteger versionId, BigInteger subjectId, BigInteger topicId,
            String difficulty, BigInteger sourceId) throws SQLException {
        String pool = "SELECT candidates.* FROM (" + TEST_POOL + ") candidates WHERE source_question_id = ?";
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(withTestOptions(pool, "pool.source_question_id"))) {
            testPoolParameters(statement, versionId, subjectId, topicId, difficulty);
            BankSql.id(statement, 8, sourceId);
            List<BankQuestion> items = readWithOptions(statement, true);
            return items.isEmpty() ? null : items.get(0);
        }
    }

    public List<BankQuestion> excludedQuestions(BigInteger versionId, int limit, int offset) throws SQLException {
        String sql = COLUMNS + QUESTION_TABLES
                + " JOIN question_versions v ON v.id = (SELECT qv.id FROM question_versions qv"
                + " WHERE qv.question_id = q.id AND qv.status = 'READY' ORDER BY qv.version_no DESC LIMIT 1)"
                + TOPIC + " JOIN test_question_overrides override_q ON override_q.source_question_id = q.id"
                + " WHERE override_q.test_version_id = ? AND override_q.question_version_id IS NULL" + SHARED
                + " ORDER BY q.id LIMIT ? OFFSET ?";
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, versionId);
            statement.setInt(2, limit);
            statement.setInt(3, offset);
            return readQuestions(statement);
        }
    }

    private static String withTestOptions(String pool, String order) {
        return "SELECT pool.*, o.id AS option_id, o.content AS option_content, o.display_order, o.is_correct"
                + " FROM (" + pool + ") pool LEFT JOIN answer_options o ON o.question_version_id = pool.id"
                + " ORDER BY " + order + ", o.display_order";
    }

    private static void testPoolParameters(PreparedStatement statement, BigInteger versionId, BigInteger subjectId,
            BigInteger topicId, String difficulty) throws SQLException {
        testPoolParameters(statement, 1, versionId, subjectId, topicId, difficulty);
    }

    private static void testPoolParameters(PreparedStatement statement, int first, BigInteger versionId,
            BigInteger subjectId, BigInteger topicId, String difficulty) throws SQLException {
        BankSql.id(statement, first, subjectId);
        BankSql.id(statement, first + 1, topicId);
        BankSql.id(statement, first + 2, topicId);
        statement.setString(first + 3, difficulty);
        statement.setString(first + 4, difficulty);
        BankSql.id(statement, first + 5, versionId);
        BankSql.id(statement, first + 6, versionId);
    }

    private static List<BankQuestion> readWithOptions(PreparedStatement statement) throws SQLException {
        return readWithOptions(statement, false);
    }

    private static List<BankQuestion> readWithOptions(PreparedStatement statement, boolean testPool) throws SQLException {
        Map<BigInteger, BankQuestion> questions = new LinkedHashMap<>();
        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                BigInteger versionId = BankSql.id(result, "id");
                BankQuestion question = questions.get(versionId);
                if (question == null) {
                    question = question(result, new ArrayList<>(), testPool);
                    questions.put(versionId, question);
                }
                if (result.getString("option_id") != null) question.getOptions().add(option(result, versionId));
            }
        }
        return new ArrayList<>(questions.values());
    }

    private static void eligibleParameters(PreparedStatement statement, BigInteger subjectId,
            BigInteger topicId, String difficulty) throws SQLException {
        BankSql.id(statement, 1, subjectId);
        BankSql.id(statement, 2, topicId);
        BankSql.id(statement, 3, topicId);
        statement.setString(4, difficulty);
        statement.setString(5, difficulty);
    }

    private static long lockLatestVersion(Connection connection, BigInteger questionId, BigInteger subjectId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM questions q WHERE id = ? AND subject_id = ? AND archived_at IS NULL" + SHARED + " FOR UPDATE")) {
            BankSql.id(statement, 1, questionId);
            BankSql.id(statement, 2, subjectId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return 0;
            }
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT version_no FROM question_versions WHERE question_id = ? ORDER BY version_no DESC LIMIT 1 FOR UPDATE")) {
            BankSql.id(statement, 1, questionId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong("version_no") : 0;
            }
        }
    }

    private static void insertVersion(Connection connection, BigInteger questionId, long number,
            BigInteger author, QuestionVersion version, List<AnswerOption> options) throws SQLException {
        String sql = "INSERT INTO question_versions (question_id, version_no, topic_id, difficulty, content,"
                + " question_type, status, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?, 'READY', ?, ?)";
        BigInteger versionId;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BankSql.id(statement, 1, questionId);
            statement.setLong(2, number);
            BankSql.id(statement, 3, version.getTopicId());
            statement.setString(4, version.getDifficulty());
            statement.setString(5, version.getContent());
            statement.setString(6, version.getQuestionType());
            BankSql.id(statement, 7, author);
            statement.setObject(8, BankSql.now());
            versionId = BankSql.insert(statement);
        }
        version.setQuestionId(questionId);
        version.setId(versionId);
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO answer_options (question_version_id, content, display_order, is_correct) VALUES (?, ?, ?, ?)")) {
            for (AnswerOption option : options) {
                BankSql.id(statement, 1, versionId);
                statement.setString(2, option.getContent());
                statement.setInt(3, option.getDisplayOrder());
                statement.setBoolean(4, option.isCorrect());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static List<AnswerOption> findOptions(Connection connection, BigInteger versionId) throws SQLException {
        List<AnswerOption> options = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id AS option_id, content AS option_content, display_order, is_correct"
                        + " FROM answer_options WHERE question_version_id = ? ORDER BY display_order")) {
            BankSql.id(statement, 1, versionId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    options.add(option(result, versionId));
                }
            }
        }
        return options;
    }

    private static AnswerOption option(ResultSet result, BigInteger versionId) throws SQLException {
        AnswerOption option = new AnswerOption();
        option.setId(BankSql.id(result, "option_id"));
        option.setQuestionVersionId(versionId);
        option.setContent(result.getString("option_content"));
        option.setDisplayOrder(result.getInt("display_order"));
        option.setCorrect(result.getBoolean("is_correct"));
        return option;
    }

    private static List<BankQuestion> readQuestions(PreparedStatement statement) throws SQLException {
        List<BankQuestion> questions = new ArrayList<>();
        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) questions.add(question(result, Collections.emptyList()));
        }
        return questions;
    }

    private static BankQuestion question(ResultSet result, List<AnswerOption> options) throws SQLException {
        return question(result, options, false);
    }

    private static BankQuestion question(ResultSet result, List<AnswerOption> options, boolean testPool) throws SQLException {
        QuestionVersion version = new QuestionVersion();
        version.setId(BankSql.id(result, "id"));
        version.setQuestionId(BankSql.id(result, "question_id"));
        version.setVersionNo(result.getLong("version_no"));
        version.setTopicId(BankSql.id(result, "topic_id"));
        version.setDifficulty(result.getString("difficulty"));
        version.setContent(result.getString("content"));
        version.setQuestionType(result.getString("question_type"));
        version.setStatus(result.getString("status"));
        return new BankQuestion(version, BankSql.id(result, "subject_id"),
                result.getString("subject_name"), result.getString("topic_name"), options,
                testPool ? BankSql.id(result, "source_question_id") : version.getQuestionId(),
                testPool && result.getBoolean("pinned"));
    }
}
