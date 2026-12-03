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

@WebServlet("/admin/hoc-vu")
public class HocVuServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final HocVuBO hocVuBO = new HocVuBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("navSection", "hoc-vu");
            request.setAttribute("khoaHocList", hocVuBO.listKhoaHoc(false));
            request.setAttribute("hocKyList", hocVuBO.listHocKy(false));
            request.setAttribute("khoaList", hocVuBO.listKhoa(false));
            request.setAttribute("hocPhanList", hocVuBO.listHocPhan(false));
            AuthSession.forward(request, response, "/WEB-INF/views/admin/HocVu.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh mục học vụ.", e);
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
            switch (action == null ? "" : action) {
                case "addKhoaHoc" -> {
                    hocVuBO.addKhoaHoc(request.getParameter("maKhoaHoc"), request.getParameter("tenKhoaHoc"));
                    AuthSession.flashSuccess(request, "Đã thêm khóa học mới.");
                }
                case "toggleKhoaHoc" -> {
                    hocVuBO.toggleKhoaHoc(Long.parseLong(request.getParameter("id")));
                    AuthSession.flashSuccess(request, "Đã đổi trạng thái khóa học.");
                }
                case "addHocKy" -> {
                    hocVuBO.addHocKy(
                            Long.parseLong(request.getParameter("khoaHocId")),
                            request.getParameter("maHocKy"),
                            request.getParameter("tenHocKy"),
                            request.getParameter("ngayBatDau"),
                            request.getParameter("ngayKetThuc"));
                    AuthSession.flashSuccess(request, "Đã thêm học kỳ mới.");
                }
                case "toggleHocKy" -> {
                    hocVuBO.toggleHocKy(Long.parseLong(request.getParameter("id")));
                    AuthSession.flashSuccess(request, "Đã đổi trạng thái học kỳ.");
                }
                case "addKhoa" -> {
                    hocVuBO.addKhoa(request.getParameter("maKhoa"), request.getParameter("tenKhoa"));
                    AuthSession.flashSuccess(request, "Đã thêm khoa mới.");
                }
                case "toggleKhoa" -> {
                    hocVuBO.toggleKhoa(Long.parseLong(request.getParameter("id")));
                    AuthSession.flashSuccess(request, "Đã đổi trạng thái khoa.");
                }
                case "addHocPhan" -> {
                    hocVuBO.addHocPhan(
                            request.getParameter("maMonHoc"),
                            request.getParameter("tenHocPhan"),
                            Long.parseLong(request.getParameter("khoaId")),
                            AuthSession.parseIntOrDefault(request.getParameter("soTinChi"), 3));
                    AuthSession.flashSuccess(request, "Đã thêm học phần cố định mới.");
                }
                case "toggleHocPhan" -> {
                    hocVuBO.toggleHocPhan(Long.parseLong(request.getParameter("id")));
                    AuthSession.flashSuccess(request, "Đã đổi trạng thái học phần.");
                }
                default -> throw new IllegalArgumentException("Thao tác học vụ không hợp lệ.");
            }
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Lỗi thao tác danh mục học vụ.", e);
        }
        response.sendRedirect(request.getContextPath() + "/admin/hoc-vu");
    }
}
