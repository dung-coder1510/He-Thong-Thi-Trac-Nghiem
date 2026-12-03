package model.DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import config.DBContext;
import model.BEAN.HocKy;
import model.BEAN.HocPhan;
import model.BEAN.Khoa;
import model.BEAN.KhoaHoc;

public class HocVuDAO {

    public List<KhoaHoc> findAllKhoaHoc(boolean activeOnly) throws SQLException {
        String sql = "SELECT * FROM KhoaHoc" + (activeOnly ? " WHERE DangHoatDong = 1" : "") + " ORDER BY Id DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<KhoaHoc> list = new ArrayList<>();
            while (rs.next()) {
                KhoaHoc k = new KhoaHoc();
                k.setId(rs.getLong("Id"));
                k.setMaKhoaHoc(rs.getString("MaKhoaHoc"));
                k.setTenKhoaHoc(rs.getString("TenKhoaHoc"));
                k.setDangHoatDong(rs.getBoolean("DangHoatDong"));
                list.add(k);
            }
            return list;
        }
    }

    public boolean insertKhoaHoc(KhoaHoc item) throws SQLException {
        String sql = "INSERT INTO KhoaHoc (MaKhoaHoc, TenKhoaHoc, DangHoatDong) VALUES (?, ?, 1)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getMaKhoaHoc());
            ps.setString(2, item.getTenKhoaHoc());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean toggleKhoaHoc(long id) throws SQLException {
        return toggleActive("KhoaHoc", id);
    }

    public List<HocKy> findAllHocKy(boolean activeOnly) throws SQLException {
        String sql = "SELECT hk.*, kh.TenKhoaHoc FROM HocKy hk JOIN KhoaHoc kh ON hk.KhoaHocId = kh.Id"
                + (activeOnly ? " WHERE hk.DangHoatDong = 1 AND kh.DangHoatDong = 1" : "")
                + " ORDER BY hk.Id DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<HocKy> list = new ArrayList<>();
            while (rs.next()) {
                HocKy hk = new HocKy();
                hk.setId(rs.getLong("Id"));
                hk.setKhoaHocId(rs.getLong("KhoaHocId"));
                hk.setMaHocKy(rs.getString("MaHocKy"));
                hk.setTenHocKy(rs.getString("TenHocKy"));
                Date bd = rs.getDate("NgayBatDau");
                Date kt = rs.getDate("NgayKetThuc");
                if (bd != null) hk.setNgayBatDau(bd.toLocalDate());
                if (kt != null) hk.setNgayKetThuc(kt.toLocalDate());
                hk.setDangHoatDong(rs.getBoolean("DangHoatDong"));
                hk.setTenKhoaHoc(rs.getString("TenKhoaHoc"));
                list.add(hk);
            }
            return list;
        }
    }

    public boolean insertHocKy(HocKy item) throws SQLException {
        String sql = "INSERT INTO HocKy (KhoaHocId, MaHocKy, TenHocKy, NgayBatDau, NgayKetThuc, DangHoatDong) "
                + "VALUES (?, ?, ?, ?, ?, 1)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.getKhoaHocId());
            ps.setString(2, item.getMaHocKy());
            ps.setString(3, item.getTenHocKy());
            if (item.getNgayBatDau() == null) ps.setNull(4, Types.DATE);
            else ps.setDate(4, Date.valueOf(item.getNgayBatDau()));
            if (item.getNgayKetThuc() == null) ps.setNull(5, Types.DATE);
            else ps.setDate(5, Date.valueOf(item.getNgayKetThuc()));
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean toggleHocKy(long id) throws SQLException {
        return toggleActive("HocKy", id);
    }

    public List<Khoa> findAllKhoa(boolean activeOnly) throws SQLException {
        String sql = "SELECT * FROM Khoa" + (activeOnly ? " WHERE DangHoatDong = 1" : "") + " ORDER BY TenKhoa";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Khoa> list = new ArrayList<>();
            while (rs.next()) {
                Khoa k = new Khoa();
                k.setId(rs.getLong("Id"));
                k.setMaKhoa(rs.getString("MaKhoa"));
                k.setTenKhoa(rs.getString("TenKhoa"));
                k.setDangHoatDong(rs.getBoolean("DangHoatDong"));
                list.add(k);
            }
            return list;
        }
    }

    public boolean insertKhoa(Khoa item) throws SQLException {
        String sql = "INSERT INTO Khoa (MaKhoa, TenKhoa, DangHoatDong) VALUES (?, ?, 1)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getMaKhoa());
            ps.setString(2, item.getTenKhoa());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean toggleKhoa(long id) throws SQLException {
        return toggleActive("Khoa", id);
    }

    public List<HocPhan> findAllHocPhan(boolean activeOnly) throws SQLException {
        String sql = "SELECT hp.*, k.TenKhoa FROM HocPhan hp JOIN Khoa k ON hp.KhoaId = k.Id"
                + (activeOnly ? " WHERE hp.DangHoatDong = 1 AND k.DangHoatDong = 1" : "")
                + " ORDER BY hp.TenHocPhan";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<HocPhan> list = new ArrayList<>();
            while (rs.next()) {
                HocPhan hp = new HocPhan();
                hp.setId(rs.getLong("Id"));
                hp.setMaMonHoc(rs.getString("MaMonHoc"));
                hp.setTenHocPhan(rs.getString("TenHocPhan"));
                hp.setKhoaId(rs.getLong("KhoaId"));
                hp.setSoTinChi(rs.getInt("SoTinChi"));
                hp.setDangHoatDong(rs.getBoolean("DangHoatDong"));
                hp.setTenKhoa(rs.getString("TenKhoa"));
                list.add(hp);
            }
            return list;
        }
    }

    public List<HocPhan> findHocPhanByGiaoVien(long giaoVienId) throws SQLException {
        String sql = "SELECT DISTINCT hp.*, k.TenKhoa FROM HocPhan hp "
                + "JOIN Khoa k ON hp.KhoaId = k.Id "
                + "JOIN LopHocPhan l ON l.HocPhanId = hp.Id "
                + "WHERE l.GiaoVienId = ? AND hp.DangHoatDong = 1 ORDER BY hp.TenHocPhan";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, giaoVienId);
            List<HocPhan> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HocPhan hp = new HocPhan();
                    hp.setId(rs.getLong("Id"));
                    hp.setMaMonHoc(rs.getString("MaMonHoc"));
                    hp.setTenHocPhan(rs.getString("TenHocPhan"));
                    hp.setKhoaId(rs.getLong("KhoaId"));
                    hp.setSoTinChi(rs.getInt("SoTinChi"));
                    hp.setDangHoatDong(rs.getBoolean("DangHoatDong"));
                    hp.setTenKhoa(rs.getString("TenKhoa"));
                    list.add(hp);
                }
            }
            return list;
        }
    }

    public boolean insertHocPhan(HocPhan item) throws SQLException {
        String sql = "INSERT INTO HocPhan (MaMonHoc, TenHocPhan, KhoaId, SoTinChi, DangHoatDong) VALUES (?, ?, ?, ?, 1)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getMaMonHoc());
            ps.setString(2, item.getTenHocPhan());
            ps.setLong(3, item.getKhoaId());
            ps.setInt(4, item.getSoTinChi());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean toggleHocPhan(long id) throws SQLException {
        return toggleActive("HocPhan", id);
    }

    private boolean toggleActive(String table, long id) throws SQLException {
        String sql = "UPDATE " + table + " SET DangHoatDong = IF(DangHoatDong = 1, 0, 1) WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
