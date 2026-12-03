package model.BEAN;

import java.io.Serializable;
import java.time.LocalDateTime;

public class LopHocPhan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maHocPhan;
    private String tenLopHocPhan;
    private long hocPhanId;
    private long khoaHocId;
    private long hocKyId;
    private long khoaId;
    private long giaoVienId;
    private String trangThai;
    private LocalDateTime ngayTao;

    // Trường hiển thị từ JOIN
    private String maMonHoc;
    private String tenHocPhan;
    private String tenKhoaHoc;
    private String tenHocKy;
    private String tenKhoa;
    private String tenGiaoVien;
    private int soSinhVien;

    public String getMaHocPhan() { return maHocPhan; }
    public void setMaHocPhan(String maHocPhan) { this.maHocPhan = maHocPhan; }

    public String getTenLopHocPhan() { return tenLopHocPhan; }
    public void setTenLopHocPhan(String tenLopHocPhan) { this.tenLopHocPhan = tenLopHocPhan; }

    public long getHocPhanId() { return hocPhanId; }
    public void setHocPhanId(long hocPhanId) { this.hocPhanId = hocPhanId; }

    public long getKhoaHocId() { return khoaHocId; }
    public void setKhoaHocId(long khoaHocId) { this.khoaHocId = khoaHocId; }

    public long getHocKyId() { return hocKyId; }
    public void setHocKyId(long hocKyId) { this.hocKyId = hocKyId; }

    public long getKhoaId() { return khoaId; }
    public void setKhoaId(long khoaId) { this.khoaId = khoaId; }

    public long getGiaoVienId() { return giaoVienId; }
    public void setGiaoVienId(long giaoVienId) { this.giaoVienId = giaoVienId; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public String getMaMonHoc() { return maMonHoc; }
    public void setMaMonHoc(String maMonHoc) { this.maMonHoc = maMonHoc; }

    public String getTenHocPhan() { return tenHocPhan; }
    public void setTenHocPhan(String tenHocPhan) { this.tenHocPhan = tenHocPhan; }

    public String getTenKhoaHoc() { return tenKhoaHoc; }
    public void setTenKhoaHoc(String tenKhoaHoc) { this.tenKhoaHoc = tenKhoaHoc; }

    public String getTenHocKy() { return tenHocKy; }
    public void setTenHocKy(String tenHocKy) { this.tenHocKy = tenHocKy; }

    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }

    public String getTenGiaoVien() { return tenGiaoVien; }
    public void setTenGiaoVien(String tenGiaoVien) { this.tenGiaoVien = tenGiaoVien; }

    public int getSoSinhVien() { return soSinhVien; }
    public void setSoSinhVien(int soSinhVien) { this.soSinhVien = soSinhVien; }
}
