package model.BEAN;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PhienBanCauHoi implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long cauHoiId;
    private int soPhienBan;
    private Long chuongId;
    private String doKho;
    private String loaiCauHoi;
    private String noiDung;
    private String giaiThich;
    private String trangThai;
    private long nguoiTao;
    private LocalDateTime ngayTao;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCauHoiId() { return cauHoiId; }
    public void setCauHoiId(long cauHoiId) { this.cauHoiId = cauHoiId; }

    public int getSoPhienBan() { return soPhienBan; }
    public void setSoPhienBan(int soPhienBan) { this.soPhienBan = soPhienBan; }

    public Long getChuongId() { return chuongId; }
    public void setChuongId(Long chuongId) { this.chuongId = chuongId; }

    public String getDoKho() { return doKho; }
    public void setDoKho(String doKho) { this.doKho = doKho; }

    public String getLoaiCauHoi() { return loaiCauHoi; }
    public void setLoaiCauHoi(String loaiCauHoi) { this.loaiCauHoi = loaiCauHoi; }

    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }

    public String getGiaiThich() { return giaiThich; }
    public void setGiaiThich(String giaiThich) { this.giaiThich = giaiThich; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public long getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(long nguoiTao) { this.nguoiTao = nguoiTao; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
}
