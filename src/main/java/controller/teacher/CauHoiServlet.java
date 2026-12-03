package controller.teacher;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.CauHoi;
import model.BEAN.HocPhan;
import model.BEAN.User;
import model.BO.CauHoiBO;
import model.BO.HocVuBO;

@WebServlet("/teacher/cau-hoi")
public class CauHoiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CauHoiBO cauHoiBO = new CauHoiBO();
    private final HocVuBO hocVuBO = new HocVuBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User teacher = AuthSession.getUser(request);
        String action = request.getParameter("action");
        try {
            request.setAttribute("navSection", "cau-hoi");
            List<HocPhan> hocPhanList = hocVuBO.listHocPhanByGiaoVien(teacher.getId());
            if (hocPhanList.isEmpty()) {
                hocPhanList = hocVuBO.listHocPhan(true);
            }
            request.setAttribute("hocPhanList", hocPhanList);

            if ("new".equals(action) || "edit".equals(action)) {
                Long id = AuthSession.parseLongOrNull(request.getParameter("id"));
                CauHoi cauHoi = id == null ? null : cauHoiBO.findById(id);
                Long hocPhanId = cauHoi != null ? cauHoi.getHocPhanId()
                        : AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
                if (hocPhanId == null && !hocPhanList.isEmpty()) {
                    hocPhanId = hocPhanList.get(0).getId();
                }
                request.setAttribute("cauHoi", cauHoi);
                request.setAttribute("selectedHocPhanId", hocPhanId);
                if (hocPhanId != null) {
                    request.setAttribute("chuongList", cauHoiBO.listChuong(hocPhanId, true));
                }
                AuthSession.forward(request, response, "/WEB-INF/views/teacher/CauHoiForm.jsp");
                return;
            }

            Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
            Long chuongId = AuthSession.parseLongOrNull(request.getParameter("chuongId"));
            String doKho = request.getParameter("doKho");
            String keyword = request.getParameter("q");

            if (hocPhanId != null) {
                request.setAttribute("chuongList", cauHoiBO.listChuong(hocPhanId, false));
            }
            request.setAttribute("cauHoiList",
                    cauHoiBO.search(hocPhanId, chuongId, doKho, keyword, teacher.getId(), false));
            AuthSession.forward(request, response, "/WEB-INF/views/teacher/CauHoiList.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải ngân hàng câu hỏi.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        User teacher = AuthSession.getUser(request);
        String action = request.getParameter("action");
        Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
        try {
            if ("delete".equals(action)) {
                cauHoiBO.softDelete(Long.parseLong(request.getParameter("id")), teacher.getId(), false);
                AuthSession.flashSuccess(request, "Đã xóa mềm câu hỏi khỏi ngân hàng.");
            } else {
                Long id = AuthSession.parseLongOrNull(request.getParameter("id"));
                if (hocPhanId == null) {
                    throw new IllegalArgumentException("Chọn học phần cho câu hỏi.");
                }
                cauHoiBO.saveQuestion(
                        id,
                        hocPhanId,
                        AuthSession.parseLongOrNull(request.getParameter("chuongId")),
                        request.getParameter("doKho"),
                        request.getParameter("loaiCauHoi"),
                        request.getParameter("noiDung"),
                        request.getParameter("giaiThich"),
                        request.getParameter("phamViChiaSe"),
                        request.getParameterValues("optionText"),
                        request.getParameterValues("correctIndex"),
                        teacher.getId(),
                        false);
                AuthSession.flashSuccess(request, id == null
                        ? "Đã thêm câu hỏi mới vào ngân hàng."
                        : "Đã lưu phiên bản mới cho câu hỏi.");
            }
            String suffix = hocPhanId != null ? "?hocPhanId=" + hocPhanId : "";
            response.sendRedirect(request.getContextPath() + "/teacher/cau-hoi" + suffix);
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isBlank()) {
                response.sendRedirect(request.getContextPath() + "/teacher/cau-hoi?action=edit&id=" + idParam);
            } else {
                response.sendRedirect(request.getContextPath() + "/teacher/cau-hoi?action=new"
                        + (hocPhanId != null ? "&hocPhanId=" + hocPhanId : ""));
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi lưu câu hỏi.", e);
        }
    }
}
