package model.BEAN;

import java.io.Serializable;

public class Khoa implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String maKhoa;
    private String tenKhoa;
    private boolean dangHoatDong;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getMaKhoa() { return maKhoa; }
    public void setMaKhoa(String maKhoa) { this.maKhoa = maKhoa; }

    public String getTenKhoa() { return tenKhoa; }
    public void setTenKhoa(String tenKhoa) { this.tenKhoa = tenKhoa; }

    public boolean isDangHoatDong() { return dangHoatDong; }
    public void setDangHoatDong(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }
}
