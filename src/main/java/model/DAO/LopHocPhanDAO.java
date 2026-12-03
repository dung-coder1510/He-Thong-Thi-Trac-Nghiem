package model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import config.DBContext;
import model.BEAN.DanhSachSinhVien;
import model.BEAN.LopHocPhan;

public class LopHocPhanDAO {

    private static final String BASE_SELECT =
            "SELECT l.*, hp.MaMonHoc, hp.TenHocPhan, kh.TenKhoaHoc, hk.TenHocKy, k.TenKhoa, u.HoTen AS TenGiaoVien, "
            + "(SELECT COUNT(*) FROM DanhSachSinhVien d WHERE d.MaHocPhan = l.MaHocPhan) AS SoSinhVien "
            + "FROM LopHocPhan l "
            + "JOIN HocPhan hp ON l.HocPhanId = hp.Id "
            + "JOIN KhoaHoc kh ON l.KhoaHocId = kh.Id "
            + "JOIN HocKy hk ON l.HocKyId = hk.Id "
            + "JOIN Khoa k ON l.KhoaId = k.Id "
            + "JOIN Users u ON l.GiaoVienId = u.Id ";

    public List<LopHocPhan> search(Long khoaHocId, Long hocKyId, Long khoaId, Long hocPhanId,
                                   String keyword, boolean openOnly) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (openOnly) {
            sql.append(" AND l.TrangThai = 'OPEN'");
        }
        if (khoaHocId != null) {
            sql.append(" AND l.KhoaHocId = ?");
            params.add(khoaHocId);
        }
        if (hocKyId != null) {
            sql.append(" AND l.HocKyId = ?");
            params.add(hocKyId);
        }
        if (khoaId != null) {
            sql.append(" AND l.KhoaId = ?");
            params.add(khoaId);
        }
        if (hocPhanId != null) {
            sql.append(" AND l.HocPhanId = ?");
            params.add(hocPhanId);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (l.MaHocPhan LIKE ? OR l.TenLopHocPhan LIKE ? OR hp.TenHocPhan LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY l.MaHocPhan");

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            return readList(ps);
        }
    }

    public List<LopHocPhan> findByGiaoVien(long giaoVienId) throws SQLException {
        String sql = BASE_SELECT + "WHERE l.GiaoVienId = ? AND l.TrangThai <> 'ARCHIVED' ORDER BY l.MaHocPhan";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, giaoVienId);
            return readList(ps);
        }
    }

    public List<LopHocPhan> findBySinhVien(long sinhVienId) throws SQLException {
        String sql = BASE_SELECT
                + "JOIN DanhSachSinhVien dssv ON dssv.MaHocPhan = l.MaHocPhan "
                + "WHERE dssv.SinhVienId = ? AND l.TrangThai <> 'ARCHIVED' ORDER BY l.MaHocPhan";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sinhVienId);
            return readList(ps);
        }
    }

    public LopHocPhan findByMaHocPhan(String maHocPhan) throws SQLException {
        String sql = BASE_SELECT + "WHERE l.MaHocPhan = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHocPhan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean insert(LopHocPhan lop) throws SQLException {
        String sql = "INSERT INTO LopHocPhan (MaHocPhan, TenLopHocPhan, HocPhanId, KhoaHocId, HocKyId, KhoaId, GiaoVienId, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lop.getMaHocPhan());
            ps.setString(2, lop.getTenLopHocPhan());
            ps.setLong(3, lop.getHocPhanId());
            ps.setLong(4, lop.getKhoaHocId());
            ps.setLong(5, lop.getHocKyId());
            ps.setLong(6, lop.getKhoaId());
            ps.setLong(7, lop.getGiaoVienId());
            ps.setString(8, lop.getTrangThai() == null ? "OPEN" : lop.getTrangThai());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean updateTrangThai(String maHocPhan, String trangThai) throws SQLException {
        String sql = "UPDATE LopHocPhan SET TrangThai = ? WHERE MaHocPhan = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setString(2, maHocPhan);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean isStudentEnrolled(String maHocPhan, long sinhVienId) throws SQLException {
        String sql = "SELECT 1 FROM DanhSachSinhVien WHERE MaHocPhan = ? AND SinhVienId = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHocPhan);
            ps.setLong(2, sinhVienId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<DanhSachSinhVien> getDanhSachSinhVien(String maHocPhan) throws SQLException {
        String sql = "SELECT d.*, u.Username, u.HoTen, u.MaSoSinhVien, u.Email "
                + "FROM DanhSachSinhVien d JOIN Users u ON d.SinhVienId = u.Id "
                + "WHERE d.MaHocPhan = ? ORDER BY u.HoTen, u.MaSoSinhVien";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHocPhan);
            List<DanhSachSinhVien> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DanhSachSinhVien item = new DanhSachSinhVien();
                    item.setMaHocPhan(rs.getString("MaHocPhan"));
                    item.setSinhVienId(rs.getLong("SinhVienId"));
                    item.setNguoiThem(rs.getLong("NguoiThem"));
                    Timestamp ts = rs.getTimestamp("NgayThamGia");
                    if (ts != null) item.setNgayThamGia(ts.toLocalDateTime());
                    item.setUsername(rs.getString("Username"));
                    item.setHoTen(rs.getString("HoTen"));
                    item.setMaSoSinhVien(rs.getString("MaSoSinhVien"));
                    item.setEmail(rs.getString("Email"));
                    list.add(item);
                }
            }
            return list;
        }
    }

    public boolean addSinhVien(String maHocPhan, long sinhVienId, long nguoiThem) throws SQLException {
        String sql = "INSERT INTO DanhSachSinhVien (MaHocPhan, SinhVienId, NguoiThem) VALUES (?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHocPhan);
            ps.setLong(2, sinhVienId);
            ps.setLong(3, nguoiThem);
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean removeSinhVien(String maHocPhan, long sinhVienId) throws SQLException {
        String sql = "DELETE FROM DanhSachSinhVien WHERE MaHocPhan = ? AND SinhVienId = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHocPhan);
            ps.setLong(2, sinhVienId);
            return ps.executeUpdate() == 1;
        }
    }

    private static List<LopHocPhan> readList(PreparedStatement ps) throws SQLException {
        List<LopHocPhan> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private static LopHocPhan mapRow(ResultSet rs) throws SQLException {
        LopHocPhan l = new LopHocPhan();
        l.setMaHocPhan(rs.getString("MaHocPhan"));
        l.setTenLopHocPhan(rs.getString("TenLopHocPhan"));
        l.setHocPhanId(rs.getLong("HocPhanId"));
        l.setKhoaHocId(rs.getLong("KhoaHocId"));
        l.setHocKyId(rs.getLong("HocKyId"));
        l.setKhoaId(rs.getLong("KhoaId"));
        l.setGiaoVienId(rs.getLong("GiaoVienId"));
        l.setTrangThai(rs.getString("TrangThai"));
        Timestamp ts = rs.getTimestamp("NgayTao");
        if (ts != null) l.setNgayTao(ts.toLocalDateTime());
        l.setMaMonHoc(rs.getString("MaMonHoc"));
        l.setTenHocPhan(rs.getString("TenHocPhan"));
        l.setTenKhoaHoc(rs.getString("TenKhoaHoc"));
        l.setTenHocKy(rs.getString("TenHocKy"));
        l.setTenKhoa(rs.getString("TenKhoa"));
        l.setTenGiaoVien(rs.getString("TenGiaoVien"));
        l.setSoSinhVien(rs.getInt("SoSinhVien"));
        return l;
    }
}
