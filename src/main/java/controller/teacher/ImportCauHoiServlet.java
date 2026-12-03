package controller.teacher;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.List;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import model.BEAN.HocPhan;
import model.BEAN.User;
import model.BO.CauHoiBO;
import model.BO.HocVuBO;
import model.BO.ImportCauHoiBO;

@WebServlet({"/teacher/cau-hoi/import", "/teacher/cau-hoi/import/template"})
@MultipartConfig(fileSizeThreshold = 256 * 1024, maxFileSize = 5 * 1024 * 1024)
public class ImportCauHoiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ImportCauHoiBO importBO = new ImportCauHoiBO();
    private final HocVuBO hocVuBO = new HocVuBO();
    private final CauHoiBO cauHoiBO = new CauHoiBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getServletPath().endsWith("/template")) {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=MauCauHoi.xlsx");
            importBO.taoFileMau(response.getOutputStream());
            return;
        }
        loadForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        User teacher = AuthSession.getUser(request);
        Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
        Long chuongId = AuthSession.parseLongOrNull(request.getParameter("chuongId"));
        try {
            if (hocPhanId == null) {
                throw new IllegalArgumentException("Chọn học phần trước khi nhập Excel.");
            }
            Part file = request.getPart("excelFile");
            if (file == null || file.getSize() == 0) {
                throw new IllegalArgumentException("Chọn file .xlsx cần nhập.");
            }
            try (InputStream in = file.getInputStream()) {
                ImportCauHoiBO.ImportResult result = importBO.nhapTuExcel(in, hocPhanId, chuongId, teacher.getId());
                request.setAttribute("importResult", result);
                request.setAttribute("successMessage", "Đã nhập thành công " + result.getImportedCount() + " câu hỏi.");
            }
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Lỗi lưu câu hỏi từ Excel.", e);
        }
        loadForm(request, response);
    }

    private void loadForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User teacher = AuthSession.getUser(request);
        try {
            request.setAttribute("navSection", "cau-hoi");
            List<HocPhan> hocPhanList = hocVuBO.listHocPhanByGiaoVien(teacher.getId());
            if (hocPhanList.isEmpty()) {
                hocPhanList = hocVuBO.listHocPhan(true);
            }
            request.setAttribute("hocPhanList", hocPhanList);
            Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
            if (hocPhanId == null && !hocPhanList.isEmpty()) {
                hocPhanId = hocPhanList.get(0).getId();
            }
            request.setAttribute("selectedHocPhanId", hocPhanId);
            if (hocPhanId != null) {
                request.setAttribute("chuongList", cauHoiBO.listChuong(hocPhanId, true));
            }
            AuthSession.forward(request, response, "/WEB-INF/views/teacher/ImportCauHoi.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể mở trang nhập Excel.", e);
        }
    }
}
