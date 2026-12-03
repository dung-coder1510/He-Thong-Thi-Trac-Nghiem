package model.BO;

import java.sql.SQLException;
import java.util.List;

import model.BEAN.DanhSachSinhVien;
import model.BEAN.LopHocPhan;
import model.BEAN.User;
import model.DAO.LopHocPhanDAO;
import model.DAO.UserDAO;

public class LopHocPhanBO {

    private final LopHocPhanDAO dao = new LopHocPhanDAO();
    private final UserDAO userDAO = new UserDAO();

    public List<LopHocPhan> searchPublic(Long khoaHocId, Long hocKyId, Long khoaId, Long hocPhanId, String keyword)
            throws SQLException {
        return dao.search(khoaHocId, hocKyId, khoaId, hocPhanId, keyword, true);
    }

    public List<LopHocPhan> searchAll(Long khoaHocId, Long hocKyId, Long khoaId, Long hocPhanId, String keyword)
            throws SQLException {
        return dao.search(khoaHocId, hocKyId, khoaId, hocPhanId, keyword, false);
    }

    public List<LopHocPhan> listByGiaoVien(long giaoVienId) throws SQLException {
        return dao.findByGiaoVien(giaoVienId);
    }

    public List<LopHocPhan> listBySinhVien(long sinhVienId) throws SQLException {
        return dao.findBySinhVien(sinhVienId);
    }

    public LopHocPhan findByMaHocPhan(String maHocPhan) throws SQLException {
        if (maHocPhan == null || maHocPhan.isBlank()) return null;
        return dao.findByMaHocPhan(maHocPhan.trim());
    }

    public LopHocPhan requireTeacherOwnsClass(String maHocPhan, long teacherId) throws SQLException {
        LopHocPhan lop = findByMaHocPhan(maHocPhan);
        if (lop == null || lop.getGiaoVienId() != teacherId) {
            throw new IllegalArgumentException("Bạn không có quyền truy cập lớp học phần này.");
        }
        return lop;
    }

    public LopHocPhan requireStudentInClass(String maHocPhan, long studentId) throws SQLException {
        LopHocPhan lop = findByMaHocPhan(maHocPhan);
        if (lop == null || !dao.isStudentEnrolled(lop.getMaHocPhan(), studentId)) {
            throw new IllegalArgumentException("Bạn không thuộc danh sách lớp học phần này.");
        }
        return lop;
    }

    public void createClass(String maHocPhan, String tenLopHocPhan, long hocPhanId,
                            long khoaHocId, long hocKyId, long khoaId, long giaoVienId) throws SQLException {
        LopHocPhan lop = new LopHocPhan();
        lop.setMaHocPhan(AuthBO.cleanRequired(maHocPhan, "Nhập mã lớp học phần (VD: 24.10)."));
        lop.setTenLopHocPhan(AuthBO.cleanRequired(tenLopHocPhan, "Nhập tên lớp học phần."));
        lop.setHocPhanId(hocPhanId);
        lop.setKhoaHocId(khoaHocId);
        lop.setHocKyId(hocKyId);
        lop.setKhoaId(khoaId);
        lop.setGiaoVienId(giaoVienId);
        lop.setTrangThai("OPEN");
        if (!dao.insert(lop)) {
            throw new IllegalArgumentException("Mã lớp học phần đã tồn tại hoặc tham chiếu học vụ không hợp lệ.");
        }
    }

    public void updateTrangThai(String maHocPhan, String trangThai) throws SQLException {
        if (!List.of("OPEN", "CLOSED", "ARCHIVED").contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái lớp không hợp lệ.");
        }
        dao.updateTrangThai(maHocPhan, trangThai);
    }

    public List<DanhSachSinhVien> getDanhSachSinhVien(String maHocPhan) throws SQLException {
        return dao.getDanhSachSinhVien(maHocPhan);
    }

    public void addSinhVienByKeyword(String maHocPhan, String keyword, long teacherId) throws SQLException {
        requireTeacherOwnsClass(maHocPhan, teacherId);
        String key = AuthBO.cleanRequired(keyword, "Nhập Username hoặc Mã số sinh viên.");
        User sv = userDAO.findByMaSoSinhVien(key);
        if (sv == null) {
            sv = userDAO.findByUsername(key.toLowerCase(java.util.Locale.ROOT));
        }
        if (sv == null || !"STUDENT".equalsIgnoreCase(sv.getVaiTro())) {
            throw new IllegalArgumentException("Không tìm thấy sinh viên với thông tin đã nhập.");
        }
        if (!dao.addSinhVien(maHocPhan, sv.getId(), teacherId)) {
            throw new IllegalArgumentException("Sinh viên này đã ở trong lớp.");
        }
    }

    public void removeSinhVien(String maHocPhan, long sinhVienId, long teacherId) throws SQLException {
        requireTeacherOwnsClass(maHocPhan, teacherId);
        dao.removeSinhVien(maHocPhan, sinhVienId);
    }
}
