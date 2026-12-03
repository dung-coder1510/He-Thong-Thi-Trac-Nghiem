package model.BEAN;

import java.io.Serializable;

public class HocPhan implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String maMonHoc;
    private String tenHocPhan;
    private long khoaId;
    private int soTinChi;
    private boolean dangHoatDong;
    private String tenKhoa;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getMaMonHoc() { return maMonHoc; }
    public void setMaMonHoc(String maMonHoc) { this.maMonHoc = maMonHoc; }

    public String getTenHocPhan() { return tenHocPhan; }
    public void setTenHocPhan(String tenHocPhan) { this.tenHocPhan = tenHocPhan; }

    public long getKhoaId() { return khoaId; }
    public void setKhoaId(long khoaId) { this.khoaId = khoaId; }

    public int getSoTinChi() { return soTinChi; }
    public void setSoTinChi(int soTinChi) { this.soTinChi = soTinChi; }

    public boolean isDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }

    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }
}
