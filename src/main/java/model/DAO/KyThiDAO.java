package model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import config.DBContext;
import model.BEAN.BoCauHoiKyThi;
import model.BEAN.KyThi;

public class KyThiDAO {

    private static final String BASE_SELECT =
            "SELECT k.*, m.TieuDe AS TenMauDe, l.TenLopHocPhan "
            + "FROM KyThi k "
            + "JOIN MauDeThi m ON k.MauDeThiId = m.Id "
            + "JOIN LopHocPhan l ON k.MaHocPhan = l.MaHocPhan ";

    public List<KyThi> findByGiaoVien(long giaoVienId, String maHocPhan, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE l.GiaoVienId = ?");
        List<Object> params = new ArrayList<>();
        params.add(giaoVienId);
        if (maHocPhan != null && !maHocPhan.isBlank()) {
            sql.append(" AND k.MaHocPhan = ?");
            params.add(maHocPhan.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (k.TieuDe LIKE ? OR k.MaKyThi LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY k.Id DESC");

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<KyThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        }
    }

    public List<KyThi> findByLopForStudent(String maHocPhan, long sinhVienId) throws SQLException {
        String sql = "SELECT k.*, m.TieuDe AS TenMauDe, l.TenLopHocPhan, "
                + "(SELECT COUNT(*) FROM LuotThi lt WHERE lt.KyThiId = k.Id AND lt.SinhVienId = ?) AS SoLuotDaLam, "
                + "(SELECT lt2.Id FROM LuotThi lt2 WHERE lt2.KyThiId = k.Id AND lt2.SinhVienId = ? AND lt2.TrangThai = 'IN_PROGRESS' LIMIT 1) AS LuotDangLamId "
                + "FROM KyThi k "
                + "JOIN MauDeThi m ON k.MauDeThiId = m.Id "
                + "JOIN LopHocPhan l ON k.MaHocPhan = l.MaHocPhan "
                + "WHERE k.MaHocPhan = ? AND k.TrangThai IN ('PUBLISHED', 'CLOSED') "
                + "ORDER BY k.Id DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sinhVienId);
            ps.setLong(2, sinhVienId);
            ps.setString(3, maHocPhan);
            List<KyThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KyThi k = mapRow(rs);
                    k.setSoLuotDaLam(rs.getInt("SoLuotDaLam"));
                    long activeId = rs.getLong("LuotDangLamId");
                    k.setLuotDangLamId(rs.wasNull() ? null : activeId);
                    list.add(k);
                }
            }
            return list;
        }
    }

    public List<KyThi> findAllForStudent(long sinhVienId) throws SQLException {
        String sql = "SELECT k.*, m.TieuDe AS TenMauDe, l.TenLopHocPhan, "
                + "(SELECT COUNT(*) FROM LuotThi lt WHERE lt.KyThiId = k.Id AND lt.SinhVienId = ?) AS SoLuotDaLam, "
                + "(SELECT lt2.Id FROM LuotThi lt2 WHERE lt2.KyThiId = k.Id AND lt2.SinhVienId = ? AND lt2.TrangThai = 'IN_PROGRESS' LIMIT 1) AS LuotDangLamId "
                + "FROM KyThi k "
                + "JOIN DanhSachSinhVien d ON d.MaHocPhan = k.MaHocPhan "
                + "JOIN MauDeThi m ON k.MauDeThiId = m.Id "
                + "JOIN LopHocPhan l ON k.MaHocPhan = l.MaHocPhan "
                + "WHERE d.SinhVienId = ? AND k.TrangThai IN ('PUBLISHED', 'CLOSED') "
                + "ORDER BY COALESCE(k.ThoiGianMo, k.NgayTao) ASC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sinhVienId);
            ps.setLong(2, sinhVienId);
            ps.setLong(3, sinhVienId);
            List<KyThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KyThi k = mapRow(rs);
                    k.setSoLuotDaLam(rs.getInt("SoLuotDaLam"));
                    long activeId = rs.getLong("LuotDangLamId");
                    k.setLuotDangLamId(rs.wasNull() ? null : activeId);
                    list.add(k);
                }
            }
            return list;
        }
    }

    public KyThi findById(long id) throws SQLException {
        String sql = BASE_SELECT + "WHERE k.Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public long insert(KyThi kt) throws SQLException {
        String sql = "INSERT INTO KyThi (MaKyThi, MaHocPhan, MauDeThiId, TieuDe, MoTa, PhamViRutDe, "
                + "TronCauHoi, TronDapAn, ThoiGianMo, ThoiGianDong, ThoiLuongPhut, SoLuotToiDa, "
                + "MatKhauHash, ChinhSachXemDapAn, TrangThai, NguoiTao) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(ps, kt, true);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    public boolean update(KyThi kt) throws SQLException {
        String sql = "UPDATE KyThi SET MaHocPhan = ?, MauDeThiId = ?, TieuDe = ?, MoTa = ?, PhamViRutDe = ?, "
                + "TronCauHoi = ?, TronDapAn = ?, ThoiGianMo = ?, ThoiGianDong = ?, ThoiLuongPhut = ?, "
                + "SoLuotToiDa = ?, MatKhauHash = ?, ChinhSachXemDapAn = ? WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kt.getMaHocPhan());
            ps.setLong(2, kt.getMauDeThiId());
            ps.setString(3, kt.getTieuDe());
            if (kt.getMoTa() == null || kt.getMoTa().isBlank()) ps.setNull(4, Types.VARCHAR);
            else ps.setString(4, kt.getMoTa());
            ps.setString(5, kt.getPhamViRutDe());
            ps.setBoolean(6, kt.isTronCauHoi());
            ps.setBoolean(7, kt.isTronDapAn());
            setTimestamp(ps, 8, kt.getThoiGianMo());
            setTimestamp(ps, 9, kt.getThoiGianDong());
            ps.setInt(10, kt.getThoiLuongPhut());
            ps.setInt(11, kt.getSoLuotToiDa());
            if (kt.getMatKhauHash() == null || kt.getMatKhauHash().isBlank()) ps.setNull(12, Types.VARCHAR);
            else ps.setString(12, kt.getMatKhauHash());
            ps.setString(13, kt.getChinhSachXemDapAn());
            ps.setLong(14, kt.getId());
            return ps.executeUpdate() == 1;
        }
    }

    public void publishWithSharedPool(long kyThiId, List<BoCauHoiKyThi> pool) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM BoCauHoiKyThi WHERE KyThiId = ?")) {
                    ps.setLong(1, kyThiId);
                    ps.executeUpdate();
                }
                if (pool != null && !pool.isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO BoCauHoiKyThi (KyThiId, CauHoiId, PhienBanCauHoiId, ThuTuHienThi) VALUES (?, ?, ?, ?)")) {
                        for (BoCauHoiKyThi item : pool) {
                            ps.setLong(1, kyThiId);
                            ps.setLong(2, item.getCauHoiId());
                            ps.setLong(3, item.getPhienBanCauHoiId());
                            ps.setInt(4, item.getThuTuHienThi());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE KyThi SET TrangThai = 'PUBLISHED' WHERE Id = ?")) {
                    ps.setLong(1, kyThiId);
                    ps.executeUpdate();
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

    public boolean updateTrangThai(long id, String trangThai) throws SQLException {
        String sql = "UPDATE KyThi SET TrangThai = ? WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteDraft(long id) throws SQLException {
        String sql = "DELETE FROM KyThi WHERE Id = ? AND TrangThai = 'DRAFT'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public List<BoCauHoiKyThi> getSharedPool(long kyThiId) throws SQLException {
        String sql = "SELECT * FROM BoCauHoiKyThi WHERE KyThiId = ? ORDER BY ThuTuHienThi";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kyThiId);
            List<BoCauHoiKyThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BoCauHoiKyThi item = new BoCauHoiKyThi();
                    item.setKyThiId(rs.getLong("KyThiId"));
                    item.setCauHoiId(rs.getLong("CauHoiId"));
                    item.setPhienBanCauHoiId(rs.getLong("PhienBanCauHoiId"));
                    item.setThuTuHienThi(rs.getInt("ThuTuHienThi"));
                    list.add(item);
                }
            }
            return list;
        }
    }

    private static void bindFields(PreparedStatement ps, KyThi kt, boolean insert) throws SQLException {
        ps.setString(1, kt.getMaKyThi());
        ps.setString(2, kt.getMaHocPhan());
        ps.setLong(3, kt.getMauDeThiId());
        ps.setString(4, kt.getTieuDe());
        if (kt.getMoTa() == null || kt.getMoTa().isBlank()) ps.setNull(5, Types.VARCHAR);
        else ps.setString(5, kt.getMoTa());
        ps.setString(6, kt.getPhamViRutDe());
        ps.setBoolean(7, kt.isTronCauHoi());
        ps.setBoolean(8, kt.isTronDapAn());
        setTimestamp(ps, 9, kt.getThoiGianMo());
        setTimestamp(ps, 10, kt.getThoiGianDong());
        ps.setInt(11, kt.getThoiLuongPhut());
        ps.setInt(12, kt.getSoLuotToiDa());
        if (kt.getMatKhauHash() == null || kt.getMatKhauHash().isBlank()) ps.setNull(13, Types.VARCHAR);
        else ps.setString(13, kt.getMatKhauHash());
        ps.setString(14, kt.getChinhSachXemDapAn());
        ps.setString(15, kt.getTrangThai());
        if (insert) {
            ps.setLong(16, kt.getNguoiTao());
        }
    }

    private static void setTimestamp(PreparedStatement ps, int index, java.time.LocalDateTime dt) throws SQLException {
        if (dt == null) ps.setNull(index, Types.TIMESTAMP);
        else ps.setTimestamp(index, Timestamp.valueOf(dt));
    }

    private static KyThi mapRow(ResultSet rs) throws SQLException {
        KyThi k = new KyThi();
        k.setId(rs.getLong("Id"));
        k.setMaKyThi(rs.getString("MaKyThi"));
        k.setMaHocPhan(rs.getString("MaHocPhan"));
        k.setMauDeThiId(rs.getLong("MauDeThiId"));
        k.setTieuDe(rs.getString("TieuDe"));
        k.setMoTa(rs.getString("MoTa"));
        k.setPhamViRutDe(rs.getString("PhamViRutDe"));
        k.setTronCauHoi(rs.getBoolean("TronCauHoi"));
        k.setTronDapAn(rs.getBoolean("TronDapAn"));
        Timestamp mo = rs.getTimestamp("ThoiGianMo");
        if (mo != null) k.setThoiGianMo(mo.toLocalDateTime());
        Timestamp dong = rs.getTimestamp("ThoiGianDong");
        if (dong != null) k.setThoiGianDong(dong.toLocalDateTime());
        k.setThoiLuongPhut(rs.getInt("ThoiLuongPhut"));
        k.setSoLuotToiDa(rs.getInt("SoLuotToiDa"));
        k.setMatKhauHash(rs.getString("MatKhauHash"));
        k.setChinhSachXemDapAn(rs.getString("ChinhSachXemDapAn"));
        k.setTrangThai(rs.getString("TrangThai"));
        k.setNguoiTao(rs.getLong("NguoiTao"));
        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        if (ngayTao != null) k.setNgayTao(ngayTao.toLocalDateTime());
        k.setTenMauDe(rs.getString("TenMauDe"));
        k.setTenLopHocPhan(rs.getString("TenLopHocPhan"));
        return k;
    }
}
