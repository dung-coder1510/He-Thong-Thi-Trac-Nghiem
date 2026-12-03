package model.BO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.BEAN.CauHoi;
import model.BEAN.CauHoiMauDe;
import model.BEAN.MauDeThi;
import model.BEAN.QuyTacMaTranDe;
import model.DAO.CauHoiDAO;
import model.DAO.MauDeThiDAO;

/**
 * Nghiệp vụ Ngân hàng đề / Mẫu đề hỗ trợ đủ 3 chế độ:
 * FIXED (cố định), MATRIX (ma trận ngẫu nhiên), HYBRID (ghim + loại trừ + ma trận).
 */
public class MauDeThiBO {

    private final MauDeThiDAO mauDeDAO = new MauDeThiDAO();
    private final CauHoiDAO cauHoiDAO = new CauHoiDAO();

    public List<MauDeThi> search(Long hocPhanId, String cheDo, long userId, boolean isAdmin) throws SQLException {
        return mauDeDAO.search(hocPhanId, cheDo, userId, isAdmin);
    }

    public List<MauDeThi> listReadyByHocPhan(long hocPhanId, long teacherId) throws SQLException {
        return mauDeDAO.findReadyByHocPhan(hocPhanId, teacherId);
    }

    public MauDeThi findById(long id) throws SQLException {
        return mauDeDAO.findById(id);
    }

    public long save(Long id, long hocPhanId, String tieuDe, String moTa, String cheDoTaoDe,
                     String phamViChiaSe, List<CauHoiMauDe> cauHoiList, List<QuyTacMaTranDe> ruleList,
                     long userId, boolean isAdmin) throws SQLException {
        String cleanTitle = AuthBO.cleanRequired(tieuDe, "Nhập tiêu đề mẫu đề.");
        if (!List.of("FIXED", "MATRIX", "HYBRID").contains(cheDoTaoDe)) {
            throw new IllegalArgumentException("Chế độ tạo đề phải là FIXED, MATRIX hoặc HYBRID.");
        }
        if (!List.of("PRIVATE", "SHARED").contains(phamViChiaSe)) {
            phamViChiaSe = "SHARED";
        }

        if (id != null && id > 0) {
            MauDeThi existing = mauDeDAO.findById(id);
            if (existing == null || existing.getNgayLuuTru() != null) {
                throw new IllegalArgumentException("Không tìm thấy mẫu đề.");
            }
            if (!isAdmin && existing.getNguoiTao() != userId) {
                throw new IllegalArgumentException("Bạn chỉ được sửa mẫu đề do mình tạo.");
            }
            hocPhanId = existing.getHocPhanId();
        }

        validateConfiguration(hocPhanId, cheDoTaoDe, cauHoiList, ruleList, userId);

        MauDeThi mauDe = new MauDeThi();
        mauDe.setId(id == null ? 0 : id);
        mauDe.setHocPhanId(hocPhanId);
        mauDe.setTieuDe(cleanTitle);
        mauDe.setMoTa(moTa == null || moTa.isBlank() ? null : moTa.trim());
        mauDe.setCheDoTaoDe(cheDoTaoDe);
        mauDe.setPhamViChiaSe(phamViChiaSe);
        mauDe.setTrangThai("READY");
        mauDe.setNguoiTao(userId);

        return mauDeDAO.save(mauDe, cauHoiList, ruleList);
    }

    public void softDelete(long id, long userId, boolean isAdmin) throws SQLException {
        MauDeThi existing = mauDeDAO.findById(id);
        if (existing == null || existing.getNgayLuuTru() != null) {
            throw new IllegalArgumentException("Không tìm thấy mẫu đề.");
        }
        if (!isAdmin && existing.getNguoiTao() != userId) {
            throw new IllegalArgumentException("Bạn chỉ được xóa mẫu đề do mình tạo.");
        }
        mauDeDAO.softDelete(id);
    }

