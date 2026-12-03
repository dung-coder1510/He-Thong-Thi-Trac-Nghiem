package model.BEAN;

import java.io.Serializable;
import java.time.LocalDate;

public class HocKy implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long khoaHocId;
    private String maHocKy;
    private String tenHocKy;
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private boolean dangHoatDong;
    private String tenKhoaHoc;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getKhoaHocId() { return khoaHocId; }
    public void setKhoaHocId(long khoaHocId) { this.khoaHocId = khoaHocId; }

    public String getMaHocKy() { return maHocKy; }
    public void setMaHocKy(String maHocKy) { this.maHocKy = maHocKy; }

    public String getTenHocKy() { return tenHocKy; }
    public void setTenHocKy(String tenHocKy) { this.tenHocKy = tenHocKy; }

    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }

    public String getNamHoc() {
        LocalDate date = ngayBatDau != null ? ngayBatDau : ngayKetThuc;
        if (date == null) return "";
        // The academic year starts in August, including spring/summer in the same year.
        int namBatDau = date.getYear() - (date.getMonthValue() < 8 ? 1 : 0);
        return namBatDau + "–" + (namBatDau + 1);
    }

    public boolean isDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }

    public String getTenKhoaHoc() { return tenKhoaHoc; }
    public void setTenKhoaHoc(String tenKhoaHoc) { this.tenKhoaHoc = tenKhoaHoc; }
}
