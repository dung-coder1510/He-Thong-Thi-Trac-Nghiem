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
import model.BEAN.CauHoiMauDe;
import model.BEAN.MauDeThi;
import model.BEAN.QuyTacMaTranDe;

public class MauDeThiDAO {

    private static final String BASE_SELECT =
            "SELECT m.*, hp.TenHocPhan, u.HoTen AS TenNguoiTao "
            + "FROM MauDeThi m "
            + "JOIN HocPhan hp ON m.HocPhanId = hp.Id "
            + "JOIN Users u ON m.NguoiTao = u.Id ";

    public List<MauDeThi> search(Long hocPhanId, String cheDo, long userId, boolean isAdmin) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE m.NgayLuuTru IS NULL");
        List<Object> params = new ArrayList<>();
        if (!isAdmin) {
            sql.append(" AND (m.PhamViChiaSe = 'SHARED' OR m.NguoiTao = ?)");
            params.add(userId);
        }
        if (hocPhanId != null) {
            sql.append(" AND m.HocPhanId = ?");
            params.add(hocPhanId);
        }
        if (cheDo != null && !cheDo.isBlank()) {
            sql.append(" AND m.CheDoTaoDe = ?");
            params.add(cheDo);
        }
        sql.append(" ORDER BY m.Id DESC");

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<MauDeThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            for (MauDeThi m : list) {
                m.setCauHoiList(findTemplateQuestions(conn, m.getId()));
                m.setQuyTacList(findTemplateRules(conn, m.getId()));
            }
            return list;
        }
    }

    public List<MauDeThi> findReadyByHocPhan(long hocPhanId, long teacherId) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE m.HocPhanId = ? AND m.NgayLuuTru IS NULL AND m.TrangThai = 'READY' "
                + "AND (m.PhamViChiaSe = 'SHARED' OR m.NguoiTao = ?) ORDER BY m.Id DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, hocPhanId);
            ps.setLong(2, teacherId);
            List<MauDeThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        }
    }

    public MauDeThi findById(long id) throws SQLException {
        String sql = BASE_SELECT + "WHERE m.Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                MauDeThi m = mapRow(rs);
                m.setCauHoiList(findTemplateQuestions(conn, m.getId()));
                m.setQuyTacList(findTemplateRules(conn, m.getId()));
                return m;
            }
        }
    }

    public long save(MauDeThi mauDe, List<CauHoiMauDe> cauHoiList, List<QuyTacMaTranDe> ruleList)
            throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long id = mauDe.getId();
                if (id == 0) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO MauDeThi (HocPhanId, TieuDe, MoTa, CheDoTaoDe, PhamViChiaSe, TrangThai, NguoiTao) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                        ps.setLong(1, mauDe.getHocPhanId());
                        ps.setString(2, mauDe.getTieuDe());
                        if (mauDe.getMoTa() == null || mauDe.getMoTa().isBlank()) ps.setNull(3, Types.VARCHAR);
                        else ps.setString(3, mauDe.getMoTa());
                        ps.setString(4, mauDe.getCheDoTaoDe());
                        ps.setString(5, mauDe.getPhamViChiaSe());
                        ps.setString(6, mauDe.getTrangThai());
                        ps.setLong(7, mauDe.getNguoiTao());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            id = keys.getLong(1);
                        }
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE MauDeThi SET TieuDe = ?, MoTa = ?, CheDoTaoDe = ?, PhamViChiaSe = ?, TrangThai = ? "
                            + "WHERE Id = ?")) {
                        ps.setString(1, mauDe.getTieuDe());
                        if (mauDe.getMoTa() == null || mauDe.getMoTa().isBlank()) ps.setNull(2, Types.VARCHAR);
                        else ps.setString(2, mauDe.getMoTa());
                        ps.setString(3, mauDe.getCheDoTaoDe());
                        ps.setString(4, mauDe.getPhamViChiaSe());
                        ps.setString(5, mauDe.getTrangThai());
                        ps.setLong(6, id);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "DELETE FROM CauHoiMauDe WHERE MauDeThiId = ?")) {
                        ps.setLong(1, id);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "DELETE FROM QuyTacMaTranDe WHERE MauDeThiId = ?")) {
                        ps.setLong(1, id);
                        ps.executeUpdate();
                    }
                }

                if (cauHoiList != null && !cauHoiList.isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO CauHoiMauDe (MauDeThiId, CauHoiId, LoaiQuyTac, ThuTuHienThi) VALUES (?, ?, ?, ?)")) {
                        for (CauHoiMauDe item : cauHoiList) {
                            ps.setLong(1, id);
                            ps.setLong(2, item.getCauHoiId());
                            ps.setString(3, item.getLoaiQuyTac());
                            if (item.getThuTuHienThi() == null) ps.setNull(4, Types.SMALLINT);
                            else ps.setInt(4, item.getThuTuHienThi());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }

                if (ruleList != null && !ruleList.isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO QuyTacMaTranDe (MauDeThiId, ChuongId, DoKho, SoLuongCau) VALUES (?, ?, ?, ?)")) {
                        for (QuyTacMaTranDe r : ruleList) {
                            ps.setLong(1, id);
                            if (r.getChuongId() == null) ps.setNull(2, Types.BIGINT);
                            else ps.setLong(2, r.getChuongId());
                            if (r.getDoKho() == null || r.getDoKho().isBlank()) ps.setNull(3, Types.VARCHAR);
                            else ps.setString(3, r.getDoKho());
                            ps.setInt(4, r.getSoLuongCau());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }

                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean softDelete(long id) throws SQLException {
        String sql = "UPDATE MauDeThi SET NgayLuuTru = NOW() WHERE Id = ? AND NgayLuuTru IS NULL";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private static List<CauHoiMauDe> findTemplateQuestions(Connection conn, long mauDeId) throws SQLException {
        String sql = "SELECT chmd.*, pb.NoiDung, pb.DoKho, c.TenChuong "
                + "FROM CauHoiMauDe chmd "
                + "JOIN CauHoi ch ON chmd.CauHoiId = ch.Id "
                + "JOIN PhienBanCauHoi pb ON pb.CauHoiId = ch.Id "
                + "AND pb.SoPhienBan = (SELECT MAX(pb2.SoPhienBan) FROM PhienBanCauHoi pb2 WHERE pb2.CauHoiId = ch.Id) "
                + "LEFT JOIN Chuong c ON pb.ChuongId = c.Id "
                + "WHERE chmd.MauDeThiId = ? ORDER BY chmd.LoaiQuyTac, chmd.ThuTuHienThi, chmd.CauHoiId";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, mauDeId);
            List<CauHoiMauDe> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CauHoiMauDe item = new CauHoiMauDe();
                    item.setMauDeThiId(rs.getLong("MauDeThiId"));
                    item.setCauHoiId(rs.getLong("CauHoiId"));
                    item.setLoaiQuyTac(rs.getString("LoaiQuyTac"));
                    int thuTu = rs.getInt("ThuTuHienThi");
                    item.setThuTuHienThi(rs.wasNull() ? null : thuTu);
                    item.setNoiDungCauHoi(rs.getString("NoiDung"));
                    item.setDoKho(rs.getString("DoKho"));
                    item.setTenChuong(rs.getString("TenChuong"));
                    list.add(item);
                }
            }
            return list;
        }
    }

    private static List<QuyTacMaTranDe> findTemplateRules(Connection conn, long mauDeId) throws SQLException {
        String sql = "SELECT r.*, c.TenChuong FROM QuyTacMaTranDe r "
                + "LEFT JOIN Chuong c ON r.ChuongId = c.Id WHERE r.MauDeThiId = ? ORDER BY r.Id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, mauDeId);
            List<QuyTacMaTranDe> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    QuyTacMaTranDe r = new QuyTacMaTranDe();
                    r.setId(rs.getLong("Id"));
                    r.setMauDeThiId(rs.getLong("MauDeThiId"));
                    long chuongId = rs.getLong("ChuongId");
                    r.setChuongId(rs.wasNull() ? null : chuongId);
                    r.setDoKho(rs.getString("DoKho"));
                    r.setSoLuongCau(rs.getInt("SoLuongCau"));
                    r.setTenChuong(rs.getString("TenChuong"));
                    list.add(r);
                }
            }
            return list;
        }
    }

    private static MauDeThi mapRow(ResultSet rs) throws SQLException {
        MauDeThi m = new MauDeThi();
        m.setId(rs.getLong("Id"));
        m.setHocPhanId(rs.getLong("HocPhanId"));
        m.setTieuDe(rs.getString("TieuDe"));
        m.setMoTa(rs.getString("MoTa"));
        m.setCheDoTaoDe(rs.getString("CheDoTaoDe"));
        m.setPhamViChiaSe(rs.getString("PhamViChiaSe"));
        m.setTrangThai(rs.getString("TrangThai"));
        m.setNguoiTao(rs.getLong("NguoiTao"));
        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        if (ngayTao != null) m.setNgayTao(ngayTao.toLocalDateTime());
        Timestamp ngayLuuTru = rs.getTimestamp("NgayLuuTru");
        if (ngayLuuTru != null) m.setNgayLuuTru(ngayLuuTru.toLocalDateTime());
        m.setTenHocPhan(rs.getString("TenHocPhan"));
        m.setTenNguoiTao(rs.getString("TenNguoiTao"));
        return m;
    }
}
