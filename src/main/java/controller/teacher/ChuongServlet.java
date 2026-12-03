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
import model.BEAN.HocPhan;
import model.BEAN.User;
import model.BO.CauHoiBO;
import model.BO.HocVuBO;

@WebServlet("/teacher/chuong")
public class ChuongServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final HocVuBO hocVuBO = new HocVuBO();
    private final CauHoiBO cauHoiBO = new CauHoiBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User teacher = AuthSession.getUser(request);
        try {
            request.setAttribute("navSection", "chuong");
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
                request.setAttribute("chuongList", cauHoiBO.listChuong(hocPhanId, false));
            }
            AuthSession.forward(request, response, "/WEB-INF/views/teacher/Chuong.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh sách chương.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = request.getParameter("action");
        Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
        try {
            if ("add".equals(action) && hocPhanId != null) {
                cauHoiBO.addChuong(hocPhanId, request.getParameter("tenChuong"),
                        AuthSession.parseIntOrDefault(request.getParameter("thuTuChuong"), 1));
                AuthSession.flashSuccess(request, "Đã thêm chương mới.");
            } else if ("toggle".equals(action)) {
                cauHoiBO.toggleChuong(Long.parseLong(request.getParameter("id")));
                AuthSession.flashSuccess(request, "Đã đổi trạng thái chương.");
            } else {
                throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Lỗi thao tác chương.", e);
        }
        String suffix = hocPhanId != null ? "?hocPhanId=" + hocPhanId : "";
        response.sendRedirect(request.getContextPath() + "/teacher/chuong" + suffix);
    }
}
