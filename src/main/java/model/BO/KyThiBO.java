package model.BO;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import model.BEAN.BoCauHoiKyThi;
import model.BEAN.CauHoi;
import model.BEAN.KyThi;
import model.BEAN.LopHocPhan;
import model.BEAN.MauDeThi;
import model.DAO.KyThiDAO;
import model.DAO.ThongKeDAO;

public class KyThiBO {

    private final KyThiDAO kyThiDAO = new KyThiDAO();
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final MauDeThiBO mauDeBO = new MauDeThiBO();
    private final ThongKeDAO thongKeDAO = new ThongKeDAO();

    public List<KyThi> listByGiaoVien(long teacherId, String maHocPhan, String keyword) throws SQLException {
        return kyThiDAO.findByGiaoVien(teacherId, maHocPhan, keyword);
    }

    public List<KyThi> listByLopForStudent(String maHocPhan, long studentId) throws SQLException {
        lopBO.requireStudentInClass(maHocPhan, studentId);
        return kyThiDAO.findByLopForStudent(maHocPhan, studentId);
    }

    public List<KyThi> listAllForStudent(long studentId) throws SQLException {
        return kyThiDAO.findAllForStudent(studentId);
    }

    public KyThi findById(long id) throws SQLException {
        return kyThiDAO.findById(id);
    }

    public KyThi requireTeacherOwnsExam(long kyThiId, long teacherId) throws SQLException {
        KyThi kt = kyThiDAO.findById(kyThiId);
        if (kt == null) {
            throw new IllegalArgumentException("Không tìm thấy kỳ thi.");
        }
        lopBO.requireTeacherOwnsClass(kt.getMaHocPhan(), teacherId);
        return kt;
    }

    public long save(Long id, String maHocPhan, long mauDeThiId, String tieuDe, String moTa,
                     String phamViRutDe, boolean tronCauHoi, boolean tronDapAn,
                     String thoiGianMo, String thoiGianDong, int thoiLuongPhut, int soLuotToiDa,
                     String matKhau, String chinhSachXemDapAn, long teacherId, boolean publishNow)
            throws SQLException {
        LopHocPhan lop = lopBO.requireTeacherOwnsClass(maHocPhan, teacherId);
        MauDeThi mauDe = mauDeBO.findById(mauDeThiId);
        if (mauDe == null || mauDe.getNgayLuuTru() != null || mauDe.getHocPhanId() != lop.getHocPhanId()) {
            throw new IllegalArgumentException("Mẫu đề không hợp lệ hoặc không thuộc học phần của lớp.");
        }

        String cleanTitle = AuthBO.cleanRequired(tieuDe, "Nhập tiêu đề kỳ thi.");
        if (!List.of("PER_ATTEMPT", "SHARED").contains(phamViRutDe)) {
            phamViRutDe = "PER_ATTEMPT";
        }
        if (!List.of("SCORE_ONLY", "AFTER_SUBMIT", "AFTER_CLOSE").contains(chinhSachXemDapAn)) {
            chinhSachXemDapAn = "SCORE_ONLY";
        }
        if (thoiLuongPhut < 1 || thoiLuongPhut > 600) {
            throw new IllegalArgumentException("Thời lượng làm bài phải từ 1 đến 600 phút.");
        }
        if (soLuotToiDa < 1 || soLuotToiDa > 100) {
            throw new IllegalArgumentException("Số lượt thi tối đa phải từ 1 đến 100.");
        }

        LocalDateTime mo = parseDateTime(thoiGianMo);
        LocalDateTime dong = parseDateTime(thoiGianDong);
        if (mo != null && dong != null && !dong.isAfter(mo)) {
            throw new IllegalArgumentException("Thời gian đóng phải sau thời gian mở.");
        }

        KyThi kt;
        if (id != null && id > 0) {
            kt = requireTeacherOwnsExam(id, teacherId);
            if (!"DRAFT".equals(kt.getTrangThai()) && !"PUBLISHED".equals(kt.getTrangThai())) {
                throw new IllegalArgumentException("Kỳ thi đã đóng hoặc lưu trữ, không thể chỉnh sửa.");
            }
        } else {
            kt = new KyThi();
            kt.setMaKyThi("KT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            kt.setTrangThai("DRAFT");
            kt.setNguoiTao(teacherId);
        }

        kt.setMaHocPhan(lop.getMaHocPhan());
        kt.setMauDeThiId(mauDeThiId);
        kt.setTieuDe(cleanTitle);
        kt.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());
        kt.setPhamViRutDe(phamViRutDe);
        kt.setTronCauHoi(tronCauHoi);
        kt.setTronDapAn(tronDapAn);
        kt.setThoiGianMo(mo);
        kt.setThoiGianDong(dong);
        kt.setThoiLuongPhut(thoiLuongPhut);
        kt.setSoLuotToiDa(soLuotToiDa);
        if (matKhau != null && !matKhau.isBlank()) {
            kt.setMatKhauHash(PasswordHasher.hash(matKhau.trim()));
        }
        kt.setChinhSachXemDapAn(chinhSachXemDapAn);

        long savedId;
        if (id != null && id > 0) {
            kyThiDAO.update(kt);
            savedId = id;
        } else {
            savedId = kyThiDAO.insert(kt);
        }

        if (publishNow) {
            publish(savedId, teacherId);
        }
        return savedId;
    }

    public void publish(long kyThiId, long teacherId) throws SQLException {
        KyThi kt = requireTeacherOwnsExam(kyThiId, teacherId);
        List<CauHoi> drawn = mauDeBO.rutDe(kt.getMauDeThiId(), teacherId);
        List<BoCauHoiKyThi> pool = new ArrayList<>();
        if ("SHARED".equals(kt.getPhamViRutDe())) {
            int order = 1;
            for (CauHoi ch : drawn) {
                BoCauHoiKyThi item = new BoCauHoiKyThi();
                item.setKyThiId(kyThiId);
                item.setCauHoiId(ch.getId());
                item.setPhienBanCauHoiId(ch.getPhienBanHienTai().getId());
                item.setThuTuHienThi(order++);
                pool.add(item);
            }
        }
        kyThiDAO.publishWithSharedPool(kyThiId, pool);
    }

    public void changeStatus(long kyThiId, String trangThai, long teacherId) throws SQLException {
        requireTeacherOwnsExam(kyThiId, teacherId);
        if (!List.of("CLOSED", "ARCHIVED").contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái chuyển đổi không hợp lệ.");
        }
        kyThiDAO.updateTrangThai(kyThiId, trangThai);
    }

    public void deleteDraft(long kyThiId, long teacherId) throws SQLException {
        KyThi kt = requireTeacherOwnsExam(kyThiId, teacherId);
        if (!"DRAFT".equals(kt.getTrangThai())) {
            throw new IllegalArgumentException("Chỉ có thể xóa kỳ thi đang ở trạng thái Bản nháp.");
        }
        kyThiDAO.deleteDraft(kyThiId);
    }

    public ThongKeDAO.TomTatKyThi getThongKe(long kyThiId) throws SQLException {
        return thongKeDAO.getThongKeKyThi(kyThiId);
    }

    public List<model.BEAN.LuotThi> getKetQuaLop(long kyThiId) throws SQLException {
        return thongKeDAO.getKetQuaTungSinhVien(kyThiId);
    }

    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Định dạng ngày giờ không hợp lệ.");
        }
    }
}
