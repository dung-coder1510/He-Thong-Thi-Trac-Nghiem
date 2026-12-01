
package model.dao;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.bean.Attempt;

public final class ExamStatsDAO {
    public record Totals(long studentCount, long studentFinished, BigDecimal studentAverage,
            long guestStarted, long guestFinished, long guestExpired, BigDecimal guestAverage) {
        public long getStudentCount() { return studentCount; }
        public long getStudentFinished() { return studentFinished; }
        public BigDecimal getStudentAverage() { return studentAverage; }
        public long getGuestStarted() { return guestStarted; }
        public long getGuestFinished() { return guestFinished; }
        public long getGuestExpired() { return guestExpired; }
        public BigDecimal getGuestAverage() { return guestAverage; }
    }

    public record Student(BigInteger id, String username, String fullName, int started, int finished,
            BigDecimal bestScore, boolean active) {
        public BigInteger getId() { return id; }
        public String getUsername() { return username; }
        public String getFullName() { return fullName; }
        public int getStarted() { return started; }
        public int getFinished() { return finished; }
        public BigDecimal getBestScore() { return bestScore; }
        public boolean isActive() { return active; }
    }

    public Totals totals(BigInteger exam) throws SQLException {
        String sql = "SELECT student_count, student_finished, student_average,"
                + " guest_started+old_finished AS guest_started, guest_finished+old_finished AS guest_finished,"
                + " guest_expired+old_expired AS guest_expired,"
                + " ROUND((guest_scores+old_score_sum)/NULLIF(guest_finished+old_finished,0),2) AS guest_average"
                + " FROM (SELECT COUNT(*) AS student_count, COUNT(best) AS student_finished,"
                + " ROUND(AVG(best),2) AS student_average FROM (SELECT MAX(score) AS best FROM attempts"
                + " WHERE exam_id=? AND student_id IS NOT NULL GROUP BY student_id) students) s"
                + " CROSS JOIN (SELECT COUNT(*) AS guest_started, COUNT(score) AS guest_finished,"
                + " COALESCE(SUM(status='EXPIRED'),0) AS guest_expired, COALESCE(SUM(score),0) AS guest_scores"
                + " FROM attempts WHERE exam_id=? AND guest_session_id IS NOT NULL) g"
                + " CROSS JOIN (SELECT COALESCE(SUM(finished_count),0) AS old_finished,"
                + " COALESCE(SUM(expired_count),0) AS old_expired, COALESCE(SUM(score_sum),0) AS old_score_sum"
                + " FROM exam_guest_totals WHERE exam_id=?) old";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) BankSql.id(statement, i, exam);
            try (ResultSet row = statement.executeQuery()) {
                row.next();
                return new Totals(row.getLong("student_count"), row.getLong("student_finished"),
                        row.getBigDecimal("student_average"), row.getLong("guest_started"),
                        row.getLong("guest_finished"), row.getLong("guest_expired"), row.getBigDecimal("guest_average"));
            }
        }
    }

    public List<Student> students(BigInteger exam, String search, int limit, int offset) throws SQLException {
        String sql = "SELECT u.id,u.username,u.full_name,COUNT(*) AS started,COUNT(a.score) AS finished,"
                + " MAX(a.score) AS best_score, MAX(a.status='IN_PROGRESS') AS active"
                + " FROM attempts a JOIN users u ON u.id=a.student_id WHERE a.exam_id=?"
                + " AND (LOCATE(?,u.full_name)>0 OR LOCATE(?,u.username)>0)"
                + " GROUP BY u.id,u.username,u.full_name ORDER BY best_score DESC,u.full_name,u.id LIMIT ? OFFSET ?";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, exam);
            statement.setString(2, search);
            statement.setString(3, search);
            statement.setInt(4, limit);
            statement.setInt(5, offset);
            List<Student> students = new ArrayList<>();
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) students.add(new Student(BankSql.id(row, "id"), row.getString("username"),
                        row.getString("full_name"), row.getInt("started"), row.getInt("finished"),
                        row.getBigDecimal("best_score"), row.getBoolean("active")));
            }
            return students;
        }
    }

    public List<Attempt> studentAttempts(BigInteger exam, BigInteger student, int limit, int offset) throws SQLException {
        String sql = "SELECT * FROM attempts WHERE exam_id=? AND student_id=? ORDER BY attempt_no DESC LIMIT ? OFFSET ?";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, exam);
            BankSql.id(statement, 2, student);
            statement.setInt(3, limit);
            statement.setInt(4, offset);
            List<Attempt> attempts = new ArrayList<>();
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) attempts.add(AttemptDAO.read(row));
            }
            return attempts;
        }
    }
}
