package model.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import config.DBContext;
import model.BEAN.CauHoi;
import model.BEAN.PhienBanCauHoi;
import model.BEAN.PhuongAnTraLoi;

public class CauHoiDAO {

    private static final String LATEST_JOIN =
            "SELECT ch.*, pb.Id AS PbId, pb.SoPhienBan, pb.ChuongId, pb.DoKho, pb.LoaiCauHoi, "
            + "pb.NoiDung, pb.GiaiThich, pb.TrangThai, pb.NguoiTao AS PbNguoiTao, pb.NgayTao AS PbNgayTao, "
            + "hp.TenHocPhan, c.TenChuong, u.HoTen AS TenNguoiTao "
            + "FROM CauHoi ch "
            + "JOIN PhienBanCauHoi pb ON pb.CauHoiId = ch.Id "
            + "AND pb.SoPhienBan = (SELECT MAX(pb2.SoPhienBan) FROM PhienBanCauHoi pb2 WHERE pb2.CauHoiId = ch.Id) "
            + "JOIN HocPhan hp ON ch.HocPhanId = hp.Id "
            + "LEFT JOIN Chuong c ON pb.ChuongId = c.Id "
            + "JOIN Users u ON ch.NguoiTao = u.Id ";

    public List<CauHoi> search(Long hocPhanId, Long chuongId, String doKho, String keyword,
                               long userId, boolean isAdmin) throws SQLException {
        StringBuilder sql = new StringBuilder(LATEST_JOIN + "WHERE ch.NgayLuuTru IS NULL");
        List<Object> params = new ArrayList<>();
        if (!isAdmin) {
            sql.append(" AND (ch.PhamViChiaSe = 'SHARED' OR ch.NguoiTao = ?)");
            params.add(userId);
        }
        if (hocPhanId != null) {
            sql.append(" AND ch.HocPhanId = ?");
            params.add(hocPhanId);
        }
        if (chuongId != null) {
            sql.append(" AND pb.ChuongId = ?");
            params.add(chuongId);
        }
        if (doKho != null && !doKho.isBlank()) {
            sql.append(" AND pb.DoKho = ?");
            params.add(doKho.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND pb.NoiDung LIKE ?");
            params.add("%" + keyword.trim() + "%");
        }
        sql.append(" ORDER BY ch.Id DESC");

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<CauHoi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQuestion(rs));
                }
            }
            for (CauHoi ch : list) {
                ch.setPhuongAnList(findOptions(conn, ch.getPhienBanHienTai().getId()));
            }
            return list;
        }
    }

    public CauHoi findById(long cauHoiId) throws SQLException {
        String sql = LATEST_JOIN + "WHERE ch.Id = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cauHoiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                CauHoi ch = mapQuestion(rs);
                ch.setPhuongAnList(findOptions(conn, ch.getPhienBanHienTai().getId()));
                return ch;
            }
        }
    }

    public long createQuestion(long hocPhanId, String phamViChiaSe, long nguoiTao,
                               PhienBanCauHoi pb, List<PhuongAnTraLoi> options) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long cauHoiId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO CauHoi (HocPhanId, PhamViChiaSe, NguoiTao) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, hocPhanId);
                    ps.setString(2, phamViChiaSe);
                    ps.setLong(3, nguoiTao);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        cauHoiId = keys.getLong(1);
                    }
                }
                insertVersionAndOptions(conn, cauHoiId, 1, nguoiTao, pb, options);
                conn.commit();
                return cauHoiId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void createNewVersion(long cauHoiId, String phamViChiaSe, long nguoiSua,
                                 PhienBanCauHoi pb, List<PhuongAnTraLoi> options) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE CauHoi SET PhamViChiaSe = ? WHERE Id = ?")) {
                    ps.setString(1, phamViChiaSe);
                    ps.setLong(2, cauHoiId);
                    ps.executeUpdate();
                }
                int nextVersion = 1;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COALESCE(MAX(SoPhienBan), 0) + 1 FROM PhienBanCauHoi WHERE CauHoiId = ?")) {
                    ps.setLong(1, cauHoiId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) nextVersion = rs.getInt(1);
                    }
                }
                insertVersionAndOptions(conn, cauHoiId, nextVersion, nguoiSua, pb, options);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean softDelete(long cauHoiId) throws SQLException {
        String sql = "UPDATE CauHoi SET NgayLuuTru = NOW() WHERE Id = ? AND NgayLuuTru IS NULL";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cauHoiId);
            return ps.executeUpdate() == 1;
        }
    }

    public int countEligibleForDraw(long hocPhanId, Long chuongId, String doKho,
                                    Set<Long> excludedIds, long teacherId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM CauHoi ch "
                + "JOIN PhienBanCauHoi pb ON pb.CauHoiId = ch.Id "
                + "AND pb.SoPhienBan = (SELECT MAX(pb2.SoPhienBan) FROM PhienBanCauHoi pb2 WHERE pb2.CauHoiId = ch.Id) "
                + "WHERE ch.HocPhanId = ? AND ch.NgayLuuTru IS NULL AND pb.TrangThai = 'READY' "
                + "AND (ch.PhamViChiaSe = 'SHARED' OR ch.NguoiTao = ?)");
        List<Object> params = new ArrayList<>();
        params.add(hocPhanId);
        params.add(teacherId);
        appendMatrixFilters(sql, params, chuongId, doKho, excludedIds);

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<CauHoi> findEligibleForDraw(long hocPhanId, Long chuongId, String doKho,
                                            Set<Long> excludedIds, int limit, long teacherId) throws SQLException {
        StringBuilder sql = new StringBuilder(LATEST_JOIN
                + "WHERE ch.HocPhanId = ? AND ch.NgayLuuTru IS NULL AND pb.TrangThai = 'READY' "
                + "AND (ch.PhamViChiaSe = 'SHARED' OR ch.NguoiTao = ?)");
        List<Object> params = new ArrayList<>();
        params.add(hocPhanId);
        params.add(teacherId);
        appendMatrixFilters(sql, params, chuongId, doKho, excludedIds);
        sql.append(" ORDER BY RAND() LIMIT ?");
        params.add(limit);

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            List<CauHoi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQuestion(rs));
                }
            }
            for (CauHoi ch : list) {
                ch.setPhuongAnList(findOptions(conn, ch.getPhienBanHienTai().getId()));
            }
            return list;
        }
    }

    private static void appendMatrixFilters(StringBuilder sql, List<Object> params,
                                            Long chuongId, String doKho, Set<Long> excludedIds) {
        if (chuongId != null) {
            sql.append(" AND pb.ChuongId = ?");
            params.add(chuongId);
        }
        if (doKho != null && !doKho.isBlank()) {
            sql.append(" AND pb.DoKho = ?");
            params.add(doKho);
        }
        if (excludedIds != null && !excludedIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(excludedIds.size(), "?"));
            sql.append(" AND ch.Id NOT IN (").append(placeholders).append(")");
            params.addAll(excludedIds);
        }
    }

    private static void insertVersionAndOptions(Connection conn, long cauHoiId, int versionNo, long nguoiTao,
                                                PhienBanCauHoi pb, List<PhuongAnTraLoi> options) throws SQLException {
        long pbId;
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO PhienBanCauHoi (CauHoiId, SoPhienBan, ChuongId, DoKho, LoaiCauHoi, NoiDung, GiaiThich, TrangThai, NguoiTao) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cauHoiId);
            ps.setInt(2, versionNo);
            if (pb.getChuongId() == null) ps.setNull(3, Types.BIGINT);
            else ps.setLong(3, pb.getChuongId());
            ps.setString(4, pb.getDoKho());
            ps.setString(5, pb.getLoaiCauHoi());
            ps.setString(6, pb.getNoiDung());
            if (pb.getGiaiThich() == null || pb.getGiaiThich().isBlank()) ps.setNull(7, Types.VARCHAR);
            else ps.setString(7, pb.getGiaiThich());
            ps.setString(8, pb.getTrangThai() == null ? "READY" : pb.getTrangThai());
            ps.setLong(9, nguoiTao);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                pbId = keys.getLong(1);
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO PhuongAnTraLoi (PhienBanCauHoiId, NoiDung, ThuTuHienThi, LaDapAnDung) VALUES (?, ?, ?, ?)")) {
            int order = 1;
            for (PhuongAnTraLoi opt : options) {
                ps.setLong(1, pbId);
                ps.setString(2, opt.getNoiDung());
                ps.setInt(3, order++);
                ps.setBoolean(4, opt.isLaDapAnDung());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<PhuongAnTraLoi> findOptionsByVersion(long phienBanId) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            return findOptions(conn, phienBanId);
        }
    }

    public static List<PhuongAnTraLoi> findOptions(Connection conn, long phienBanId) throws SQLException {
        String sql = "SELECT * FROM PhuongAnTraLoi WHERE PhienBanCauHoiId = ? ORDER BY ThuTuHienThi";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, phienBanId);
            List<PhuongAnTraLoi> options = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PhuongAnTraLoi opt = new PhuongAnTraLoi();
                    opt.setId(rs.getLong("Id"));
                    opt.setPhienBanCauHoiId(rs.getLong("PhienBanCauHoiId"));
                    opt.setNoiDung(rs.getString("NoiDung"));
                    opt.setThuTuHienThi(rs.getInt("ThuTuHienThi"));
                    opt.setLaDapAnDung(rs.getBoolean("LaDapAnDung"));
                    options.add(opt);
                }
            }
            return options;
        }
    }

    private static CauHoi mapQuestion(ResultSet rs) throws SQLException {
        CauHoi ch = new CauHoi();
        ch.setId(rs.getLong("Id"));
        ch.setHocPhanId(rs.getLong("HocPhanId"));
        ch.setPhamViChiaSe(rs.getString("PhamViChiaSe"));
        ch.setNguoiTao(rs.getLong("NguoiTao"));
        Timestamp ngayTao = rs.getTimestamp("NgayTao");
        if (ngayTao != null) ch.setNgayTao(ngayTao.toLocalDateTime());
        Timestamp ngayLuuTru = rs.getTimestamp("NgayLuuTru");
        if (ngayLuuTru != null) ch.setNgayLuuTru(ngayLuuTru.toLocalDateTime());
        ch.setTenHocPhan(rs.getString("TenHocPhan"));
        ch.setTenChuong(rs.getString("TenChuong"));
        ch.setTenNguoiTao(rs.getString("TenNguoiTao"));

        PhienBanCauHoi pb = new PhienBanCauHoi();
        pb.setId(rs.getLong("PbId"));
        pb.setCauHoiId(ch.getId());
        pb.setSoPhienBan(rs.getInt("SoPhienBan"));
        long chuongId = rs.getLong("ChuongId");
        pb.setChuongId(rs.wasNull() ? null : chuongId);
        pb.setDoKho(rs.getString("DoKho"));
        pb.setLoaiCauHoi(rs.getString("LoaiCauHoi"));
        pb.setNoiDung(rs.getString("NoiDung"));
        pb.setGiaiThich(rs.getString("GiaiThich"));
        pb.setTrangThai(rs.getString("TrangThai"));
        pb.setNguoiTao(rs.getLong("PbNguoiTao"));
        Timestamp pbTs = rs.getTimestamp("PbNgayTao");
        if (pbTs != null) pb.setNgayTao(pbTs.toLocalDateTime());
        ch.setPhienBanHienTai(pb);
        return ch;
    }
}
