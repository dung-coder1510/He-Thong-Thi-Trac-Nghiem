package model.BEAN;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MauDeThi implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private long hocPhanId;
    private String tieuDe;
    private String moTa;
    private String cheDoTaoDe;
    private String phamViChiaSe;
    private String trangThai;
    private long nguoiTao;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayLuuTru;

    private String tenHocPhan;
    private String tenNguoiTao;
    private List<CauHoiMauDe> cauHoiList = new ArrayList<>();
    private List<QuyTacMaTranDe> quyTacList = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHocPhanId() { return hocPhanId; }
    public void setHocPhanId(long hocPhanId) { this.hocPhanId = hocPhanId; }

    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getCheDoTaoDe() { return cheDoTaoDe; }
    public void setCheDoTaoDe(String cheDoTaoDe) { this.cheDoTaoDe = cheDoTaoDe; }

    public String getPhamViChiaSe() { return phamViChiaSe; }
    public void setPhamViChiaSe(String phamViChiaSe) { this.phamViChiaSe = phamViChiaSe; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public long getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(long nguoiTao) { this.nguoiTao = nguoiTao; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public LocalDateTime getNgayLuuTru() { return ngayLuuTru; }
    public void setNgayLuuTru(LocalDateTime ngayLuuTru) { this.ngayLuuTru = ngayLuuTru; }

    public String getTenHocPhan() { return tenHocPhan; }
    public void setTenHocPhan(String tenHocPhan) { this.tenHocPhan = tenHocPhan; }

    public String getTenNguoiTao() { return tenNguoiTao; }
    public void setTenNguoiTao(String tenNguoiTao) { this.tenNguoiTao = tenNguoiTao; }

    public List<CauHoiMauDe> getCauHoiList() { return cauHoiList; }
    public void setCauHoiList(List<CauHoiMauDe> cauHoiList) { this.cauHoiList = cauHoiList; }

    public List<QuyTacMaTranDe> getQuyTacList() { return quyTacList; }
    public void setQuyTacList(List<QuyTacMaTranDe> quyTacList) { this.quyTacList = quyTacList; }
}
