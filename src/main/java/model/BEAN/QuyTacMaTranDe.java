package model.BEAN;

import java.io.Serializable;

public class QuyTacMaTranDe implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long mauDeThiId;
    private Long chuongId;
    private String doKho;
    private int soLuongCau;

    private String tenChuong;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getMauDeThiId() { return mauDeThiId; }
    public void setMauDeThiId(long mauDeThiId) { this.mauDeThiId = mauDeThiId; }

    public Long getChuongId() { return chuongId; }
    public void setChuongId(Long chuongId) { this.chuongId = chuongId; }

    public String getDoKho() { return doKho; }
    public void setDoKho(String doKho) { this.doKho = doKho; }

    public int getSoLuongCau() { return soLuongCau; }
    public void setSoLuongCau(int soLuongCau) { this.soLuongCau = soLuongCau; }

    public String getTenChuong() { return tenChuong; }
    public void setTenChuong(String tenChuong) { this.tenChuong = tenChuong; }
}
