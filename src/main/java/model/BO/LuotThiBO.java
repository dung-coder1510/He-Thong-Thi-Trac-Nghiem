package model.BO;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import model.BEAN.BoCauHoiKyThi;
import model.BEAN.CauHoi;
import model.BEAN.CauHoiLuotThi;
import model.BEAN.KyThi;
import model.BEAN.LuotThi;
import model.BEAN.PhuongAnTraLoi;
import model.DAO.CauHoiDAO;
import model.DAO.KyThiDAO;
import model.DAO.LuotThiDAO;

public class LuotThiBO {

    private final LuotThiDAO luotThiDAO = new LuotThiDAO();
    private final KyThiDAO kyThiDAO = new KyThiDAO();
    private final CauHoiDAO cauHoiDAO = new CauHoiDAO();
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final MauDeThiBO mauDeBO = new MauDeThiBO();

    public long batDauThi(long kyThiId, long studentId, String password) throws SQLException {
        KyThi kt = kyThiDAO.findById(kyThiId);
        if (kt == null) {
            throw new IllegalArgumentException("Không tìm thấy kỳ thi.");
        }
        lopBO.requireStudentInClass(kt.getMaHocPhan(), studentId);

        LuotThi active = luotThiDAO.findActiveAttempt(kyThiId, studentId);
        if (active != null) {
            if (LocalDateTime.now().isAfter(active.getHanNopBai())) {
                luotThiDAO.finishAndGrade(active.getId(), "EXPIRED");
            } else {
                return active.getId();
            }
        }

        if (!kt.isDangTrongGioMo()) {
            throw new IllegalArgumentException("Kỳ thi hiện chưa mở hoặc đã hết thời gian nhận lượt thi.");
        }
        if (kt.isCoMatKhau()) {
            if (password == null || !PasswordHasher.matches(password, kt.getMatKhauHash())) {
                throw new IllegalArgumentException("Mật khẩu vào phòng thi chưa đúng.");
            }
        }
        int used = luotThiDAO.countAttempts(kyThiId, studentId);
        if (used >= kt.getSoLuotToiDa()) {
            throw new IllegalArgumentException("Bạn đã sử dụng hết số lượt thi cho phép.");
        }

        List<CauHoi> questions;
        if ("SHARED".equals(kt.getPhamViRutDe())) {
            List<BoCauHoiKyThi> pool = kyThiDAO.getSharedPool(kyThiId);
            questions = new ArrayList<>();
            for (BoCauHoiKyThi item : pool) {
                CauHoi ch = cauHoiDAO.findById(item.getCauHoiId());
                if (ch != null) {
                    if (ch.getPhienBanHienTai().getId() != item.getPhienBanCauHoiId()) {
                        ch.getPhienBanHienTai().setId(item.getPhienBanCauHoiId());
                        ch.setPhuongAnList(cauHoiDAO.findOptionsByVersion(item.getPhienBanCauHoiId()));
                    }
                    questions.add(ch);
                }
            }
        } else {
            questions = mauDeBO.rutDe(kt.getMauDeThiId(), kt.getNguoiTao());
        }

        if (kt.isTronCauHoi()) {
            Collections.shuffle(questions);
        }

        List<CauHoiLuotThi> assigned = new ArrayList<>();
        int pos = 1;
        for (CauHoi ch : questions) {
            CauHoiLuotThi item = new CauHoiLuotThi();
            item.setCauHoiId(ch.getId());
            item.setPhienBanCauHoiId(ch.getPhienBanHienTai().getId());
            item.setThuTuHienThi(pos++);
            if (kt.isTronDapAn() && ch.getPhuongAnList() != null && !ch.getPhuongAnList().isEmpty()) {
                List<PhuongAnTraLoi> opts = new ArrayList<>(ch.getPhuongAnList());
                Collections.shuffle(opts);
                String orderJson = opts.stream()
                        .map(o -> String.valueOf(o.getId()))
                        .collect(Collectors.joining(",", "[", "]"));
                item.setThuTuDapAnJson(orderJson);
            }
            assigned.add(item);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = now.plusMinutes(kt.getThoiLuongPhut());
        if (kt.getThoiGianDong() != null && kt.getThoiGianDong().isBefore(deadline)) {
            deadline = kt.getThoiGianDong();
        }

        LuotThi lt = new LuotThi();
        lt.setKyThiId(kyThiId);
        lt.setSinhVienId(studentId);
        lt.setLanThiThu(used + 1);
        lt.setThoiGianBatDau(now);
        lt.setHanNopBai(deadline);

        return luotThiDAO.startAttempt(lt, assigned);
    }

    public LuotThi requireOwnedAttempt(long luotThiId, long studentId) throws SQLException {
        LuotThi lt = luotThiDAO.findById(luotThiId);
        if (lt == null || lt.getSinhVienId() != studentId) {
            throw new IllegalArgumentException("Không tìm thấy lượt thi của bạn.");
        }
        if ("IN_PROGRESS".equals(lt.getTrangThai()) && !LocalDateTime.now().isBefore(lt.getHanNopBai())) {
            luotThiDAO.finishAndGrade(luotThiId, "EXPIRED");
            lt = luotThiDAO.findById(luotThiId);
        }
        return lt;
    }

    public LuotThi findForReview(long luotThiId, long userId, boolean isTeacher) throws SQLException {
        LuotThi lt = luotThiDAO.findById(luotThiId);
        if (lt == null) {
            throw new IllegalArgumentException("Không tìm thấy lượt thi.");
        }
        if (isTeacher) {
            lopBO.requireTeacherOwnsClass(lt.getMaHocPhan(), userId);
        } else if (lt.getSinhVienId() != userId) {
            throw new IllegalArgumentException("Không có quyền xem kết quả này.");
        }
        if ("IN_PROGRESS".equals(lt.getTrangThai()) && !LocalDateTime.now().isBefore(lt.getHanNopBai())) {
            luotThiDAO.finishAndGrade(luotThiId, "EXPIRED");
            lt = luotThiDAO.findById(luotThiId);
        }
        return lt;
    }

    public List<CauHoiLuotThi> loadQuestions(long luotThiId) throws SQLException {
        return luotThiDAO.loadAttemptQuestions(luotThiId);
    }

    public void luuVaNopBai(long luotThiId, long studentId, Map<Long, List<Long>> answers, boolean submitNow)
            throws SQLException {
        LuotThi lt = requireOwnedAttempt(luotThiId, studentId);
        if (!"IN_PROGRESS".equals(lt.getTrangThai())) {
            return;
        }
        luotThiDAO.saveAnswers(luotThiId, answers);
        if (submitNow) {
            luotThiDAO.finishAndGrade(luotThiId, "SUBMITTED");
        }
    }

    public boolean canReviewAnswers(KyThi kt) {
        if (kt == null) return false;
        String policy = kt.getChinhSachXemDapAn();
        if ("AFTER_SUBMIT".equals(policy)) return true;
        if ("AFTER_CLOSE".equals(policy)) {
            if ("CLOSED".equals(kt.getTrangThai()) || "ARCHIVED".equals(kt.getTrangThai())) {
                return true;
            }
            return kt.getThoiGianDong() != null && LocalDateTime.now().isAfter(kt.getThoiGianDong());
        }
        return false;
    }

    public List<LuotThi> historyByStudent(long studentId) throws SQLException {
        return historyByStudent(studentId, null);
    }

    public List<LuotThi> historyByStudent(long studentId, Long hocKyId) throws SQLException {
        return luotThiDAO.findHistoryByStudent(studentId, hocKyId);
    }

    public int countAttemptsByStudent(long kyThiId, long studentId) throws SQLException {
        return luotThiDAO.countAttempts(kyThiId, studentId);
    }

    public int tuDongChotHetGio() throws SQLException {
        return luotThiDAO.expireOverdueAttempts();
    }
}