    public void validateConfiguration(long hocPhanId, String cheDo,
                                      List<CauHoiMauDe> cauHoiList, List<QuyTacMaTranDe> ruleList,
                                      long teacherId) throws SQLException {
        if ("FIXED".equals(cheDo)) {
            if (cauHoiList == null || cauHoiList.isEmpty()) {
                throw new IllegalArgumentException("Đề cố định (FIXED) phải chọn ít nhất 1 câu hỏi.");
            }
            for (CauHoiMauDe item : cauHoiList) {
                validateQuestionBelongs(item.getCauHoiId(), hocPhanId);
            }
            return;
        }

        if ("MATRIX".equals(cheDo)) {
            if (ruleList == null || ruleList.isEmpty()) {
                throw new IllegalArgumentException("Đề ma trận (MATRIX) phải có ít nhất 1 quy tắc rút câu.");
            }
            int total = 0;
            for (QuyTacMaTranDe rule : ruleList) {
                if (rule.getSoLuongCau() < 1) {
                    throw new IllegalArgumentException("Số lượng câu mỗi dòng quy tắc phải >= 1.");
                }
                int available = cauHoiDAO.countEligibleForDraw(hocPhanId, rule.getChuongId(), rule.getDoKho(),
                        Set.of(), teacherId);
                if (available < rule.getSoLuongCau()) {
                    throw new IllegalArgumentException("Ngân hàng hiện chỉ có " + available
                            + " câu phù hợp, không đủ để rút " + rule.getSoLuongCau() + " câu.");
                }
                total += rule.getSoLuongCau();
            }
            if (total < 1) {
                throw new IllegalArgumentException("Tổng số câu cần rút phải >= 1.");
            }
            return;
        }

        // HYBRID
        Set<Long> pinnedIds = new HashSet<>();
        Set<Long> excludedIds = new HashSet<>();
        if (cauHoiList != null) {
            for (CauHoiMauDe item : cauHoiList) {
                validateQuestionBelongs(item.getCauHoiId(), hocPhanId);
                if ("PINNED".equals(item.getLoaiQuyTac())) {
                    pinnedIds.add(item.getCauHoiId());
                } else if ("EXCLUDED".equals(item.getLoaiQuyTac())) {
                    excludedIds.add(item.getCauHoiId());
                }
            }
        }
        for (Long pid : pinnedIds) {
            if (excludedIds.contains(pid)) {
                throw new IllegalArgumentException("Một câu hỏi không thể vừa được ghim bắt buộc vừa bị loại trừ.");
            }
        }
        Set<Long> usedOrExcluded = new HashSet<>(pinnedIds);
        usedOrExcluded.addAll(excludedIds);

        int matrixTotal = 0;
        if (ruleList != null) {
            for (QuyTacMaTranDe rule : ruleList) {
                if (rule.getSoLuongCau() < 1) {
                    throw new IllegalArgumentException("Số lượng câu mỗi dòng ma trận phải >= 1.");
                }
                int available = cauHoiDAO.countEligibleForDraw(hocPhanId, rule.getChuongId(), rule.getDoKho(),
                        usedOrExcluded, teacherId);
                if (available < rule.getSoLuongCau()) {
                    throw new IllegalArgumentException("Sau khi trừ câu ghim/loại trừ, chỉ còn " + available
                            + " câu phù hợp để rút " + rule.getSoLuongCau() + " câu.");
                }
                matrixTotal += rule.getSoLuongCau();
            }
        }
        if (pinnedIds.isEmpty() && matrixTotal == 0) {
            throw new IllegalArgumentException("Đề kết hợp (HYBRID) phải có câu ghim hoặc ít nhất 1 quy tắc ma trận.");
        }
    }

    /**
     * Rút bộ câu hỏi hoàn chỉnh theo cấu hình của MauDeThi (hỗ trợ FIXED, MATRIX, HYBRID).
     */
    public List<CauHoi> rutDe(long mauDeId, long teacherId) throws SQLException {
        MauDeThi mauDe = mauDeDAO.findById(mauDeId);
        if (mauDe == null || mauDe.getNgayLuuTru() != null) {
            throw new IllegalArgumentException("Không tìm thấy mẫu đề.");
        }

        List<CauHoi> selected = new ArrayList<>();
        Set<Long> usedIds = new HashSet<>();
        String mode = mauDe.getCheDoTaoDe();

        if ("FIXED".equals(mode)) {
            for (CauHoiMauDe item : mauDe.getCauHoiList()) {
                if ("FIXED".equals(item.getLoaiQuyTac())) {
                    CauHoi ch = validateQuestionBelongs(item.getCauHoiId(), mauDe.getHocPhanId());
                    selected.add(ch);
                    usedIds.add(ch.getId());
                }
            }
            if (selected.isEmpty()) {
                throw new IllegalArgumentException("Mẫu đề cố định chưa có câu hỏi hợp lệ.");
            }
            return selected;
        }

        if ("HYBRID".equals(mode)) {
            for (CauHoiMauDe item : mauDe.getCauHoiList()) {
                if ("PINNED".equals(item.getLoaiQuyTac())) {
                    CauHoi ch = validateQuestionBelongs(item.getCauHoiId(), mauDe.getHocPhanId());
                    selected.add(ch);
                    usedIds.add(ch.getId());
                } else if ("EXCLUDED".equals(item.getLoaiQuyTac())) {
                    usedIds.add(item.getCauHoiId());
                }
            }
        }

        List<QuyTacMaTranDe> sortedRules = new ArrayList<>(mauDe.getQuyTacList());
        sortedRules.sort(Comparator.comparingInt((QuyTacMaTranDe r) ->
                (r.getChuongId() != null ? 1 : 0) + (r.getDoKho() != null ? 1 : 0)).reversed());

        for (QuyTacMaTranDe rule : sortedRules) {
            List<CauHoi> drawn = cauHoiDAO.findEligibleForDraw(
                    mauDe.getHocPhanId(), rule.getChuongId(), rule.getDoKho(),
                    usedIds, rule.getSoLuongCau(), teacherId);
            if (drawn.size() < rule.getSoLuongCau()) {
                throw new IllegalArgumentException("Không đủ câu hỏi trong ngân hàng để rút theo ma trận đề.");
            }
            for (CauHoi ch : drawn) {
                selected.add(ch);
                usedIds.add(ch.getId());
            }
        }

        if (selected.isEmpty()) {
            throw new IllegalArgumentException("Không rút được câu hỏi nào từ mẫu đề.");
        }
        return selected;
    }

    private CauHoi validateQuestionBelongs(long cauHoiId, long hocPhanId) throws SQLException {
        CauHoi ch = cauHoiDAO.findById(cauHoiId);
        if (ch == null || ch.getNgayLuuTru() != null
                || ch.getHocPhanId() != hocPhanId
                || ch.getPhienBanHienTai() == null
                || !"READY".equals(ch.getPhienBanHienTai().getTrangThai())) {
            throw new IllegalArgumentException("Câu hỏi #" + cauHoiId + " không hợp lệ hoặc không thuộc học phần.");
        }
        return ch;
    }
}
