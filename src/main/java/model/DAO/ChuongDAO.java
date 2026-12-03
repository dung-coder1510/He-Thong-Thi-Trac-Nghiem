package model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

import config.DBContext;
import model.BEAN.Chuong;

public class ChuongDAO {

    public List<Chuong> findByHocPhan(long hocPhanId, boolean activeOnly) throws SQLException {
        String sql = "SELECT c.*, hp.TenHocPhan FROM Chuong c JOIN HocPhan hp ON c.HocPhanId = hp.Id "
                + "WHERE c.HocPhanId = ?" + (activeOnly ? " AND c.DangHoatDong = 1" : "")
                + " ORDER BY c.ThuTuChuong, c.Id";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, hocPhanId);
            List<Chuong> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        }
    }

    public Chuong findById(long id) throws SQLException {
        String sql = "SELECT c.*, hp.TenHocPhan FROM Chuong c JOIN HocPhan hp ON c.HocPhanId = hp.Id WHERE c.Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public boolean insert(Chuong c) throws SQLException {
        String sql = "INSERT INTO Chuong (HocPhanId, TenChuong, ThuTuChuong, DangHoatDong) VALUES (?, ?, ?, 1)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, c.getHocPhanId());
            ps.setString(2, c.getTenChuong());
            ps.setInt(3, c.getThuTuChuong());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean toggleActive(long id) throws SQLException {
        String sql = "UPDATE Chuong SET DangHoatDong = IF(DangHoatDong = 1, 0, 1) WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private static Chuong mapRow(ResultSet rs) throws SQLException {
        Chuong c = new Chuong();
        c.setId(rs.getLong("Id"));
        c.setHocPhanId(rs.getLong("HocPhanId"));
        c.setTenChuong(rs.getString("TenChuong"));
        c.setThuTuChuong(rs.getInt("ThuTuChuong"));
        c.setDangHoatDong(rs.getBoolean("DangHoatDong"));
        c.setTenHocPhan(rs.getString("TenHocPhan"));
        return c;
    }
}
