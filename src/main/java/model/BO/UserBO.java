package model.BO;

import java.sql.SQLException;
import java.util.List;

import model.BEAN.User;
import model.DAO.LopHocPhanDAO;
import model.DAO.UserDAO;

public class UserBO {

    private final UserDAO userDAO = new UserDAO();
    private final LopHocPhanDAO lopDAO = new LopHocPhanDAO();

    public List<User> search(String keyword, String vaiTro) throws SQLException {
        return userDAO.search(keyword, vaiTro);
    }

    public List<User> findTeachers() throws SQLException {
        return userDAO.findByRole("TEACHER");
    }

    public User findById(long id) throws SQLException {
        return userDAO.findById(id);
    }

    public long createUser(String username, String password, String hoTen, String maSoSinhVien,
                           String email, String vaiTro, long nguoiTao) throws SQLException {
        String cleanUser = AuthBO.cleanUsername(username);
        String cleanName = AuthBO.cleanRequired(hoTen, "Họ tên không được để trống.");
        if (password == null || password.isBlank() || password.length() > 128) {
            throw new IllegalArgumentException("Mật khẩu phải từ 1 đến 128 ký tự.");
        }
        if (!List.of("ADMIN", "TEACHER", "STUDENT").contains(vaiTro)) {
            throw new IllegalArgumentException("Vai trò không hợp lệ.");
        }

        User u = new User();
        u.setUsername(cleanUser);
        u.setPasswordHash(PasswordHasher.hash(password));
        u.setHoTen(cleanName);
        u.setMaSoSinhVien("STUDENT".equals(vaiTro) ? AuthBO.cleanOptional(maSoSinhVien, 30) : null);
        u.setEmail(AuthBO.cleanOptional(email, 150));
        u.setVaiTro(vaiTro);
        u.setTrangThai("ACTIVE");
        u.setNguoiTao(nguoiTao);

        Long id = userDAO.insert(u);
        if (id == null) {
            throw new IllegalArgumentException("Username hoặc Mã số sinh viên đã tồn tại.");
        }
        return id;
    }

    public void createStudentAndEnroll(String maHocPhan, String username, String password,
                                       String hoTen, String maSoSinhVien, String email, long teacherId)
            throws SQLException {
        long svId = createUser(username, password, hoTen, maSoSinhVien, email, "STUDENT", teacherId);
        if (!lopDAO.addSinhVien(maHocPhan, svId, teacherId)) {
            throw new IllegalArgumentException("Sinh viên đã có trong lớp học phần.");
        }
    }

    public void updateUser(long id, String hoTen, String maSoSinhVien, String email,
                           String vaiTro, String trangThai, String newPassword) throws SQLException {
        User existing = userDAO.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        }
        existing.setHoTen(AuthBO.cleanRequired(hoTen, "Họ tên không được để trống."));
        if (!List.of("ADMIN", "TEACHER", "STUDENT").contains(vaiTro)) {
            throw new IllegalArgumentException("Vai trò không hợp lệ.");
        }
        if (!List.of("ACTIVE", "LOCKED").contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ.");
        }
        existing.setVaiTro(vaiTro);
        existing.setTrangThai(trangThai);
        existing.setMaSoSinhVien("STUDENT".equals(vaiTro) ? AuthBO.cleanOptional(maSoSinhVien, 30) : null);
        existing.setEmail(AuthBO.cleanOptional(email, 150));

        if (!userDAO.update(existing)) {
            throw new IllegalArgumentException("Không thể cập nhật tài khoản (có thể trùng Mã số sinh viên).");
        }
        if (newPassword != null && !newPassword.isBlank()) {
            userDAO.updatePassword(id, PasswordHasher.hash(newPassword));
        }
    }

    public void toggleStatus(long id, long currentAdminId) throws SQLException {
        if (id == currentAdminId) {
            throw new IllegalArgumentException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        userDAO.toggleStatus(id);
    }
}
