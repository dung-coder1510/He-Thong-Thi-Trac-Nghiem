
package model.bo;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.DateTimeException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import config.ExamTime;
import model.bean.Attempt;
import model.bean.BankTest;
import model.bean.Exam;
import model.bean.ExamParticipant;
import model.bo.BankBO.InputException;
import model.dao.AttemptDAO;
import model.dao.ExamDAO;
import model.dao.ExamStatsDAO;

public final class ExamBO {
    public static final int PAGE_SIZE = 25;
    public static final int QUESTION_BLOCK = 25;
    public static final int MAX_DURATION = 65_535;

    private static final LoginThrottle PASSWORD_ATTEMPTS = new LoginThrottle();
    private final ExamDAO exams = new ExamDAO();
    private final AttemptDAO attempts = new AttemptDAO();
    private final ExamStatsDAO statistics = new ExamStatsDAO();
    private final BankBO bank = new BankBO();

    public record Form(String title, String description, String source, String mode, boolean guests,
            String opens, String closes, String duration, String maxAttempts, String password) {}

    public List<Exam> list(boolean admin, boolean guest, boolean archived, String search, int page) throws SQLException {
        return exams.list(admin, guest, archived, clean(search), PAGE_SIZE + 1, offset(page));
    }

    public Exam adminExam(BigInteger id) throws SQLException {
        ExamDAO.ExamAccess access = exams.find(id);
        return access == null ? null : access.exam();
    }

    public boolean hasPassword(BigInteger id) throws SQLException {
        ExamDAO.ExamAccess access = exams.find(id);
        return access != null && access.passwordHash() != null;
    }

    public List<BankTest> sources() throws SQLException {
        return bank.templates().stream().filter(ExamBO::usable).toList();
    }

    public BankTest source(BigInteger id) throws SQLException {
        return id == null ? null : bank.test(id);
    }

