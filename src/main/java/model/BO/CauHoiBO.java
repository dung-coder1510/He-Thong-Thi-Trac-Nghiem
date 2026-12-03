package model.BO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.BEAN.CauHoi;
import model.BEAN.Chuong;
import model.BEAN.PhienBanCauHoi;
import model.BEAN.PhuongAnTraLoi;
import model.DAO.CauHoiDAO;
import model.DAO.ChuongDAO;

public class CauHoiBO {

    private final ChuongDAO chuongDAO = new ChuongDAO();
    private final CauHoiDAO cauHoiDAO = new CauHoiDAO();

    public List<Chuong> listChuong(long hocPhanId, boolean activeOnly) throws SQLException {
        return chuongDAO.findByHocPhan(hocPhanId, activeOnly);
    }

    public void addChuong(long hocPhanId, String tenChuong, int thuTu) throws SQLException {
        Chuong c = new Chuong();
        c.setHocPhanId(hocPhanId);
        c.setTenChuong(AuthBO.cleanRequired(tenChuong, "Nhập tên chương."));
        c.setThuTuChuong(Math.max(1, thuTu));
        if (!chuongDAO.insert(c)) {
            throw new IllegalArgumentException("Tên chương đã tồn tại trong học phần.");
        }
    }

    public void toggleChuong(long chuongId) throws SQLException {
        chuongDAO.toggleActive(chuongId);
    }

    public List<CauHoi> search(Long hocPhanId, Long chuongId, String doKho, String keyword,
                               long userId, boolean isAdmin) throws SQLException {
        return cauHoiDAO.search(hocPhanId, chuongId, doKho, keyword, userId, isAdmin);
    }

    public CauHoi findById(long id) throws SQLException {
        return cauHoiDAO.findById(id);
    }

    public long saveQuestion(Long cauHoiId, long hocPhanId, Long chuongId, String doKho, String loaiCauHoi,
                             String noiDung, String giaiThich, String phamViChiaSe,
                             String[] optionTexts, String[] correctIndices, long userId, boolean isAdmin)
            throws SQLException {
        if (!List.of("EASY", "MEDIUM", "HARD").contains(doKho)) {
            throw new IllegalArgumentException("Độ khó không hợp lệ.");
        }
        if (!List.of("SINGLE_CHOICE", "MULTIPLE_CHOICE").contains(loaiCauHoi)) {
            throw new IllegalArgumentException("Loại câu hỏi không hợp lệ.");
        }
        if (!List.of("PRIVATE", "SHARED").contains(phamViChiaSe)) {
            phamViChiaSe = "SHARED";
        }
        String cleanContent = AuthBO.cleanRequired(noiDung, "Nội dung câu hỏi không được để trống.");

        List<Integer> correctSet = new ArrayList<>();
        if (correctIndices != null) {
            for (String idx : correctIndices) {
                try {
                    correctSet.add(Integer.parseInt(idx));
                } catch (NumberFormatException ignored) {
                    // Bỏ qua giá trị không hợp lệ
                }
            }
        }

        List<PhuongAnTraLoi> options = new ArrayList<>();
        int correctCount = 0;
        if (optionTexts != null) {
            for (int i = 0; i < optionTexts.length; i++) {
                String text = optionTexts[i] == null ? "" : optionTexts[i].trim();
                if (text.isEmpty()) continue;
                boolean isCorrect = correctSet.contains(i + 1);
                PhuongAnTraLoi opt = new PhuongAnTraLoi();
                opt.setNoiDung(text);
                opt.setThuTuHienThi(options.size() + 1);
                opt.setLaDapAnDung(isCorrect);
                options.add(opt);
                if (isCorrect) correctCount++;
            }
        }

        if (options.size() < 2) {
            throw new IllegalArgumentException("Câu hỏi phải có ít nhất 2 phương án trả lời.");
        }
        if ("SINGLE_CHOICE".equals(loaiCauHoi) && correctCount != 1) {
            throw new IllegalArgumentException("Câu hỏi 1 đáp án phải chọn đúng 1 phương án đúng.");
        }
        if ("MULTIPLE_CHOICE".equals(loaiCauHoi) && correctCount < 2) {
            throw new IllegalArgumentException("Câu hỏi nhiều đáp án phải chọn ít nhất 2 phương án đúng.");
        }

        PhienBanCauHoi pb = new PhienBanCauHoi();
        pb.setChuongId(chuongId);
        pb.setDoKho(doKho);
        pb.setLoaiCauHoi(loaiCauHoi);
        pb.setNoiDung(cleanContent);
        pb.setGiaiThich(giaiThich == null || giaiThich.isBlank() ? null : giaiThich.trim());
        pb.setTrangThai("READY");

        if (cauHoiId == null) {
            return cauHoiDAO.createQuestion(hocPhanId, phamViChiaSe, userId, pb, options);
        }

        CauHoi existing = cauHoiDAO.findById(cauHoiId);
        if (existing == null || existing.getNgayLuuTru() != null) {
            throw new IllegalArgumentException("Không tìm thấy câu hỏi.");
        }
        if (!isAdmin && existing.getNguoiTao() != userId) {
            throw new IllegalArgumentException("Bạn chỉ được sửa câu hỏi do mình tạo.");
        }
        cauHoiDAO.createNewVersion(cauHoiId, phamViChiaSe, userId, pb, options);
        return cauHoiId;
    }

    public void softDelete(long cauHoiId, long userId, boolean isAdmin) throws SQLException {
        CauHoi existing = cauHoiDAO.findById(cauHoiId);
        if (existing == null || existing.getNgayLuuTru() != null) {
            throw new IllegalArgumentException("Không tìm thấy câu hỏi.");
        }
        if (!isAdmin && existing.getNguoiTao() != userId) {
            throw new IllegalArgumentException("Bạn chỉ được xóa câu hỏi do mình tạo.");
        }
        cauHoiDAO.softDelete(cauHoiId);
    }
}
