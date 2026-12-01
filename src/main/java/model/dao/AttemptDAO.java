
package model.dao;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import model.bean.Attempt;
import model.bean.Exam;
import model.bean.ExamParticipant;

public final class AttemptDAO {
    private static final String ACTIVE = "IN_PROGRESS";
    private static final int GUEST_DAYS = 7;
    private static final DateTimeFormatter SQL_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSS");

    public record Start(Attempt attempt, String rejection) {}
    public record Save(String state, int answered) {}

    public record Option(BigInteger id, String content, boolean selected) {
        public BigInteger getId() { return id; }
        public String getContent() { return content; }
        public boolean isSelected() { return selected; }
    }

    public record Question(String content, boolean multiple, List<Option> options) {
        public String getContent() { return content; }
        public boolean isMultiple() { return multiple; }
        public List<Option> getOptions() { return options; }
    }

    public record Position(int number, boolean answered) {
        public int getNumber() { return number; }
        public boolean isAnswered() { return answered; }
    }

    public record Progress(int total, int answered) {
        public int getTotal() { return total; }
        public int getAnswered() { return answered; }
    }

    public record History(Attempt attempt, String title) {
        public Attempt getAttempt() { return attempt; }
        public String getTitle() { return title; }
    }

    private record Assigned(BigInteger questionId, BigInteger versionId) {}

    @FunctionalInterface
    private interface Transaction<T> {
        T run(Connection connection) throws SQLException;
    }

    private static <T> T transact(Transaction<T> transaction) throws SQLException {
        try (Connection connection = BankSql.open()) {
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            connection.setAutoCommit(false);
            try {
                T result = transaction.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException error) {
                BankSql.rollback(connection, error);
                throw error;
            }
        }
    }

    public static LocalDateTime now() {
        return BankSql.now().truncatedTo(ChronoUnit.MICROS);
    }

    public BigInteger guest(byte[] tokenHash, boolean create) throws SQLException {
        try (Connection connection = BankSql.open();
             PreparedStatement query = connection.prepareStatement(
                     "SELECT id FROM guest_sessions WHERE token_hash=? AND expires_at>UTC_TIMESTAMP(6)")) {
            query.setBytes(1, tokenHash);
            try (ResultSet row = query.executeQuery()) {
                if (row.next()) return BankSql.id(row, "id");
            }
            if (!create) return null;
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO guest_sessions (token_hash,created_at,expires_at) VALUES (?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                LocalDateTime now = now();
                insert.setBytes(1, tokenHash);
                insert.setString(2, SQL_TIME.format(now));
                insert.setString(3, SQL_TIME.format(now.plusDays(GUEST_DAYS)));
                return BankSql.insert(insert);
            }
        }
    }

    public Attempt active(ExamParticipant owner) throws SQLException {
        if (owner == null) return null;
        return transact(connection -> {
            Attempt attempt = active(connection, owner);
            while (attempt != null && expire(connection, attempt, now())) {
                attempt = active(connection, owner);
            }
            return attempt;
        });
    }