    public BigInteger save(BigInteger id, Form form, BigInteger admin, boolean publish)
            throws SQLException, InputException {
        ExamDAO.ExamAccess previous = id == null ? null : exams.find(id);
        if (id != null && (previous == null || !List.of("DRAFT", "PUBLISHED").contains(previous.exam().getStatus()))) {
            throw new InputException("Bài thi đã đóng hoặc đã được lưu trữ. Hãy mở danh sách để kiểm tra trạng thái.");
        }
        Exam exam = new Exam();
        exam.setId(id);
        exam.setCreatedBy(admin);
        exam.setCode("BT-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(java.util.Locale.ROOT));
        exam.setTitle(field(form.title(), 200, "Tên bài thi"));
        if (exam.getTitle().isBlank()) throw new InputException("Nhập tên bài thi.");
        exam.setDescription(field(form.description(), 16_000, "Mô tả"));
        if (!List.of("PUBLIC", "RESTRICTED").contains(clean(form.mode()))) {
            throw new InputException("Chọn chế độ truy cập bài thi.");
        }
        exam.setAccessMode(form.mode());
        if (form.guests() && !"PUBLIC".equals(form.mode())) {
            throw new InputException("Chỉ bài thi công khai mới có thể cho khách làm bài.");
        }
        exam.setAllowGuests(form.guests());
        if (previous != null) exam.setStatus(previous.exam().getStatus());
        boolean launched = "PUBLISHED".equals(exam.getStatus());
        BigInteger version = launched ? previous.exam().getTestVersionId() : BankBO.id(form.source());
        BankTest source = launched ? null : source(version);
        if (!launched && !usable(source)) throw new InputException("Chọn một đề đang sẵn sàng trong Ngân hàng đề.");
        exam.setTestVersionId(version);
        exam.setDrawScope(launched ? previous.exam().getDrawScope()
                : "RANDOM".equals(source.getVersion().getSelectionMode()) ? "PER_ATTEMPT" : "SHARED");

        int duration = positive(form.duration(), "Thời lượng", MAX_DURATION);
        LocalDateTime minimum = ExamTime.currentMinute();
        LocalDateTime savedOpen = launched ? previous.exam().getOpensAt() : null;
        LocalDateTime savedClose = launched ? previous.exam().getClosesAt() : null;
        LocalDateTime opens = date(form.opens());
        if (opens == null && savedOpen != null && savedOpen.isBefore(minimum)) opens = savedOpen;
        if (opens != null && opens.isBefore(minimum) && !opens.equals(savedOpen)) {
            throw new InputException("Giờ mở phải từ phút hiện tại trở đi.");
        }

        LocalDateTime closes = date(form.closes());
        if (closes == null && opens != null) {
            closes = opens.equals(savedOpen) && savedClose != null && savedClose.isBefore(minimum)
                    ? savedClose : opens.plusMinutes(duration);
        }
        if (closes != null && closes.getYear() > 9999) throw new InputException("Giờ ngừng nhận lượt mới không hợp lệ.");
        if (closes != null && !closes.equals(savedClose) && !closes.isAfter(AttemptDAO.now())) {
            throw new InputException("Giờ ngừng nhận lượt mới phải ở tương lai.");
        }
        if (publish || launched) {
            if (opens == null || closes == null) throw new InputException("Nhập giờ mở và giờ ngừng nhận lượt mới.");
        }
        if (closes != null && (opens == null || !closes.isAfter(opens))) {
            throw new InputException("Giờ ngừng nhận lượt mới phải sau giờ mở bài thi.");
        }
        exam.setOpensAt(opens);
        exam.setClosesAt(closes);
        exam.setDurationMinutes(duration);
        exam.setMaxAttempts(positive(form.maxAttempts(), "Số lượt tối đa", 65_535));

        String hash = null;
        if ("RESTRICTED".equals(form.mode())) {
            if (form.password() != null && !form.password().isEmpty()) {
                String password = password(form.password());
                if (password == null) throw new InputException("Nhập mật khẩu bài thi có từ 1 đến 128 ký tự và có nội dung.");
                hash = PasswordHasher.hash(password);
            } else if (previous == null || previous.passwordHash() == null) {
                throw new InputException("Nhập mật khẩu để sinh viên có thể vào bài thi.");
            }
        }
        ExamDAO.Saved saved = exams.save(exam, source, hash, publish);
        if (saved.rejection() == ExamDAO.Rejection.POOL) {
            throw new InputException("Đề nguồn hiện thiếu câu đủ điều kiện. Hãy kiểm tra Ngân hàng đề hoặc đổi đề nguồn.");
        }
        if (saved.id() == null) throw new InputException("Bài thi vừa thay đổi. Hãy mở lại biểu mẫu rồi thử lại.");
        return saved.id();
    }

    public boolean changeStatus(BigInteger id, boolean archive) throws SQLException {
        return exams.changeStatus(id, archive);
    }

    public Exam visibleExam(BigInteger id) throws SQLException {
        ExamDAO.ExamAccess access = exams.find(id);
        if (access == null || !"PUBLISHED".equals(access.exam().getStatus())) return null;
        if ("PUBLIC".equals(access.exam().getAccessMode())) return access.exam();
        return access.passwordHash() != null ? access.exam() : null;
    }

    public boolean canStart(Exam exam) {
        return exam != null && exam.acceptsStartsAt(AttemptDAO.now());
    }

    public BigInteger guest(String token, boolean create) throws SQLException {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) return null;
        try {
            return attempts.guest(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII)), create);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public Attempt active(ExamParticipant owner) throws SQLException { return attempts.active(owner); }

    public Attempt start(BigInteger examId, ExamParticipant owner, String supplied)
            throws SQLException, InputException {
        Attempt active = attempts.active(owner);
        if (active != null) return active;

        ExamDAO.ExamAccess access = exams.find(examId);
        if (access == null || !canStart(access.exam())) throw new InputException("Bài thi hiện chưa mở hoặc đã ngừng nhận lượt mới.");
        String verified = null;
        if ("RESTRICTED".equals(access.exam().getAccessMode())) {
            if (owner.guest() || access.passwordHash() == null) throw new InputException("Hãy đăng nhập bằng tài khoản sinh viên để vào bài này.");
            String password = password(supplied);
            if (password == null) throw new InputException("Nhập mật khẩu bài thi.");
            String key = owner.id().toString();
            if (!PASSWORD_ATTEMPTS.allowUsernameOnly(key)) {
                throw new InputException("Bạn đã nhập mật khẩu quá nhiều lần. Hãy thử lại sau ít phút.");
            }
            if (!PasswordHasher.matches(password, access.passwordHash())) throw new InputException("Mật khẩu bài thi chưa đúng.");
            PASSWORD_ATTEMPTS.clearUsername(key);
            verified = access.passwordHash();
        }
        AttemptDAO.Start started = attempts.start(examId, owner, verified);
        if (started.attempt() != null) return started.attempt();
        throw new InputException(switch (started.rejection()) {
            case "LIMIT" -> "Bạn đã dùng hết số lượt làm của bài thi này.";
            case "SCHEDULE" -> "Bài thi hiện chưa mở hoặc đã ngừng nhận lượt mới.";
            case "PASSWORD" -> "Mật khẩu bài thi vừa thay đổi. Hãy nhập lại mật khẩu hiện tại.";
            case "QUESTIONS" -> "Không thể lấy đủ câu hỏi. Hãy báo cho người quản lý bài thi.";
            case "LOGIN" -> "Bài này yêu cầu đăng nhập bằng tài khoản sinh viên.";
            default -> "Phiên làm bài đã kết thúc. Hãy mở lại danh sách bài thi.";
        });
    }

