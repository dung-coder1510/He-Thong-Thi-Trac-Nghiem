package model.BEAN;

import java.io.Serializable;
import java.time.LocalDateTime;

public class DapAnLuotThi implements Serializable {
    private static final long serialVersionUID = 1L;

    private long luotThiId;
    private long cauHoiId;
    private long phienBanCauHoiId;
    private long phuongAnId;
    private LocalDateTime thoiGianLuu;

    public long getLuotThiId() { return luotThiId; }
    public void setLuotThiId(long luotThiId) { this.luotThiId = luotThiId; }

    public long getCauHoiId() { return cauHoiId; }
    public void setCauHoiId(long cauHoiId) { this.cauHoiId = cauHoiId; }

    public long getPhienBanCauHoiId() { return phienBanCauHoiId; }
    public void setPhienBanCauHoiId(long phienBanCauHoiId) { this.phienBanCauHoiId = phienBanCauHoiId; }

    public long getPhuongAnId() { return phuongAnId; }
    public void setPhuongAnId(long phuongAnId) { this.phuongAnId = phuongAnId; }

    public LocalDateTime getThoiGianLuu() { return thoiGianLuu; }
    public void setThoiGianLuu(LocalDateTime thoiGianLuu) { this.thoiGianLuu = thoiGianLuu; }
}
