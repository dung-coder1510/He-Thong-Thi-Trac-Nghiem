package model.BEAN;

import java.io.Serializable;

public class PhuongAnTraLoi implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long phienBanCauHoiId;
    private String noiDung;
    private int thuTuHienThi;
    private boolean laDapAnDung;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPhienBanCauHoiId() { return phienBanCauHoiId; }
    public void setPhienBanCauHoiId(long phienBanCauHoiId) { this.phienBanCauHoiId = phienBanCauHoiId; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public int getThuTuHienThi() { return thuTuHienThi; }
    public void setThuTuHienThi(int thuTuHienThi) { this.thuTuHienThi = thuTuHienThi; }

    public boolean isLaDapAnDung() { return laDapAnDung; }
    public void setLaDapAnDung(boolean laDapAnDung) { this.laDapAnDung = laDapAnDung; }
}
