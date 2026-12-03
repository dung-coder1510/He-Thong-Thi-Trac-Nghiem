package model.BEAN;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CauHoiLuotThi implements Serializable {
    private static final long serialVersionUID = 1L;

    private long luotThiId;
    private long cauHoiId;
    private long phienBanCauHoiId;
    private int thuTuHienThi;
    private String thuTuDapAnJson;

    private PhienBanCauHoi phienBan;
    private List<PhuongAnTraLoi> phuongAnList = new ArrayList<>();
    private Set<Long> daChonIds = new HashSet<>();

    public long getLuotThiId() { return luotThiId; }
    public void setLuotThiId(long luotThiId) { this.luotThiId = luotThiId; }

    public long getCauHoiId() { return cauHoiId; }
    public void setCauHoiId(long cauHoiId) { this.cauHoiId = cauHoiId; }

    public long getPhienBanCauHoiId() { return phienBanCauHoiId; }
    public void setPhienBanCauHoiId(long phienBanCauHoiId) { this.phienBanCauHoiId = phienBanCauHoiId; }

    public int getThuTuHienThi() { return thuTuHienThi; }
    public void setThuTuHienThi(int thuTuHienThi) { this.thuTuHienThi = thuTuHienThi; }

    public String getThuTuDapAnJson() { return thuTuDapAnJson; }
    public void setThuTuDapAnJson(String thuTuDapAnJson) { this.thuTuDapAnJson = thuTuDapAnJson; }

    public PhienBanCauHoi getPhienBan() { return phienBan; }
    public void setPhienBan(PhienBanCauHoi phienBan) { this.phienBan = phienBan; }

    public List<PhuongAnTraLoi> getPhuongAnList() { return phuongAnList; }
    public void setPhuongAnList(List<PhuongAnTraLoi> phuongAnList) { this.phuongAnList = phuongAnList; }

    public Set<Long> getDaChonIds() { return daChonIds; }
    public void setDaChonIds(Set<Long> daChonIds) { this.daChonIds = daChonIds; }
}
