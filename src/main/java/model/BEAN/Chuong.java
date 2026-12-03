package model.BEAN;

import java.io.Serializable;

public class Chuong implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long hocPhanId;
    private String tenChuong;
    private int thuTuChuong;
    private boolean dangHoatDong;
    private String tenHocPhan;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHocPhanId() { return hocPhanId; }
    public void setHocPhanId(long hocPhanId) { this.hocPhanId = hocPhanId; }

    public String getTenChuong() { return tenChuong; }
    public void setTenChuong(String tenChuong) { this.tenChuong = tenChuong; }

    public int getThuTuChuong() { return thuTuChuong; }
    public void setThuTuChuong(int thuTuChuong) { this.thuTuChuong = thuTuChuong; }

    public boolean isDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }

    public String getTenHocPhan() { return tenHocPhan; }
    public void setTenHocPhan(String tenHocPhan) { this.tenHocPhan = tenHocPhan; }
}