    private static Attempt active(Connection connection, ExamParticipant owner) throws SQLException {
        String sql = "SELECT * FROM attempts WHERE " + ownerField(owner) + "=? AND status='IN_PROGRESS'"
                + " ORDER BY id LIMIT 1 FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, owner.id());
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? read(row) : null;
            }
        }
    }

    public Start start(BigInteger examId, ExamParticipant owner, String verifiedHash) throws SQLException {
        return transact(connection -> {
            if (!lockOwner(connection, owner)) return new Start(null, "OWNER");
            Attempt active = active(connection, owner);
            while (active != null && expire(connection, active, now())) {
                active = active(connection, owner);
            }
            if (active != null) return new Start(active, null);

            ExamDAO.ExamAccess record = ExamDAO.find(connection, examId, true);
            LocalDateTime now = now();
            if (record == null || !record.exam().acceptsStartsAt(now)) return new Start(null, "SCHEDULE");
            Exam exam = record.exam();
            if (owner.guest() && (!exam.isAllowGuests() || !"PUBLIC".equals(exam.getAccessMode()))) {
                return new Start(null, "LOGIN");
            }
            if (!"PUBLIC".equals(exam.getAccessMode())
                    && (verifiedHash == null || !verifiedHash.equals(record.passwordHash()))) {
                return new Start(null, "PASSWORD");
            }
            int prior = used(connection, examId, owner);
            if (prior >= exam.getMaxAttempts()) return new Start(null, "LIMIT");

            List<Assigned> questions = assign(connection, exam);
            if (questions.isEmpty()) return new Start(null, "QUESTIONS");
            Attempt result = insert(connection, exam, owner, prior + 1, now());
            writeQuestions(connection, result.getId(), questions);
            if (owner.guest()) extendGuest(connection, owner.id(), result.getDeadlineAt());
            return new Start(result, null);
        });
    }

    private static boolean lockOwner(Connection connection, ExamParticipant owner) throws SQLException {
        String sql = owner.guest()
                ? "SELECT id FROM guest_sessions WHERE id=? AND expires_at>UTC_TIMESTAMP(6) FOR UPDATE"
                : "SELECT id FROM users WHERE id=? AND role='STUDENT' AND status='ACTIVE' FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, owner.id());
            try (ResultSet row = statement.executeQuery()) {
                return row.next();
            }
        }
    }

    private static void extendGuest(Connection connection, BigInteger id, LocalDateTime deadline) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE guest_sessions SET expires_at=GREATEST(expires_at,?) WHERE id=?")) {
            statement.setString(1, SQL_TIME.format(deadline.plusDays(GUEST_DAYS)));
            BankSql.id(statement, 2, id);
            statement.executeUpdate();
        }
    }

    public int used(BigInteger examId, ExamParticipant owner) throws SQLException {
        if (owner == null) return 0;
        try (Connection connection = BankSql.open()) {
            return used(connection, examId, owner);
        }
    }

    private static int used(Connection connection, BigInteger examId, ExamParticipant owner) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COALESCE(MAX(attempt_no),0) FROM attempts WHERE exam_id=? AND " + ownerField(owner) + "=?")) {
            BankSql.id(statement, 1, examId);
            BankSql.id(statement, 2, owner.id());
            try (ResultSet row = statement.executeQuery()) {
                row.next();
                return row.getInt(1);
            }
        }
    }

    private static List<Assigned> assign(Connection connection, Exam exam) throws SQLException {
        boolean shared = "SHARED".equals(exam.getDrawScope());
        String sql = "SELECT question_id, question_version_id FROM exam_question_pool WHERE exam_id=? "
                + (shared ? "ORDER BY display_order" : "ORDER BY display_order IS NULL, RAND() LIMIT ?");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, exam.getId());
            int count = shared ? 0 : questionCount(connection, exam.getTestVersionId());
            if (!shared) {
                if (count < 1) return List.of();
                statement.setInt(2, count);
            }
            List<Assigned> questions = new ArrayList<>();
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    questions.add(new Assigned(BankSql.id(row, "question_id"), BankSql.id(row, "question_version_id")));
                }
            }
            if (!shared) {
                if (questions.size() != count) return List.of();
                Collections.shuffle(questions);
            }
            return questions;
        }
    }

    private static int questionCount(Connection connection, BigInteger sourceId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT question_count FROM test_selection_rules WHERE test_version_id=?")) {
            BankSql.id(statement, 1, sourceId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? row.getInt(1) : 0;
            }
        }
    }

    private static Attempt insert(Connection connection, Exam exam, ExamParticipant owner, int number, LocalDateTime now)
            throws SQLException {
        LocalDateTime deadline = now.plusMinutes(exam.getDurationMinutes());
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO attempts (exam_id,test_version_id,student_id,guest_session_id,attempt_no,started_at,deadline_at)"
                + " VALUES (?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            BankSql.id(statement, 1, exam.getId());
            BankSql.id(statement, 2, exam.getTestVersionId());
            BankSql.id(statement, 3, owner.guest() ? null : owner.id());
            BankSql.id(statement, 4, owner.guest() ? owner.id() : null);
            statement.setInt(5, number);
            statement.setString(6, SQL_TIME.format(now));
            statement.setString(7, SQL_TIME.format(deadline));
            BigInteger id = BankSql.insert(statement);
            return find(connection, id, false);
        }
    }

    private static void writeQuestions(Connection connection, BigInteger id, List<Assigned> questions) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO attempt_questions (attempt_id,question_id,question_version_id,display_order)"
                + " VALUES (?,?,?,?)")) {
            int position = 0;
            for (Assigned question : questions) {
                BankSql.id(statement, 1, id);
                BankSql.id(statement, 2, question.questionId());
                BankSql.id(statement, 3, question.versionId());
                statement.setInt(4, ++position);
                statement.addBatch();
                if (position % 250 == 0) statement.executeBatch();
            }
            statement.executeBatch();
        }
    }

    public Attempt owned(BigInteger id, ExamParticipant owner) throws SQLException {
        if (owner == null) return null;
        return transact(connection -> {
            Attempt attempt = find(connection, id, true);
            if (!belongs(attempt, owner)) return null;
            expire(connection, attempt, now());
            return attempt;
        });
    }

    public Save save(BigInteger id, ExamParticipant owner, int position, Set<BigInteger> previous, Set<BigInteger> next)
            throws SQLException {
        if (owner == null) return new Save("MISSING", 0);
        return transact(connection -> {
            Attempt attempt = find(connection, id, true);
            if (!belongs(attempt, owner)) return new Save("MISSING", 0);
            LocalDateTime now = now();
            if (expire(connection, attempt, now) || !ACTIVE.equals(attempt.getStatus())) return new Save("COMPLETE", 0);

            Set<BigInteger> current = new HashSet<>();
            Set<BigInteger> allowed = new HashSet<>();
            Assigned question = null;
            boolean multiple = false;
            try (PreparedStatement statement = questionStatement(connection, id, position)) {
                try (ResultSet row = statement.executeQuery()) {
                    while (row.next()) {
                        if (question == null) {
                            question = new Assigned(BankSql.id(row, "question_id"), BankSql.id(row, "question_version_id"));
                            multiple = "MULTIPLE_CHOICE".equals(row.getString("question_type"));
                        }
                        BigInteger option = BankSql.id(row, "option_id");
                        allowed.add(option);
                        if (row.getBoolean("selected")) current.add(option);
                    }
                }
            }
            if (question == null || !allowed.containsAll(next) || (!multiple && next.size() > 1)) return new Save("INVALID", 0);
            if (!current.equals(next)) {
                if (!current.equals(previous)) return new Save("CONFLICT", 0);
                replaceAnswers(connection, id, question, next, now);
            }
            return new Save("SAVED", progress(connection, id).answered());
        });
    }

    private static void replaceAnswers(Connection connection, BigInteger id, Assigned question, Set<BigInteger> next,
            LocalDateTime now) throws SQLException {
        try (PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM attempt_answers WHERE attempt_id=? AND question_id=?")) {
            BankSql.id(delete, 1, id);
            BankSql.id(delete, 2, question.questionId());
            delete.executeUpdate();
        }
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO attempt_answers (attempt_id,question_id,question_version_id,option_id,saved_at)"
                + " VALUES (?,?,?,?,?)")) {
            for (BigInteger choice : next) {
                BankSql.id(insert, 1, id);
                BankSql.id(insert, 2, question.questionId());
                BankSql.id(insert, 3, question.versionId());
                BankSql.id(insert, 4, choice);
                insert.setString(5, SQL_TIME.format(now));
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    public Attempt submit(BigInteger id, ExamParticipant owner) throws SQLException {
        if (owner == null) return null;
        return transact(connection -> {
            Attempt attempt = find(connection, id, true);
            if (!belongs(attempt, owner)) return null;
            LocalDateTime now = now();
            if (!expire(connection, attempt, now) && ACTIVE.equals(attempt.getStatus())) {
                finish(connection, attempt, now.isBefore(attempt.getStartedAt()) ? attempt.getStartedAt() : now, "SUBMITTED");
            }
            return attempt;
        });
    }

    private static boolean expire(Connection connection, Attempt attempt, LocalDateTime now) throws SQLException {
        if (!ACTIVE.equals(attempt.getStatus()) || now.isBefore(attempt.getDeadlineAt())) return false;
        finish(connection, attempt, attempt.getDeadlineAt(), "EXPIRED");
        return true;
    }

    private static void finish(Connection connection, Attempt attempt, LocalDateTime finished, String status)
            throws SQLException {
        String sql = "SELECT COUNT(*) AS total, COALESCE(SUM(correct),0) AS correct FROM ("
                + " SELECT CASE WHEN SUM(o.is_correct=1)>0"
                + " AND SUM(o.is_correct=1 AND a.option_id IS NOT NULL)=SUM(o.is_correct=1)"
                + " AND SUM(o.is_correct=0 AND a.option_id IS NOT NULL)=0 THEN 1 ELSE 0 END AS correct"
                + " FROM attempt_questions q LEFT JOIN answer_options o ON o.question_version_id=q.question_version_id"
                + " LEFT JOIN attempt_answers a ON a.attempt_id=q.attempt_id AND a.question_id=q.question_id AND a.option_id=o.id"
                + " WHERE q.attempt_id=? GROUP BY q.question_id) scored";
        int correct;
        BigDecimal score;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, attempt.getId());
            try (ResultSet row = statement.executeQuery()) {
                row.next();
                int total = row.getInt("total");
                correct = row.getInt("correct");
                score = total == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(10L * correct)
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
            }
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE attempts SET status=?, finished_at=CASE WHEN ?='EXPIRED' THEN deadline_at"
                + " ELSE GREATEST(started_at, CAST(? AS DATETIME(6))) END, correct_count=?, score=? WHERE id=?")) {
            statement.setString(1, status);
            statement.setString(2, status);
            statement.setString(3, SQL_TIME.format(finished));
            statement.setInt(4, correct);
            statement.setBigDecimal(5, score);
            BankSql.id(statement, 6, attempt.getId());
            statement.executeUpdate();
        }
        attempt.setStatus(status);
        attempt.setFinishedAt(finished);
        attempt.setCorrectCount(correct);
        attempt.setScore(score);
    }

    public Progress progress(BigInteger id) throws SQLException {
        try (Connection connection = BankSql.open()) {
            return progress(connection, id);
        }
    }

    private static Progress progress(Connection connection, BigInteger id) throws SQLException {
        String sql = "SELECT COUNT(*) AS total, COALESCE(SUM(EXISTS(SELECT 1 FROM attempt_answers a"
                + " WHERE a.attempt_id=q.attempt_id AND a.question_id=q.question_id)),0) AS answered"
                + " FROM attempt_questions q WHERE q.attempt_id=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, id);
            try (ResultSet row = statement.executeQuery()) {
                row.next();
                return new Progress(row.getInt("total"), row.getInt("answered"));
            }
        }
    }

    public List<Position> positions(BigInteger id, int first, int last) throws SQLException {
        String sql = "SELECT display_order, EXISTS(SELECT 1 FROM attempt_answers a WHERE a.attempt_id=q.attempt_id"
                + " AND a.question_id=q.question_id) AS answered FROM attempt_questions q"
                + " WHERE attempt_id=? AND display_order BETWEEN ? AND ? ORDER BY display_order";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, id);
            statement.setInt(2, first);
            statement.setInt(3, last);
            List<Position> positions = new ArrayList<>();
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) positions.add(new Position(row.getInt("display_order"), row.getBoolean("answered")));
            }
            return positions;
        }
    }

    public Question question(BigInteger id, int position) throws SQLException {
        try (Connection connection = BankSql.open(); PreparedStatement statement = questionStatement(connection, id, position)) {
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return null;
                String content = row.getString("content");
                boolean multiple = "MULTIPLE_CHOICE".equals(row.getString("question_type"));
                List<Option> options = new ArrayList<>();
                do {
                    options.add(new Option(BankSql.id(row, "option_id"), row.getString("option_content"), row.getBoolean("selected")));
                } while (row.next());
                return new Question(content, multiple, options);
            }
        }
    }

    private static PreparedStatement questionStatement(Connection connection, BigInteger id, int position) throws SQLException {
        String sql = "SELECT q.question_id,q.question_version_id,v.content,v.question_type,"
                + " o.id AS option_id,o.content AS option_content,a.option_id IS NOT NULL AS selected"
                + " FROM attempt_questions q JOIN question_versions v ON v.id=q.question_version_id"
                + " JOIN answer_options o ON o.question_version_id=v.id"
                + " LEFT JOIN attempt_answers a ON a.attempt_id=q.attempt_id AND a.question_id=q.question_id AND a.option_id=o.id"
                + " WHERE q.attempt_id=? AND q.display_order=? ORDER BY o.display_order";
        PreparedStatement statement = connection.prepareStatement(sql);
        BankSql.id(statement, 1, id);
        statement.setInt(2, position);
        return statement;
    }

    public List<History> history(ExamParticipant owner, int limit, int offset) throws SQLException {
        String sql = "SELECT a.*,e.title FROM attempts a JOIN exams e ON e.id=a.exam_id WHERE "
                + "a." + ownerField(owner) + "=? ORDER BY a.id DESC LIMIT ? OFFSET ?";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, owner.id());
            statement.setInt(2, limit);
            statement.setInt(3, offset);
            List<History> history = new ArrayList<>();
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) history.add(new History(read(row), row.getString("title")));
            }
            return history;
        }
    }

    public BigInteger latestCompleted(BigInteger examId, ExamParticipant owner) throws SQLException {
        if (owner == null) return null;
        String sql = "SELECT id FROM attempts WHERE exam_id=? AND " + ownerField(owner)
                + "=? AND status<>'IN_PROGRESS' ORDER BY attempt_no DESC LIMIT 1";
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, examId);
            BankSql.id(statement, 2, owner.id());
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? BankSql.id(row, "id") : null;
            }
        }
    }

    public void expireDue() throws SQLException {
        String sql = "SELECT id FROM attempts WHERE status='IN_PROGRESS' AND deadline_at<=UTC_TIMESTAMP(6)"
                + " ORDER BY deadline_at LIMIT 100";
        for (BigInteger id : ids(sql)) {
            transact(connection -> {
                Attempt attempt = find(connection, id, true);
                if (attempt != null) expire(connection, attempt, now());
                return null;
            });
        }
    }

    public void purgeExpiredGuests() throws SQLException {
        String sql = "SELECT id FROM guest_sessions g WHERE expires_at<=UTC_TIMESTAMP(6)"
                + " AND NOT EXISTS (SELECT 1 FROM attempts a WHERE a.guest_session_id=g.id AND a.status='IN_PROGRESS')"
                + " ORDER BY expires_at LIMIT 25";
        for (BigInteger id : ids(sql)) transact(connection -> {
            if (!lockExpiredGuest(connection, id)) return null;
            String totals = "INSERT INTO exam_guest_totals (exam_id,finished_count,expired_count,score_sum)"
                    + " SELECT exam_id, COUNT(*), SUM(status='EXPIRED'), SUM(score) FROM attempts"
                    + " WHERE guest_session_id=? GROUP BY exam_id ORDER BY exam_id"
                    + " ON DUPLICATE KEY UPDATE finished_count=finished_count+VALUES(finished_count),"
                    + " expired_count=expired_count+VALUES(expired_count),score_sum=score_sum+VALUES(score_sum)";
            run(connection, totals, id);
            run(connection, "DELETE d FROM attempt_answers d JOIN attempts a ON a.id=d.attempt_id WHERE a.guest_session_id=?", id);
            run(connection, "DELETE q FROM attempt_questions q JOIN attempts a ON a.id=q.attempt_id WHERE a.guest_session_id=?", id);
            run(connection, "DELETE FROM attempts WHERE guest_session_id=?", id);
            run(connection, "DELETE FROM guest_sessions WHERE id=?", id);
            return null;
        });
    }

    private static boolean lockExpiredGuest(Connection connection, BigInteger id) throws SQLException {
        String sql = "SELECT id FROM guest_sessions g WHERE id=? AND expires_at<=UTC_TIMESTAMP(6)"
                + " AND NOT EXISTS (SELECT 1 FROM attempts a WHERE a.guest_session_id=g.id AND a.status='IN_PROGRESS') FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next();
            }
        }
    }

    private static void run(Connection connection, String sql, BigInteger id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, id);
            statement.executeUpdate();
        }
    }

    private static List<BigInteger> ids(String sql) throws SQLException {
        try (Connection connection = BankSql.open(); PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            List<BigInteger> ids = new ArrayList<>();
            while (row.next()) ids.add(BankSql.id(row, "id"));
            return ids;
        }
    }

    private static boolean belongs(Attempt attempt, ExamParticipant owner) {
        return attempt != null && Objects.equals(owner.id(), owner.guest() ? attempt.getGuestSessionId() : attempt.getStudentId());
    }

    private static String ownerField(ExamParticipant owner) {
        return owner.guest() ? "guest_session_id" : "student_id";
    }

    private static Attempt find(Connection connection, BigInteger id, boolean lock) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM attempts WHERE id=?" + (lock ? " FOR UPDATE" : ""))) {
            BankSql.id(statement, 1, id);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? read(row) : null;
            }
        }
    }

    static Attempt read(ResultSet row) throws SQLException {
        Attempt attempt = new Attempt();
        attempt.setId(BankSql.id(row, "id"));
        attempt.setExamId(BankSql.id(row, "exam_id"));
        attempt.setTestVersionId(BankSql.id(row, "test_version_id"));
        attempt.setStudentId(BankSql.id(row, "student_id"));
        attempt.setGuestSessionId(BankSql.id(row, "guest_session_id"));
        attempt.setAttemptNo(row.getInt("attempt_no"));
        attempt.setStartedAt(row.getObject("started_at", LocalDateTime.class));
        attempt.setDeadlineAt(row.getObject("deadline_at", LocalDateTime.class));
        attempt.setFinishedAt(row.getObject("finished_at", LocalDateTime.class));
        attempt.setStatus(row.getString("status"));
        attempt.setCorrectCount(row.getObject("correct_count", Integer.class));
        attempt.setScore(row.getBigDecimal("score"));
        return attempt;
    }
}
