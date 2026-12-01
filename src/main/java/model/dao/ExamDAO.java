
package model.dao;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import config.ExamTime;
import model.bean.BankTest;
import model.bean.Exam;

public final class ExamDAO {
    private static final String SELECT = "SELECT e.*, p.password_hash FROM exams e"
            + " LEFT JOIN exam_passwords p ON p.exam_id = e.id";

    public record ExamAccess(Exam exam, String passwordHash) {}

    public List<Exam> list(boolean admin, boolean guest, boolean archived, String search, int limit, int offset)
            throws SQLException {
        String visibility = admin ? (archived ? "" : " AND e.status <> 'ARCHIVED'")
                : " AND e.status = 'PUBLISHED' AND (e.closes_at IS NULL OR e.closes_at > UTC_TIMESTAMP(6))"
                    + (guest ? " AND e.access_mode = 'PUBLIC'" : " AND (e.access_mode = 'PUBLIC' OR p.password_hash IS NOT NULL)");
        String sql = SELECT + " WHERE (LOCATE(?, e.title) > 0 OR LOCATE(?, e.code) > 0)" + visibility
                + " ORDER BY e.id DESC LIMIT ? OFFSET ?";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, search);
            statement.setString(2, search);
            statement.setInt(3, limit);
            statement.setInt(4, offset);
            List<Exam> exams = new ArrayList<>();
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) exams.add(read(result));
            }
            return exams;
        }
    }

    public ExamAccess find(BigInteger id) throws SQLException {
        try (Connection connection = BankSql.open()) {
            return find(connection, id, false);
        }
    }

    static ExamAccess find(Connection connection, BigInteger id, boolean lock) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE e.id = ?"
                + (lock ? " FOR UPDATE" : ""))) {
            BankSql.id(statement, 1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? new ExamAccess(read(result), result.getString("password_hash")) : null;
            }
        }
    }

    public enum Rejection { CHANGED, POOL }
    public record Saved(BigInteger id, Rejection rejection) {}

    public Saved save(Exam exam, BankTest source, String newPasswordHash, boolean publish) throws SQLException {
        try (Connection connection = BankSql.open()) {
            connection.setAutoCommit(false);
            try {
                boolean newExam = exam.getId() == null;
                ExamAccess previous = newExam ? null : find(connection, exam.getId(), true);
                if (!newExam && (previous == null || !previous.exam().getStatus().equals(exam.getStatus())
                        || !List.of("DRAFT", "PUBLISHED").contains(previous.exam().getStatus()))) {
                    connection.rollback();
                    return new Saved(null, Rejection.CHANGED);
                }
                boolean launching = publish && "DRAFT".equals(exam.getStatus());
                if (!newExam && "PUBLISHED".equals(exam.getStatus())
                        && !previous.exam().getTestVersionId().equals(exam.getTestVersionId())) {
                    connection.rollback();
                    return new Saved(null, Rejection.CHANGED);
                }
                if ("RESTRICTED".equals(exam.getAccessMode()) && newPasswordHash == null
                        && (previous == null || previous.passwordHash() == null)) {
                    connection.rollback();
                    return new Saved(null, Rejection.CHANGED);
                }
                exam.setStatus(launching ? "PUBLISHED" : exam.getStatus());
                BigInteger id = write(connection, exam, newExam);
                savePassword(connection, id, exam.getAccessMode(), newPasswordHash);
                if (launching && !freezeQuestions(connection, id, source)) {
                    connection.rollback();
                    return new Saved(null, Rejection.POOL);
                }
                connection.commit();
                return new Saved(id, null);
            } catch (SQLException | RuntimeException error) {
                BankSql.rollback(connection, error);
                throw error;
            }
        }
    }

    private static BigInteger write(Connection connection, Exam exam, boolean newExam) throws SQLException {
        String values = "title=?, description=?, test_version_id=?, access_mode=?, allow_guests=?, status=?,"
                + " opens_at=?, closes_at=?, duration_minutes=?, max_attempts=?, draw_scope=?";
        String sql = newExam ? "INSERT INTO exams SET " + values + ", code=?, created_by=?, created_at=?"
                : "UPDATE exams SET " + values + " WHERE id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, exam.getTitle());
            statement.setString(2, exam.getDescription());
            BankSql.id(statement, 3, exam.getTestVersionId());
            statement.setString(4, exam.getAccessMode());
            statement.setBoolean(5, exam.isAllowGuests());
            statement.setString(6, exam.getStatus());
            statement.setString(7, ExamTime.database(exam.getOpensAt()));
            statement.setString(8, ExamTime.database(exam.getClosesAt()));
            statement.setInt(9, exam.getDurationMinutes());
            statement.setInt(10, exam.getMaxAttempts());
            statement.setString(11, exam.getDrawScope());
            if (newExam) {
                statement.setString(12, exam.getCode());
                BankSql.id(statement, 13, exam.getCreatedBy());
                statement.setObject(14, BankSql.now());
                return BankSql.insert(statement);
            }
            BankSql.id(statement, 12, exam.getId());
            statement.executeUpdate();
            return exam.getId();
        }
    }

    private static void savePassword(Connection connection, BigInteger examId, String mode, String hash)
            throws SQLException {
        if ("PUBLIC".equals(mode)) {
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM exam_passwords WHERE exam_id = ?")) {
                BankSql.id(statement, 1, examId);
                statement.executeUpdate();
            }
        } else if (hash != null) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO exam_passwords (exam_id,password_hash) VALUES (?,?)"
                    + " ON DUPLICATE KEY UPDATE password_hash=VALUES(password_hash)")) {
                BankSql.id(statement, 1, examId);
                statement.setString(2, hash);
                statement.executeUpdate();
            }
        }
    }

    private static boolean freezeQuestions(Connection connection, BigInteger examId, BankTest source) throws SQLException {
        if ("RANDOM".equals(source.getVersion().getSelectionMode())) {
            int available = QuestionBankDAO.freezeExamPool(connection, examId, source);
            return available >= source.getRule().getQuestionCount()
                    && QuestionBankDAO.frozenPinnedCount(connection, examId) <= source.getRule().getQuestionCount();
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO exam_question_pool (exam_id,question_id,question_version_id,display_order)"
                + " SELECT ?, question_id, question_version_id, display_order FROM test_version_questions WHERE test_version_id = ?")) {
            BankSql.id(statement, 1, examId);
            BankSql.id(statement, 2, source.getId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean changeStatus(BigInteger id, boolean archive) throws SQLException {
        String sql = archive ? "UPDATE exams SET status='ARCHIVED' WHERE id=? AND status <> 'ARCHIVED'"
                : "UPDATE exams SET status='CLOSED' WHERE id=? AND status='PUBLISHED'";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, id);
            return statement.executeUpdate() == 1;
        }
    }

    static Exam read(ResultSet row) throws SQLException {
        Exam exam = new Exam();
        exam.setId(BankSql.id(row, "id"));
        exam.setCode(row.getString("code"));
        exam.setTitle(row.getString("title"));
        exam.setDescription(row.getString("description"));
        exam.setTestVersionId(BankSql.id(row, "test_version_id"));
        exam.setStatus(row.getString("status"));
        exam.setAccessMode(row.getString("access_mode"));
        exam.setAllowGuests(row.getBoolean("allow_guests"));
        exam.setOpensAt(row.getObject("opens_at", LocalDateTime.class));
        exam.setClosesAt(row.getObject("closes_at", LocalDateTime.class));
        exam.setDurationMinutes(row.getInt("duration_minutes"));
        exam.setMaxAttempts(row.getInt("max_attempts"));
        exam.setDrawScope(row.getString("draw_scope"));
        return exam;
    }
}
