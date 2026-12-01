package model.dao;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.bean.BankTest;
import model.bean.NewBankQuestion;
import model.bean.QuestionVersion;
import model.bean.TestSelectionRule;
import model.bean.TestTemplate;
import model.bean.TestVersion;

public final class TestBankDAO {

    private static final String LATEST = " AND v.version_no = (SELECT MAX(latest.version_no) FROM test_versions latest"
            + " WHERE latest.template_id = p.id)";

    private static final String SELECT = "SELECT p.id AS template_id, p.title, p.description, p.subject_id,"
            + " s.name AS subject_name, v.id AS version_id, v.version_no, v.selection_mode, v.status,"
            + " r.question_count, r.topic_id, r.difficulty, t.name AS topic_name"
            + " FROM test_templates p JOIN subjects s ON s.id = p.subject_id"
            + " JOIN test_versions v ON v.template_id = p.id"
            + " LEFT JOIN test_selection_rules r ON r.test_version_id = v.id"
            + " LEFT JOIN subject_topics t ON t.id = r.topic_id"
            + " WHERE p.archived_at IS NULL";

    public List<BankTest> findTemplates() throws SQLException {
        String sql = SELECT + LATEST + " ORDER BY p.id DESC";
        List<BankTest> templates = new ArrayList<>();
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) templates.add(read(result));
        }
        return templates;
    }

    public BankTest findVersion(BigInteger versionId) throws SQLException {
        return findOne(SELECT + " AND v.id = ?", versionId);
    }

    public BankTest findLatest(BigInteger templateId) throws SQLException {
        return findOne(SELECT + LATEST + " AND p.id = ?", templateId);
    }

    private static BankTest findOne(String sql, BigInteger id) throws SQLException {
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? read(result) : null;
            }
        }
    }

    public BigInteger createRandom(TestTemplate template, TestSelectionRule rule, BigInteger author) throws SQLException {
        try (Connection connection = BankSql.open()) {
            connection.setAutoCommit(false);
            try {
                BigInteger templateId = insertTemplate(connection, template, author);
                BigInteger versionId = insertRandomVersion(connection, templateId, 1, rule, author);
                connection.commit();
                return versionId;
            } catch (SQLException | RuntimeException error) {
                BankSql.rollback(connection, error);
                throw error;
            }
        }
    }

    public record QuestionChange(BigInteger sourceId, BigInteger selectedVersion, NewBankQuestion privateQuestion,
            boolean restore, boolean remove) {}

    public record Revision(BigInteger versionId, QuestionBankDAO.PoolSize invalidPool) {}

    public Revision reviseRandom(BankTest previous, TestTemplate changes, TestSelectionRule rule, BigInteger author,
            QuestionChange questionChange)
            throws SQLException {
        BigInteger templateId = previous.getTemplate().getId();
        try (Connection connection = BankSql.open()) {
            connection.setAutoCommit(false);
            try {
                if (!lockTemplate(connection, templateId) || !isLatest(connection, templateId, previous.getId())) {
                    connection.rollback();
                    return new Revision(null, null);
                }
                BigInteger versionId = insertRandomVersion(connection, templateId,
                        previous.getVersion().getVersionNo() + 1, rule, author);
                copyQuestionOverrides(connection, previous.getId(), versionId, questionChange == null ? null : questionChange.sourceId());
                if (questionChange != null && !questionChange.restore()) {
                    saveQuestionOverride(connection, templateId, versionId, questionChange, author);
                }
                QuestionBankDAO.PoolSize pool = QuestionBankDAO.testPoolSize(connection, versionId,
                        previous.getTemplate().getSubjectId(), rule.getTopicId(), rule.getDifficulty());
                int count = rule.getQuestionCount();
                if (questionChange != null && !questionChange.restore() && pool.total() > 0) {
                    int adjusted = questionChange.remove() ? Math.min(pool.total(), count) : Math.max(pool.pinned(), count);
                    if (adjusted != count && adjusted <= 65_535) {
                        count = adjusted;
                        updateQuestionCount(connection, versionId, count);
                    }
                }
                if (pool.pinned() > count || pool.total() < count) {
                    connection.rollback();
                    return new Revision(null, pool);
                }
                if (changes != null) updateTemplate(connection, templateId, changes);
                connection.commit();
                return new Revision(versionId, null);
            } catch (SQLException | RuntimeException error) {
                BankSql.rollback(connection, error);
                throw error;
            }
        }
    }

    private static void updateQuestionCount(Connection connection, BigInteger versionId, int count) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE test_selection_rules SET question_count = ? WHERE test_version_id = ?")) {
            statement.setInt(1, count);
            BankSql.id(statement, 2, versionId);
            statement.executeUpdate();
        }
    }

    public Set<BigInteger> pinnedQuestionIds(BigInteger versionId) throws SQLException {
        Set<BigInteger> ids = new HashSet<>();
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT source_question_id FROM test_question_overrides WHERE test_version_id = ?"
                             + " AND question_version_id IS NOT NULL")) {
            BankSql.id(statement, 1, versionId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) ids.add(BankSql.id(result, "source_question_id"));
            }
        }
        return ids;
    }

    public boolean isExcluded(BigInteger versionId, BigInteger sourceId) throws SQLException {
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM test_question_overrides WHERE test_version_id = ? AND source_question_id = ?"
                             + " AND question_version_id IS NULL")) {
            BankSql.id(statement, 1, versionId);
            BankSql.id(statement, 2, sourceId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static void updateTemplate(Connection connection, BigInteger templateId, TestTemplate changes) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE test_templates SET title = ?, description = ? WHERE id = ?")) {
            statement.setString(1, changes.getTitle());
            statement.setString(2, changes.getDescription());
            BankSql.id(statement, 3, templateId);
            statement.executeUpdate();
        }
    }

    private static void copyQuestionOverrides(Connection connection, BigInteger previous, BigInteger versionId,
            BigInteger changedSource) throws SQLException {
        String sql = "INSERT INTO test_question_overrides (test_version_id, source_question_id, question_version_id)"
                + " SELECT ?, source_question_id, question_version_id FROM test_question_overrides WHERE test_version_id = ?"
                + (changedSource == null ? "" : " AND source_question_id <> ?");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, versionId);
            BankSql.id(statement, 2, previous);
            if (changedSource != null) BankSql.id(statement, 3, changedSource);
            statement.executeUpdate();
        }
    }

    private static void saveQuestionOverride(Connection connection, BigInteger templateId, BigInteger versionId,
            QuestionChange change, BigInteger author) throws SQLException {
        BigInteger sourceId = change.sourceId();
        BigInteger selectedVersion = change.selectedVersion();
        if (change.privateQuestion() != null) {
            QuestionVersion copy = QuestionBankDAO.insertPrivateQuestion(connection, templateId, change.privateQuestion(), author);
            if (sourceId == null) sourceId = copy.getQuestionId();
            selectedVersion = copy.getId();
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO test_question_overrides (test_version_id, source_question_id, question_version_id) VALUES (?, ?, ?)")) {
            BankSql.id(statement, 1, versionId);
            BankSql.id(statement, 2, sourceId);
            BankSql.id(statement, 3, selectedVersion);
            statement.executeUpdate();
        }
    }

    private static boolean lockTemplate(Connection connection, BigInteger templateId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM test_templates WHERE id = ? AND archived_at IS NULL FOR UPDATE")) {
            BankSql.id(statement, 1, templateId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static boolean isLatest(Connection connection, BigInteger templateId, BigInteger expected) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM test_versions WHERE template_id = ? ORDER BY version_no DESC LIMIT 1 FOR UPDATE")) {
            BankSql.id(statement, 1, templateId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && expected.equals(BankSql.id(result, "id"));
            }
        }
    }

    private static BigInteger insertTemplate(Connection connection, TestTemplate template, BigInteger author)
            throws SQLException {
        String sql = "INSERT INTO test_templates (subject_id, title, description, created_by, created_at)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BankSql.id(statement, 1, template.getSubjectId());
            statement.setString(2, template.getTitle());
            statement.setString(3, template.getDescription());
            BankSql.id(statement, 4, author);
            statement.setObject(5, BankSql.now());
            return BankSql.insert(statement);
        }
    }

    private static BigInteger insertRandomVersion(Connection connection, BigInteger templateId, long versionNo,
            TestSelectionRule rule, BigInteger author)
            throws SQLException {
        String sql = "INSERT INTO test_versions (template_id, version_no, selection_mode, status, created_by, created_at)"
                + " VALUES (?, ?, 'RANDOM', 'READY', ?, ?)";
        BigInteger versionId;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            BankSql.id(statement, 1, templateId);
            statement.setLong(2, versionNo);
            BankSql.id(statement, 3, author);
            statement.setObject(4, BankSql.now());
            versionId = BankSql.insert(statement);
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO test_selection_rules (test_version_id, question_count, topic_id, difficulty) VALUES (?, ?, ?, ?)")) {
            BankSql.id(statement, 1, versionId);
            statement.setInt(2, rule.getQuestionCount());
            BankSql.id(statement, 3, rule.getTopicId());
            statement.setString(4, rule.getDifficulty());
            statement.executeUpdate();
        }
        return versionId;
    }

    private static BankTest read(ResultSet result) throws SQLException {
        TestTemplate template = new TestTemplate();
        template.setId(BankSql.id(result, "template_id"));
        template.setSubjectId(BankSql.id(result, "subject_id"));
        template.setTitle(result.getString("title"));
        template.setDescription(result.getString("description"));

        TestVersion version = new TestVersion();
        version.setId(BankSql.id(result, "version_id"));
        version.setTemplateId(template.getId());
        version.setVersionNo(result.getLong("version_no"));
        version.setSelectionMode(result.getString("selection_mode"));
        version.setStatus(result.getString("status"));

        int questionCount = result.getInt("question_count");
        TestSelectionRule rule = null;
        if (!result.wasNull()) {
            rule = new TestSelectionRule();
            rule.setTestVersionId(version.getId());
            rule.setQuestionCount(questionCount);
            rule.setTopicId(BankSql.id(result, "topic_id"));
            rule.setDifficulty(result.getString("difficulty"));
        }

        return new BankTest(template, version, rule, result.getString("subject_name"), result.getString("topic_name"));
    }
}
