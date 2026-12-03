package model.BEAN;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DanhSachSinhVien implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String maHocPhan;
    private long sinhVienId;
    private long nguoiThem;
    private LocalDateTime ngayThamGia;

    // Thông tin sinh viên từ JOIN Users
    private String username;
    private String hoTen;
    private String maSoSinhVien;
    private String email;

    public String getMaHocPhan() { return maHocPhan; }
    public void setMaHocPhan(String maHocPhan) { this.maHocPhan = maHocPhan; }

    public long getSinhVienId() { return sinhVienId; }
    public void setSinhVienId(long sinhVienId) { this.sinhVienId = sinhVienId; }

    public long getNguoiThem() { return nguoiThem; }
    public void setNguoiThem(long nguoiThem) { this.nguoiThem = nguoiThem; }

    public LocalDateTime getNgayThamGia() { return ngayThamGia; }
    public void setNgayThamGia(LocalDateTime ngayThamGia) { this.ngayThamGia = ngayThamGia; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getMaSoSinhVien() { return maSoSinhVien; }
    public void setMaSoSinhVien(String maSoSinhVien) { this.maSoSinhVien = maSoSinhVien; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNgayThamGiaStr() {
        return ngayThamGia == null ? "" : ngayThamGia.format(FMT);
    }
}
