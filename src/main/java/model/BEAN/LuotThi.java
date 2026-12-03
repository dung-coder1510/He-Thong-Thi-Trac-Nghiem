package model.BEAN;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LuotThi implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private long id;
    private long kyThiId;
    private long sinhVienId;
    private int lanThiThu;
    private LocalDateTime thoiGianBatDau;
    private LocalDateTime hanNopBai;
    private LocalDateTime thoiGianNop;
    private String trangThai;
    private Integer soCauDung;
    private BigDecimal diemSo;

    private String tenKyThi;
    private String maHocPhan;
    private String hoTenSinhVien;
    private String maSoSinhVien;
    private int tongSoCau;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getKyThiId() { return kyThiId; }
    public void setKyThiId(long kyThiId) { this.kyThiId = kyThiId; }

    public long getSinhVienId() { return sinhVienId; }
    public void setSinhVienId(long sinhVienId) { this.sinhVienId = sinhVienId; }

    public int getLanThiThu() { return lanThiThu; }
    public void setLanThiThu(int lanThiThu) { this.lanThiThu = lanThiThu; }

    public LocalDateTime getThoiGianBatDau() { return thoiGianBatDau; }
    public void setThoiGianBatDau(LocalDateTime thoiGianBatDau) { this.thoiGianBatDau = thoiGianBatDau; }

    public LocalDateTime getHanNopBai() { return hanNopBai; }
    public void setHanNopBai(LocalDateTime hanNopBai) { this.hanNopBai = hanNopBai; }

    public LocalDateTime getThoiGianNop() { return thoiGianNop; }
    public void setThoiGianNop(LocalDateTime thoiGianNop) { this.thoiGianNop = thoiGianNop; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public Integer getSoCauDung() { return soCauDung; }
    public void setSoCauDung(Integer soCauDung) { this.soCauDung = soCauDung; }

    public BigDecimal getDiemSo() { return diemSo; }
    public void setDiemSo(BigDecimal diemSo) { this.diemSo = diemSo; }

    public String getTenKyThi() { return tenKyThi; }
    public void setTenKyThi(String tenKyThi) { this.tenKyThi = tenKyThi; }

    public String getMaHocPhan() { return maHocPhan; }
    public void setMaHocPhan(String maHocPhan) { this.maHocPhan = maHocPhan; }

    public String getHoTenSinhVien() { return hoTenSinhVien; }
    public void setHoTenSinhVien(String hoTenSinhVien) { this.hoTenSinhVien = hoTenSinhVien; }

    public String getMaSoSinhVien() { return maSoSinhVien; }
    public void setMaSoSinhVien(String maSoSinhVien) { this.maSoSinhVien = maSoSinhVien; }

    public int getTongSoCau() { return tongSoCau; }
    public void setTongSoCau(int tongSoCau) { this.tongSoCau = tongSoCau; }

    public String getThoiGianBatDauStr() {
        return thoiGianBatDau == null ? "" : thoiGianBatDau.format(FMT);
    }

    public String getHanNopBaiStr() {
        return hanNopBai == null ? "" : hanNopBai.format(FMT);
    }

    public String getThoiGianNopStr() {
        return thoiGianNop == null ? "" : thoiGianNop.format(FMT);
    }

    public String getThoiGianLamBaiStr() {
        if (thoiGianBatDau == null || thoiGianNop == null || thoiGianNop.isBefore(thoiGianBatDau)) {
            return "-";
        }
        long tongGiay = Duration.between(thoiGianBatDau, thoiGianNop).getSeconds();
        long gio = tongGiay / 3600;
        long phut = tongGiay % 3600 / 60;
        long giay = tongGiay % 60;
        StringBuilder thoiGian = new StringBuilder();
        if (gio > 0) thoiGian.append(gio).append(" giờ ");
        if (phut > 0) thoiGian.append(phut).append(" phút ");
        if (giay > 0 || thoiGian.length() == 0) thoiGian.append(giay).append(" giây");
        return thoiGian.toString().trim();
    }
}
