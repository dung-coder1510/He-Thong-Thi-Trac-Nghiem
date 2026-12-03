package model.DAO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import config.DBContext;
import model.BEAN.CauHoiLuotThi;
import model.BEAN.LuotThi;
import model.BEAN.PhienBanCauHoi;
import model.BEAN.PhuongAnTraLoi;

public class LuotThiDAO {

    public LuotThi findActiveAttempt(long kyThiId, long sinhVienId) throws SQLException {
        String sql = "SELECT lt.*, kt.TieuDe AS TenKyThi, kt.MaHocPhan, u.HoTen AS HoTenSinhVien, u.MaSoSinhVien, "
                + "(SELECT COUNT(*) FROM CauHoiLuotThi c WHERE c.LuotThiId = lt.Id) AS TongSoCau "
                + "FROM LuotThi lt JOIN KyThi kt ON lt.KyThiId = kt.Id JOIN Users u ON lt.SinhVienId = u.Id "
                + "WHERE lt.KyThiId = ? AND lt.SinhVienId = ? AND lt.TrangThai = 'IN_PROGRESS' LIMIT 1";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kyThiId);
            ps.setLong(2, sinhVienId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int countAttempts(long kyThiId, long sinhVienId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM LuotThi WHERE KyThiId = ? AND SinhVienId = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kyThiId);
            ps.setLong(2, sinhVienId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public LuotThi findById(long luotThiId) throws SQLException {
        String sql = "SELECT lt.*, kt.TieuDe AS TenKyThi, kt.MaHocPhan, u.HoTen AS HoTenSinhVien, u.MaSoSinhVien, "
                + "(SELECT COUNT(*) FROM CauHoiLuotThi c WHERE c.LuotThiId = lt.Id) AS TongSoCau "
                + "FROM LuotThi lt JOIN KyThi kt ON lt.KyThiId = kt.Id JOIN Users u ON lt.SinhVienId = u.Id "
                + "WHERE lt.Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, luotThiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<LuotThi> findHistoryByStudent(long sinhVienId) throws SQLException {
        return findHistoryByStudent(sinhVienId, null);
    }

    public List<LuotThi> findHistoryByStudent(long sinhVienId, Long hocKyId) throws SQLException {
        String sql = "SELECT lt.*, kt.TieuDe AS TenKyThi, kt.MaHocPhan, u.HoTen AS HoTenSinhVien, u.MaSoSinhVien, "
                + "(SELECT COUNT(*) FROM CauHoiLuotThi c WHERE c.LuotThiId = lt.Id) AS TongSoCau "
                + "FROM LuotThi lt JOIN KyThi kt ON lt.KyThiId = kt.Id JOIN Users u ON lt.SinhVienId = u.Id "
                + "JOIN LopHocPhan l ON kt.MaHocPhan = l.MaHocPhan "
                + "WHERE lt.SinhVienId = ?"
                + (hocKyId == null ? "" : " AND l.HocKyId = ?")
                + " ORDER BY lt.ThoiGianBatDau DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sinhVienId);
            if (hocKyId != null) {
                ps.setLong(2, hocKyId);
            }
            List<LuotThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        }
    }

    public long startAttempt(LuotThi lt, List<CauHoiLuotThi> assignedQuestions) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long luotThiId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO LuotThi (KyThiId, SinhVienId, LanThiThu, ThoiGianBatDau, HanNopBai, TrangThai) "
                        + "VALUES (?, ?, ?, ?, ?, 'IN_PROGRESS')", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, lt.getKyThiId());
                    ps.setLong(2, lt.getSinhVienId());
                    ps.setInt(3, lt.getLanThiThu());
                    ps.setTimestamp(4, Timestamp.valueOf(lt.getThoiGianBatDau()));
                    ps.setTimestamp(5, Timestamp.valueOf(lt.getHanNopBai()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        luotThiId = keys.getLong(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO CauHoiLuotThi (LuotThiId, CauHoiId, PhienBanCauHoiId, ThuTuHienThi, ThuTuDapAnJson) "
                        + "VALUES (?, ?, ?, ?, ?)")) {
                    for (CauHoiLuotThi q : assignedQuestions) {
                        ps.setLong(1, luotThiId);
                        ps.setLong(2, q.getCauHoiId());
                        ps.setLong(3, q.getPhienBanCauHoiId());
                        ps.setInt(4, q.getThuTuHienThi());
                        if (q.getThuTuDapAnJson() == null) ps.setNull(5, Types.VARCHAR);
                        else ps.setString(5, q.getThuTuDapAnJson());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                conn.commit();
                return luotThiId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<CauHoiLuotThi> loadAttemptQuestions(long luotThiId) throws SQLException {
        String sql = "SELECT chlt.*, pb.CauHoiId AS PbCauHoiId, pb.SoPhienBan, pb.ChuongId, pb.DoKho, "
                + "pb.LoaiCauHoi, pb.NoiDung, pb.GiaiThich, pb.TrangThai "
                + "FROM CauHoiLuotThi chlt "
                + "JOIN PhienBanCauHoi pb ON chlt.PhienBanCauHoiId = pb.Id "
                + "WHERE chlt.LuotThiId = ? ORDER BY chlt.ThuTuHienThi";

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, luotThiId);
            List<CauHoiLuotThi> questions = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CauHoiLuotThi item = new CauHoiLuotThi();
                    item.setLuotThiId(rs.getLong("LuotThiId"));
                    item.setCauHoiId(rs.getLong("CauHoiId"));
                    item.setPhienBanCauHoiId(rs.getLong("PhienBanCauHoiId"));
                    item.setThuTuHienThi(rs.getInt("ThuTuHienThi"));
                    item.setThuTuDapAnJson(rs.getString("ThuTuDapAnJson"));

                    PhienBanCauHoi pb = new PhienBanCauHoi();
                    pb.setId(item.getPhienBanCauHoiId());
                    pb.setCauHoiId(item.getCauHoiId());
                    pb.setSoPhienBan(rs.getInt("SoPhienBan"));
                    pb.setDoKho(rs.getString("DoKho"));
                    pb.setLoaiCauHoi(rs.getString("LoaiCauHoi"));
                    pb.setNoiDung(rs.getString("NoiDung"));
                    pb.setGiaiThich(rs.getString("GiaiThich"));
                    item.setPhienBan(pb);
                    questions.add(item);
                }
            }

            Map<Long, Set<Long>> selectedMap = loadSelectedMap(conn, luotThiId);
            for (CauHoiLuotThi q : questions) {
                List<PhuongAnTraLoi> options = CauHoiDAO.findOptions(conn, q.getPhienBanCauHoiId());
                q.setPhuongAnList(reorderOptions(options, q.getThuTuDapAnJson()));
                q.setDaChonIds(selectedMap.getOrDefault(q.getCauHoiId(), Set.of()));
            }
            return questions;
        }
    }

    public void saveAnswers(long luotThiId, Map<Long, List<Long>> answersByCauHoiId) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Map<Long, Long> versionMap = new HashMap<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT CauHoiId, PhienBanCauHoiId FROM CauHoiLuotThi WHERE LuotThiId = ?")) {
                    ps.setLong(1, luotThiId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            versionMap.put(rs.getLong("CauHoiId"), rs.getLong("PhienBanCauHoiId"));
                        }
                    }
                }

                try (PreparedStatement del = conn.prepareStatement(
                        "DELETE FROM DapAnLuotThi WHERE LuotThiId = ?")) {
                    del.setLong(1, luotThiId);
                    del.executeUpdate();
                }

                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO DapAnLuotThi (LuotThiId, CauHoiId, PhienBanCauHoiId, PhuongAnId) VALUES (?, ?, ?, ?)")) {
                    for (Map.Entry<Long, List<Long>> entry : answersByCauHoiId.entrySet()) {
                        Long cauHoiId = entry.getKey();
                        Long phienBanId = versionMap.get(cauHoiId);
                        if (phienBanId == null || entry.getValue() == null) continue;
                        for (Long optId : entry.getValue()) {
                            ins.setLong(1, luotThiId);
                            ins.setLong(2, cauHoiId);
                            ins.setLong(3, phienBanId);
                            ins.setLong(4, optId);
                            ins.addBatch();
                        }
                    }
                    ins.executeBatch();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void finishAndGrade(long luotThiId, String targetStatus) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                finishAndGrade(conn, luotThiId, targetStatus);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public int expireOverdueAttempts() throws SQLException {
        List<Long> overdueIds = new ArrayList<>();
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT Id FROM LuotThi WHERE TrangThai = 'IN_PROGRESS' AND HanNopBai <= NOW()")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    overdueIds.add(rs.getLong("Id"));
                }
            }
        }
        int count = 0;
        for (Long id : overdueIds) {
            finishAndGrade(id, "EXPIRED");
            count++;
        }
        return count;
    }

    private static void finishAndGrade(Connection conn, long luotThiId, String targetStatus) throws SQLException {
        String scoreSql = "SELECT COUNT(*) AS Total, COALESCE(SUM(IsCorrect), 0) AS CorrectCount FROM ("
                + " SELECT CASE"
                + "   WHEN SUM(pa.LaDapAnDung = 1) > 0"
                + "    AND SUM(pa.LaDapAnDung = 1 AND da.PhuongAnId IS NOT NULL) = SUM(pa.LaDapAnDung = 1)"
                + "    AND SUM(pa.LaDapAnDung = 0 AND da.PhuongAnId IS NOT NULL) = 0"
                + "   THEN 1 ELSE 0 END AS IsCorrect"
                + " FROM CauHoiLuotThi chlt"
                + " LEFT JOIN PhuongAnTraLoi pa ON pa.PhienBanCauHoiId = chlt.PhienBanCauHoiId"
                + " LEFT JOIN DapAnLuotThi da ON da.LuotThiId = chlt.LuotThiId"
                + "      AND da.CauHoiId = chlt.CauHoiId AND da.PhuongAnId = pa.Id"
                + " WHERE chlt.LuotThiId = ?"
                + " GROUP BY chlt.CauHoiId"
                + ") scored";

        int total = 0;
        int correct = 0;
        try (PreparedStatement ps = conn.prepareStatement(scoreSql)) {
            ps.setLong(1, luotThiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt("Total");
                    correct = rs.getInt("CorrectCount");
                }
            }
        }

        BigDecimal diem = total == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(10L * correct).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        String updSql = "UPDATE LuotThi SET TrangThai = ?, "
                + "ThoiGianNop = IF(? = 'EXPIRED', HanNopBai, NOW()), "
                + "SoCauDung = ?, DiemSo = ? "
                + "WHERE Id = ? AND TrangThai = 'IN_PROGRESS'";
        try (PreparedStatement ps = conn.prepareStatement(updSql)) {
            ps.setString(1, targetStatus);
            ps.setString(2, targetStatus);
            ps.setInt(3, correct);
            ps.setBigDecimal(4, diem);
            ps.setLong(5, luotThiId);
            ps.executeUpdate();
        }
    }

    private static Map<Long, Set<Long>> loadSelectedMap(Connection conn, long luotThiId) throws SQLException {
        String sql = "SELECT CauHoiId, PhuongAnId FROM DapAnLuotThi WHERE LuotThiId = ?";
        Map<Long, Set<Long>> map = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, luotThiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.computeIfAbsent(rs.getLong("CauHoiId"), k -> new HashSet<>())
                            .add(rs.getLong("PhuongAnId"));
                }
            }
        }
        return map;
    }

    private static List<PhuongAnTraLoi> reorderOptions(List<PhuongAnTraLoi> options, String orderJson) {
        if (orderJson == null || orderJson.isBlank()) {
            return options;
        }
        String cleaned = orderJson.replace("[", "").replace("]", "").trim();
        if (cleaned.isEmpty()) return options;

        Map<Long, PhuongAnTraLoi> byId = new HashMap<>();
        for (PhuongAnTraLoi o : options) byId.put(o.getId(), o);

        List<PhuongAnTraLoi> ordered = new ArrayList<>();
        for (String part : cleaned.split(",")) {
            try {
                PhuongAnTraLoi o = byId.remove(Long.parseLong(part.trim()));
                if (o != null) ordered.add(o);
            } catch (NumberFormatException ignored) {
                // Bỏ qua phần tử không hợp lệ
            }
        }
        ordered.addAll(byId.values());
        return ordered;
    }

    private static LuotThi mapRow(ResultSet rs) throws SQLException {
        LuotThi lt = new LuotThi();
        lt.setId(rs.getLong("Id"));
        lt.setKyThiId(rs.getLong("KyThiId"));
        lt.setSinhVienId(rs.getLong("SinhVienId"));
        lt.setLanThiThu(rs.getInt("LanThiThu"));
        Timestamp bd = rs.getTimestamp("ThoiGianBatDau");
        if (bd != null) lt.setThoiGianBatDau(bd.toLocalDateTime());
        Timestamp han = rs.getTimestamp("HanNopBai");
        if (han != null) lt.setHanNopBai(han.toLocalDateTime());
        Timestamp nop = rs.getTimestamp("ThoiGianNop");
        if (nop != null) lt.setThoiGianNop(nop.toLocalDateTime());
        lt.setTrangThai(rs.getString("TrangThai"));
        int soDung = rs.getInt("SoCauDung");
        lt.setSoCauDung(rs.wasNull() ? null : soDung);
        lt.setDiemSo(rs.getBigDecimal("DiemSo"));
        lt.setTenKyThi(rs.getString("TenKyThi"));
        lt.setMaHocPhan(rs.getString("MaHocPhan"));
        lt.setHoTenSinhVien(rs.getString("HoTenSinhVien"));
        lt.setMaSoSinhVien(rs.getString("MaSoSinhVien"));
        lt.setTongSoCau(rs.getInt("TongSoCau"));
        return lt;
    }
}
