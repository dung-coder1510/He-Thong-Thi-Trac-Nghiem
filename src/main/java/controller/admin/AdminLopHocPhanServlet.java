package controller.admin;

import java.io.IOException;
import java.sql.SQLException;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BO.HocVuBO;
import model.BO.LopHocPhanBO;
import model.BO.UserBO;

@WebServlet("/admin/lop-hoc-phan")
public class AdminLopHocPhanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final HocVuBO hocVuBO = new HocVuBO();
    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long khoaHocId = AuthSession.parseLongOrNull(request.getParameter("khoaHocId"));
        Long hocKyId = AuthSession.parseLongOrNull(request.getParameter("hocKyId"));
        Long khoaId = AuthSession.parseLongOrNull(request.getParameter("khoaId"));
        Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
        String keyword = request.getParameter("q");
        try {
            request.setAttribute("navSection", "lop-hoc-phan");
            request.setAttribute("khoaHocList", hocVuBO.listKhoaHoc(true));
            request.setAttribute("hocKyList", hocVuBO.listHocKy(true));
            request.setAttribute("khoaList", hocVuBO.listKhoa(true));
            request.setAttribute("hocPhanList", hocVuBO.listHocPhan(true));
            request.setAttribute("teacherList", userBO.findTeachers());
            request.setAttribute("lopList", lopBO.searchAll(khoaHocId, hocKyId, khoaId, hocPhanId, keyword));
            AuthSession.forward(request, response, "/WEB-INF/views/admin/LopHocPhan.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh sách lớp học phần.", e);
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
        try {
            if ("create".equals(action)) {
                lopBO.createClass(
                        request.getParameter("maHocPhan"),
                        request.getParameter("tenLopHocPhan"),
                        Long.parseLong(request.getParameter("hocPhanId")),
                        Long.parseLong(request.getParameter("khoaHocId")),
                        Long.parseLong(request.getParameter("hocKyId")),
                        Long.parseLong(request.getParameter("khoaId")),
                        Long.parseLong(request.getParameter("giaoVienId")));
                AuthSession.flashSuccess(request, "Đã mở lớp học phần mới.");
            } else if ("status".equals(action)) {
                lopBO.updateTrangThai(request.getParameter("maHocPhan"), request.getParameter("trangThai"));
                AuthSession.flashSuccess(request, "Đã cập nhật trạng thái lớp học phần.");
            } else {
                throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật lớp học phần.", e);
        }
        response.sendRedirect(request.getContextPath() + "/admin/lop-hoc-phan");
    }
}
