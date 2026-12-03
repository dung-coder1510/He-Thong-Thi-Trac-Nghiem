package model.BEAN;

import java.io.Serializable;

public class KhoaHoc implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String maKhoaHoc;
    private String tenKhoaHoc;
    private boolean dangHoatDong;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getMaKhoaHoc() { return maKhoaHoc; }
    public void setMaKhoaHoc(String maKhoaHoc) { this.maKhoaHoc = maKhoaHoc; }

    public String getTenKhoaHoc() { return tenKhoaHoc; }
    public void setTenKhoaHoc(String tenKhoaHoc) { this.tenKhoaHoc = tenKhoaHoc; }

    public boolean isDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }
}
