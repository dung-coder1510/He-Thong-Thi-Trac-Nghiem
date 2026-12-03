package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.LopHocPhan;
import model.BO.HocVuBO;
import model.BO.LopHocPhanBO;

/**
 * Trang công khai cho Guest xem danh sách & lọc Lớp học phần bên ngoài.
 * Không hiển thị danh sách sinh viên, kỳ thi hay dữ liệu bên trong lớp.
 */
@WebServlet("/lop-hoc-phan")
public class CongKhaiLopServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final HocVuBO hocVuBO = new HocVuBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long khoaHocId = AuthSession.parseLongOrNull(request.getParameter("khoaHocId"));
        Long hocKyId = AuthSession.parseLongOrNull(request.getParameter("hocKyId"));
        Long khoaId = AuthSession.parseLongOrNull(request.getParameter("khoaId"));
        Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
        String keyword = request.getParameter("q");
        boolean showClassList = "classes".equals(request.getParameter("view"))
                || (khoaHocId != null && khoaHocId > 0)
                || (hocKyId != null && hocKyId > 0)
                || (khoaId != null && khoaId > 0)
                || (hocPhanId != null && hocPhanId > 0)
                || (keyword != null && !keyword.isBlank());

        try {
            request.setAttribute("khoaHocList", hocVuBO.listKhoaHoc(true));
            request.setAttribute("hocKyList", hocVuBO.listHocKy(false));
            request.setAttribute("khoaList", hocVuBO.listKhoa(false));
            request.setAttribute("hocPhanList", hocVuBO.listHocPhan(true));
            List<LopHocPhan> lopList = lopBO.searchPublic(khoaHocId, hocKyId, khoaId, hocPhanId, keyword);
            Map<Long, Map<Long, Integer>> catalogCounts = new LinkedHashMap<>();
            for (LopHocPhan lop : lopList) {
                catalogCounts.computeIfAbsent(lop.getHocKyId(), id -> new LinkedHashMap<>())
                        .merge(lop.getKhoaId(), 1, Integer::sum);
            }
            request.setAttribute("lopList", lopList);
            request.setAttribute("showClassList", showClassList);
            request.setAttribute("catalogCounts", catalogCounts);
            AuthSession.forward(request, response, "/WEB-INF/views/public/LopHocPhan.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh sách lớp học phần công khai.", e);
        }
    }
}
