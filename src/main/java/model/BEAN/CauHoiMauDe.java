package model.BEAN;

import java.io.Serializable;

public class CauHoiMauDe implements Serializable {
    private static final long serialVersionUID = 1L;

    private long mauDeThiId;
    private long cauHoiId;
    private String loaiQuyTac;
    private Integer thuTuHienThi;

    private String noiDungCauHoi;
    private String tenChuong;
    private String doKho;

    public long getMauDeThiId() { return mauDeThiId; }
    public void setMauDeThiId(long mauDeThiId) { this.mauDeThiId = mauDeThiId; }

    public long getCauHoiId() { return cauHoiId; }
    public void setCauHoiId(long cauHoiId) { this.cauHoiId = cauHoiId; }

    public String getLoaiQuyTac() { return loaiQuyTac; }
    public void setLoaiQuyTac(String loaiQuyTac) { this.loaiQuyTac = loaiQuyTac; }

    public Integer getThuTuHienThi() { return thuTuHienThi; }
    public void setThuTuHienThi(Integer thuTuHienThi) { this.thuTuHienThi = thuTuHienThi; }

    public String getNoiDungCauHoi() { return noiDungCauHoi; }
    public void setNoiDungCauHoi(String noiDungCauHoi) { this.noiDungCauHoi = noiDungCauHoi; }

    public String getTenChuong() { return tenChuong; }
    public void setTenChuong(String tenChuong) { this.tenChuong = tenChuong; }

    public String getDoKho() { return doKho; }
    public void setDoKho(String doKho) { this.doKho = doKho; }
}