    public int used(BigInteger examId, ExamParticipant owner) throws SQLException { return attempts.used(examId, owner); }
    public BigInteger latestCompleted(BigInteger examId, ExamParticipant owner) throws SQLException {
        return attempts.latestCompleted(examId, owner);
    }
    public Attempt owned(BigInteger id, ExamParticipant owner) throws SQLException { return attempts.owned(id, owner); }

    public AttemptDAO.Save saveAnswer(BigInteger id, ExamParticipant owner, int position, String[] previous, String[] next)
            throws SQLException, InputException {
        return attempts.save(id, owner, position, optionIds(previous), optionIds(next));
    }

    public Attempt submit(BigInteger id, ExamParticipant owner) throws SQLException { return attempts.submit(id, owner); }
    public AttemptDAO.Progress progress(BigInteger id) throws SQLException { return attempts.progress(id); }
    public AttemptDAO.Question question(BigInteger id, int position) throws SQLException { return attempts.question(id, position); }
    public List<AttemptDAO.Position> positions(BigInteger id, int first, int last) throws SQLException {
        return attempts.positions(id, first, last);
    }

    public List<AttemptDAO.History> history(ExamParticipant owner, int page) throws SQLException {
        return attempts.history(owner, PAGE_SIZE + 1, offset(page));
    }

    public ExamStatsDAO.Totals totals(BigInteger exam) throws SQLException { return statistics.totals(exam); }
    public List<ExamStatsDAO.Student> students(BigInteger exam, String search, int page) throws SQLException {
        return statistics.students(exam, clean(search), PAGE_SIZE + 1, offset(page));
    }
    public List<Attempt> studentAttempts(BigInteger exam, BigInteger student, int page) throws SQLException {
        return statistics.studentAttempts(exam, student, PAGE_SIZE + 1, offset(page));
    }

    public void expireDue() throws SQLException { attempts.expireDue(); }
    public void purgeExpiredGuests() throws SQLException { attempts.purgeExpiredGuests(); }

    public static int page(String value) throws InputException {
        return clean(value).isEmpty() ? 1 : positive(value, "Trang", 1_000_000);
    }

    public static int position(String value) throws InputException {
        return clean(value).isEmpty() ? 1 : positive(value, "Số câu", 65_535);
    }

    private static int offset(int page) { return (page - 1) * PAGE_SIZE; }

    private static Set<BigInteger> optionIds(String[] values) throws InputException {
        Set<BigInteger> ids = new HashSet<>();
        if (values != null) {
            for (String value : values) {
                BigInteger id = BankBO.id(value);
                if (id == null) throw new InputException("Phương án không hợp lệ.");
                ids.add(id);
            }
        }
        return ids;
    }

    private static boolean usable(BankTest source) {
        return source != null && "READY".equals(source.getVersion().getStatus())
                && ("FIXED".equals(source.getVersion().getSelectionMode()) || source.getRule() != null);
    }

    private static String password(String value) {
        if (value == null || value.isBlank() || value.length() > 256) return null;
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFC);
        return normalized.codePointCount(0, normalized.length()) <= 128 ? normalized : null;
    }

    private static String clean(String value) { return value == null ? "" : value.strip(); }

    private static String field(String input, int limit, String label) throws InputException {
        String value = clean(input);
        if (value.codePointCount(0, value.length()) > limit) throw new InputException(label + " quá dài.");
        return value;
    }

    private static int positive(String input, String label, int limit) throws InputException {
        String value = clean(input);
        if (value.matches("[0-9]{1,7}")) {
            int number = Integer.parseInt(value);
            if (number > 0 && number <= limit) return number;
        }
        throw new InputException(label + " cần nằm trong khoảng từ 1 đến " + limit + ".");
    }

    private static LocalDateTime date(String value) throws InputException {
        if (clean(value).isEmpty()) return null;
        try {
            LocalDateTime time = ExamTime.fromLocalInput(value);
            if (time.getYear() >= 1000 && time.getYear() <= 9999) return time;
        } catch (DateTimeException ignored) {
            // The submitted value is shown again for correction.
        }
        throw new InputException("Ngày giờ bài thi không hợp lệ.");
    }
}
