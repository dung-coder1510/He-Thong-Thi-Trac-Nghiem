package model.DAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import config.DBContext;
import model.BEAN.LuotThi;

public class ThongKeDAO {

    public static class TomTatKyThi {
        private int tongSinhVienLop;
        private int soSinhVienDaThi;
        private int soLuotHoanThanh;
        private BigDecimal diemTrungBinh;
        private BigDecimal diemCaoNhat;
        private BigDecimal diemThapNhat;

        public int getTongSinhVienLop() { return tongSinhVienLop; }
        public void setTongSinhVienLop(int tongSinhVienLop) { this.tongSinhVienLop = tongSinhVienLop; }

        public int getSoSinhVienDaThi() { return soSinhVienDaThi; }
        public void setSoSinhVienDaThi(int soSinhVienDaThi) { this.soSinhVienDaThi = soSinhVienDaThi; }

        public int getSoLuotHoanThanh() { return soLuotHoanThanh; }
        public void setSoLuotHoanThanh(int soLuotHoanThanh) { this.soLuotHoanThanh = soLuotHoanThanh; }

        public BigDecimal getDiemTrungBinh() { return diemTrungBinh; }
        public void setDiemTrungBinh(BigDecimal diemTrungBinh) { this.diemTrungBinh = diemTrungBinh; }

        public BigDecimal getDiemCaoNhat() { return diemCaoNhat; }
        public void setDiemCaoNhat(BigDecimal diemCaoNhat) { this.diemCaoNhat = diemCaoNhat; }

        public BigDecimal getDiemThapNhat() { return diemThapNhat; }
        public void setDiemThapNhat(BigDecimal diemThapNhat) { this.diemThapNhat = diemThapNhat; }
    }

    public TomTatKyThi getThongKeKyThi(long kyThiId) throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM DanhSachSinhVien d JOIN KyThi k ON d.MaHocPhan = k.MaHocPhan WHERE k.Id = ?) AS TongSV, "
                + "(SELECT COUNT(DISTINCT SinhVienId) FROM LuotThi WHERE KyThiId = ?) AS SVDaThi, "
                + "COUNT(DiemSo) AS SoLuotHoanThanh, "
                + "ROUND(AVG(DiemSo), 2) AS DiemTB, "
                + "MAX(DiemSo) AS DiemMax, "
                + "MIN(DiemSo) AS DiemMin "
                + "FROM LuotThi WHERE KyThiId = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kyThiId);
            ps.setLong(2, kyThiId);
            ps.setLong(3, kyThiId);
            try (ResultSet rs = ps.executeQuery()) {
                TomTatKyThi tk = new TomTatKyThi();
                if (rs.next()) {
                    tk.setTongSinhVienLop(rs.getInt("TongSV"));
                    tk.setSoSinhVienDaThi(rs.getInt("SVDaThi"));
                    tk.setSoLuotHoanThanh(rs.getInt("SoLuotHoanThanh"));
                    tk.setDiemTrungBinh(rs.getBigDecimal("DiemTB"));
                    tk.setDiemCaoNhat(rs.getBigDecimal("DiemMax"));
                    tk.setDiemThapNhat(rs.getBigDecimal("DiemMin"));
                }
                return tk;
            }
        }
    }

    public List<LuotThi> getKetQuaTungSinhVien(long kyThiId) throws SQLException {
        String sql = "SELECT lt.*, kt.TieuDe AS TenKyThi, kt.MaHocPhan, u.HoTen AS HoTenSinhVien, u.MaSoSinhVien, "
                + "(SELECT COUNT(*) FROM CauHoiLuotThi c WHERE c.LuotThiId = lt.Id) AS TongSoCau "
                + "FROM LuotThi lt JOIN KyThi kt ON lt.KyThiId = kt.Id JOIN Users u ON lt.SinhVienId = u.Id "
                + "WHERE lt.KyThiId = ? ORDER BY lt.DiemSo DESC, u.HoTen, lt.LanThiThu DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kyThiId);
            List<LuotThi> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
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
                    int dung = rs.getInt("SoCauDung");
                    lt.setSoCauDung(rs.wasNull() ? null : dung);
                    lt.setDiemSo(rs.getBigDecimal("DiemSo"));
                    lt.setTenKyThi(rs.getString("TenKyThi"));
                    lt.setMaHocPhan(rs.getString("MaHocPhan"));
                    lt.setHoTenSinhVien(rs.getString("HoTenSinhVien"));
                    lt.setMaSoSinhVien(rs.getString("MaSoSinhVien"));
                    lt.setTongSoCau(rs.getInt("TongSoCau"));
                    list.add(lt);
                }
            }
            return list;
        }
    }
}
