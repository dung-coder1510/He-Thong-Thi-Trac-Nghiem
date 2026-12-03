package model.BO;

import java.sql.SQLException;
import java.util.Locale;

import model.BEAN.User;
import model.DAO.UserDAO;

public class AuthBO {

    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDAO.findByUsername(username.trim().toLowerCase(Locale.ROOT));
        if (user == null || !"ACTIVE".equalsIgnoreCase(user.getTrangThai())) {
            return null;
        }
        if (!PasswordHasher.matches(password, user.getPasswordHash())) {
            return null;
        }
        user.setPasswordHash(null);
        return user;
    }

    public User findActiveById(long id) throws SQLException {
        User user = userDAO.findById(id);
        if (user == null || !"ACTIVE".equalsIgnoreCase(user.getTrangThai())) {
            return null;
        }
        user.setPasswordHash(null);
        return user;
    }

    public void registerStudent(String hoTen, String maSoSinhVien, String email,
                                String username, String password, String confirmPassword) throws SQLException {
        String cleanHoTen = cleanRequired(hoTen, "Họ tên không được để trống.");
        String cleanUsername = cleanUsername(username);
        if (password == null || password.isBlank() || password.length() > 128) {
            throw new IllegalArgumentException("Mật khẩu phải có từ 1 đến 128 ký tự.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        User u = new User();
        u.setUsername(cleanUsername);
        u.setPasswordHash(PasswordHasher.hash(password));
        u.setHoTen(cleanHoTen);
        u.setMaSoSinhVien(cleanOptional(maSoSinhVien, 30));
        u.setEmail(cleanOptional(email, 150));
        u.setVaiTro("STUDENT");
        u.setTrangThai("ACTIVE");

        if (userDAO.insert(u) == null) {
            throw new IllegalArgumentException("Username hoặc Mã số sinh viên đã tồn tại.");
        }
    }

    static String cleanUsername(String username) {
        String val = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (!val.matches("[a-z0-9._-]{3,50}")) {
            throw new IllegalArgumentException("Tên đăng nhập gồm 3–50 ký tự (chữ, số, '.', '_', '-').");
        }
        return val;
    }

    static String cleanRequired(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    static String cleanOptional(String value, int maxLen) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLen) {
            throw new IllegalArgumentException("Dữ liệu vượt quá " + maxLen + " ký tự.");
        }
        return trimmed;
    }
}
