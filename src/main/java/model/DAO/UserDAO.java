package model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import config.DBContext;
import model.BEAN.User;

public class UserDAO {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM Users WHERE Username = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public User findById(long id) throws SQLException {
        String sql = "SELECT * FROM Users WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public User findByMaSoSinhVien(String mssv) throws SQLException {
        String sql = "SELECT * FROM Users WHERE MaSoSinhVien = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mssv);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<User> search(String keyword, String vaiTro) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM Users WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (Username LIKE ? OR HoTen LIKE ? OR MaSoSinhVien LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (vaiTro != null && !vaiTro.isBlank()) {
            sql.append(" AND VaiTro = ?");
            params.add(vaiTro.trim());
        }
        sql.append(" ORDER BY Id DESC");

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<User> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        }
    }

    public List<User> findByRole(String vaiTro) throws SQLException {
        String sql = "SELECT * FROM Users WHERE VaiTro = ? AND TrangThai = 'ACTIVE' ORDER BY HoTen, Username";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vaiTro);
            List<User> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        }
    }

    public Long insert(User user) throws SQLException {
        String sql = "INSERT INTO Users (Username, PasswordHash, HoTen, MaSoSinhVien, Email, VaiTro, TrangThai, NguoiTao) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getHoTen());
            if (user.getMaSoSinhVien() == null || user.getMaSoSinhVien().isBlank()) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, user.getMaSoSinhVien());
            }
            if (user.getEmail() == null || user.getEmail().isBlank()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, user.getEmail());
            }
            ps.setString(6, user.getVaiTro());
            ps.setString(7, user.getTrangThai() == null ? "ACTIVE" : user.getTrangThai());
            if (user.getNguoiTao() == null) {
                ps.setNull(8, Types.BIGINT);
            } else {
                ps.setLong(8, user.getNguoiTao());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : null;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            return null;
        }
    }

    public boolean update(User user) throws SQLException {
        String sql = "UPDATE Users SET HoTen = ?, MaSoSinhVien = ?, Email = ?, VaiTro = ?, TrangThai = ? WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getHoTen());
            if (user.getMaSoSinhVien() == null || user.getMaSoSinhVien().isBlank()) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, user.getMaSoSinhVien());
            }
            if (user.getEmail() == null || user.getEmail().isBlank()) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, user.getEmail());
            }
            ps.setString(4, user.getVaiTro());
            ps.setString(5, user.getTrangThai());
            ps.setLong(6, user.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    public boolean updatePassword(long id, String passwordHash) throws SQLException {
        String sql = "UPDATE Users SET PasswordHash = ? WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean toggleStatus(long id) throws SQLException {
        String sql = "UPDATE Users SET TrangThai = IF(TrangThai='ACTIVE','LOCKED','ACTIVE') WHERE Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private static User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("Id"));
        u.setUsername(rs.getString("Username"));
        u.setPasswordHash(rs.getString("PasswordHash"));
        u.setHoTen(rs.getString("HoTen"));
        u.setMaSoSinhVien(rs.getString("MaSoSinhVien"));
        u.setEmail(rs.getString("Email"));
        u.setVaiTro(rs.getString("VaiTro"));
        u.setTrangThai(rs.getString("TrangThai"));
        long nguoiTao = rs.getLong("NguoiTao");
        u.setNguoiTao(rs.wasNull() ? null : nguoiTao);
        Timestamp ts = rs.getTimestamp("NgayTao");
        if (ts != null) {
            u.setNgayTao(ts.toLocalDateTime());
        }
        return u;
    }
}
