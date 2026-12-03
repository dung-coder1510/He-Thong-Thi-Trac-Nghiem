package model.BEAN;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CauHoi implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long hocPhanId;
    private String phamViChiaSe;
    private long nguoiTao;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayLuuTru;

    private PhienBanCauHoi phienBanHienTai;
    private List<PhuongAnTraLoi> phuongAnList = new ArrayList<>();
    private String tenHocPhan;
    private String tenChuong;
    private String tenNguoiTao;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHocPhanId() { return hocPhanId; }
    public void setHocPhanId(long hocPhanId) { this.hocPhanId = hocPhanId; }

    public String getPhamViChiaSe() { return phamViChiaSe; }
    public void setPhamViChiaSe(String phamViChiaSe) { this.phamViChiaSe = phamViChiaSe; }

    public long getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(long nguoiTao) { this.nguoiTao = nguoiTao; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public LocalDateTime getNgayLuuTru() { return ngayLuuTru; }
    public void setNgayLuuTru(LocalDateTime ngayLuuTru) { this.ngayLuuTru = ngayLuuTru; }

    public PhienBanCauHoi getPhienBanHienTai() { return phienBanHienTai; }
    public void setPhienBanHienTai(PhienBanCauHoi phienBanHienTai) { this.phienBanHienTai = phienBanHienTai; }

    public List<PhuongAnTraLoi> getPhuongAnList() { return phuongAnList; }
    public void setPhuongAnList(List<PhuongAnTraLoi> phuongAnList) { this.phuongAnList = phuongAnList; }

    public String getTenHocPhan() { return tenHocPhan; }
    public void setTenHocPhan(String tenHocPhan) { this.tenHocPhan = tenHocPhan; }

    public String getTenChuong() { return tenChuong; }
    public void setTenChuong(String tenChuong) { this.tenChuong = tenChuong; }

    public String getTenNguoiTao() { return tenNguoiTao; }
    public void setTenNguoiTao(String tenNguoiTao) { this.tenNguoiTao = tenNguoiTao; }
}
