package model.BEAN;

import java.io.Serializable;

public class BoCauHoiKyThi implements Serializable {
    private static final long serialVersionUID = 1L;

    private long kyThiId;
    private long cauHoiId;
    private long phienBanCauHoiId;
    private int thuTuHienThi;

    public long getKyThiId() { return kyThiId; }
    public void setKyThiId(long kyThiId) { this.kyThiId = kyThiId; }

    public long getCauHoiId() { return cauHoiId; }
    public void setCauHoiId(long cauHoiId) { this.cauHoiId = cauHoiId; }

    public long getPhienBanCauHoiId() { return phienBanCauHoiId; }
    public void setPhienBanCauHoiId(long phienBanCauHoiId) { this.phienBanCauHoiId = phienBanCauHoiId; }

    public int getThuTuHienThi() { return thuTuHienThi; }
    public void setThuTuHienThi(int thuTuHienThi) { this.thuTuHienThi = thuTuHienThi; }
}
