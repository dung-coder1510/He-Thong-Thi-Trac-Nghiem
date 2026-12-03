package model.BO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import model.BEAN.HocKy;
import model.BEAN.HocPhan;
import model.BEAN.Khoa;
import model.BEAN.KhoaHoc;
import model.DAO.HocVuDAO;

public class HocVuBO {

    private final HocVuDAO dao = new HocVuDAO();

    public List<KhoaHoc> listKhoaHoc(boolean activeOnly) throws SQLException {
        return dao.findAllKhoaHoc(activeOnly);
    }

    public void addKhoaHoc(String ma, String ten) throws SQLException {
        KhoaHoc k = new KhoaHoc();
        k.setMaKhoaHoc(AuthBO.cleanRequired(ma, "Nhập mã khóa học."));
        k.setTenKhoaHoc(AuthBO.cleanRequired(ten, "Nhập tên khóa học."));
        if (!dao.insertKhoaHoc(k)) {
            throw new IllegalArgumentException("Mã hoặc tên khóa học đã tồn tại.");
        }
    }

    public void toggleKhoaHoc(long id) throws SQLException {
        dao.toggleKhoaHoc(id);
    }

    public List<HocKy> listHocKy(boolean activeOnly) throws SQLException {
        return dao.findAllHocKy(activeOnly);
    }

    public void addHocKy(long khoaHocId, String ma, String ten, String tuNgay, String denNgay) throws SQLException {
        HocKy hk = new HocKy();
        hk.setKhoaHocId(khoaHocId);
        hk.setMaHocKy(AuthBO.cleanRequired(ma, "Nhập mã học kỳ."));
        hk.setTenHocKy(AuthBO.cleanRequired(ten, "Nhập tên học kỳ."));
        if (tuNgay != null && !tuNgay.isBlank()) hk.setNgayBatDau(LocalDate.parse(tuNgay.trim()));
        if (denNgay != null && !denNgay.isBlank()) hk.setNgayKetThuc(LocalDate.parse(denNgay.trim()));
        if (hk.getNgayBatDau() != null && hk.getNgayKetThuc() != null
                && hk.getNgayKetThuc().isBefore(hk.getNgayBatDau())) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
        }
        if (!dao.insertHocKy(hk)) {
            throw new IllegalArgumentException("Học kỳ đã tồn tại trong khóa học này.");
        }
    }

    public void toggleHocKy(long id) throws SQLException {
        dao.toggleHocKy(id);
    }

    public List<Khoa> listKhoa(boolean activeOnly) throws SQLException {
        return dao.findAllKhoa(activeOnly);
    }

    public void addKhoa(String ma, String ten) throws SQLException {
        Khoa k = new Khoa();
        k.setMaKhoa(AuthBO.cleanRequired(ma, "Nhập mã khoa."));
        k.setTenKhoa(AuthBO.cleanRequired(ten, "Nhập tên khoa."));
        if (!dao.insertKhoa(k)) {
            throw new IllegalArgumentException("Mã hoặc tên khoa đã tồn tại.");
        }
    }

    public void toggleKhoa(long id) throws SQLException {
        dao.toggleKhoa(id);
    }

    public List<HocPhan> listHocPhan(boolean activeOnly) throws SQLException {
        return dao.findAllHocPhan(activeOnly);
    }

    public List<HocPhan> listHocPhanByGiaoVien(long giaoVienId) throws SQLException {
        return dao.findHocPhanByGiaoVien(giaoVienId);
    }

    public void addHocPhan(String maMonHoc, String tenHocPhan, long khoaId, int soTinChi) throws SQLException {
        if (soTinChi < 1 || soTinChi > 20) {
            throw new IllegalArgumentException("Số tín chỉ phải từ 1 đến 20.");
        }
        HocPhan hp = new HocPhan();
        hp.setMaMonHoc(AuthBO.cleanRequired(maMonHoc, "Nhập mã môn học."));
        hp.setTenHocPhan(AuthBO.cleanRequired(tenHocPhan, "Nhập tên học phần."));
        hp.setKhoaId(khoaId);
        hp.setSoTinChi(soTinChi);
        if (!dao.insertHocPhan(hp)) {
            throw new IllegalArgumentException("Mã môn học đã tồn tại.");
        }
    }

    public void toggleHocPhan(long id) throws SQLException {
        dao.toggleHocPhan(id);
    }
}
