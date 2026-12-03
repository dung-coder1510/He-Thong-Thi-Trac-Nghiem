package model.BEAN;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class KyThi implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter LABEL_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private long id;
    private String maKyThi;
    private String maHocPhan;
    private long mauDeThiId;
    private String tieuDe;
    private String moTa;
    private String phamViRutDe;
    private boolean tronCauHoi;
    private boolean tronDapAn;
    private LocalDateTime thoiGianMo;
    private LocalDateTime thoiGianDong;
    private int thoiLuongPhut;
    private int soLuotToiDa;
    private String matKhauHash;
    private String chinhSachXemDapAn;
    private String trangThai;
    private long nguoiTao;
    private LocalDateTime ngayTao;

    private String tenMauDe;
    private String tenLopHocPhan;
    private int soLuotDaLam;
    private Long luotDangLamId;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getMaKyThi() { return maKyThi; }
    public void setMaKyThi(String maKyThi) { this.maKyThi = maKyThi; }

    public String getMaHocPhan() { return maHocPhan; }
    public void setMaHocPhan(String maHocPhan) { this.maHocPhan = maHocPhan; }

    public long getMauDeThiId() { return mauDeThiId; }
    public void setMauDeThiId(long mauDeThiId) { this.mauDeThiId = mauDeThiId; }

    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getPhamViRutDe() { return phamViRutDe; }
    public void setPhamViRutDe(String phamViRutDe) { this.phamViRutDe = phamViRutDe; }

    public boolean isTronCauHoi() { return tronCauHoi; }
    public void setTronCauHoi(boolean tronCauHoi) { this.tronCauHoi = tronCauHoi; }

    public boolean isTronDapAn() { return tronDapAn; }
    public void setTronDapAn(boolean tronDapAn) { this.tronDapAn = tronDapAn; }

    public LocalDateTime getThoiGianMo() { return thoiGianMo; }
    public void setThoiGianMo(LocalDateTime thoiGianMo) { this.thoiGianMo = thoiGianMo; }

    public LocalDateTime getThoiGianDong() { return thoiGianDong; }
    public void setThoiGianDong(LocalDateTime thoiGianDong) { this.thoiGianDong = thoiGianDong; }

    public int getThoiLuongPhut() { return thoiLuongPhut; }
    public void setThoiLuongPhut(int thoiLuongPhut) { this.thoiLuongPhut = thoiLuongPhut; }

    public int getSoLuotToiDa() { return soLuotToiDa; }
    public void setSoLuotToiDa(int soLuotToiDa) { this.soLuotToiDa = soLuotToiDa; }

    public String getMatKhauHash() { return matKhauHash; }
    public void setMatKhauHash(String matKhauHash) { this.matKhauHash = matKhauHash; }

    public String getChinhSachXemDapAn() { return chinhSachXemDapAn; }
    public void setChinhSachXemDapAn(String chinhSachXemDapAn) { this.chinhSachXemDapAn = chinhSachXemDapAn; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public long getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(long nguoiTao) { this.nguoiTao = nguoiTao; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public String getTenMauDe() { return tenMauDe; }
    public void setTenMauDe(String tenMauDe) { this.tenMauDe = tenMauDe; }

    public String getTenLopHocPhan() { return tenLopHocPhan; }
    public void setTenLopHocPhan(String tenLopHocPhan) { this.tenLopHocPhan = tenLopHocPhan; }

    public int getSoLuotDaLam() { return soLuotDaLam; }
    public void setSoLuotDaLam(int soLuotDaLam) { this.soLuotDaLam = soLuotDaLam; }

    public Long getLuotDangLamId() { return luotDangLamId; }
    public void setLuotDangLamId(Long luotDangLamId) { this.luotDangLamId = luotDangLamId; }

    public boolean isCoMatKhau() {
        return matKhauHash != null && !matKhauHash.isEmpty();
    }

    public String getThoiGianMoStr() {
        return thoiGianMo == null ? "" : thoiGianMo.format(LABEL_FMT);
    }

    public String getThoiGianDongStr() {
        return thoiGianDong == null ? "" : thoiGianDong.format(LABEL_FMT);
    }

    public String getThoiGianMoInput() {
        return thoiGianMo == null ? "" : thoiGianMo.format(INPUT_FMT);
    }

    public String getThoiGianDongInput() {
        return thoiGianDong == null ? "" : thoiGianDong.format(INPUT_FMT);
    }

    public boolean isDangTrongGioMo() {
        if (!"PUBLISHED".equals(trangThai)) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (thoiGianMo != null && now.isBefore(thoiGianMo)) {
            return false;
        }
        return thoiGianDong == null || now.isBefore(thoiGianDong);
    }
}
