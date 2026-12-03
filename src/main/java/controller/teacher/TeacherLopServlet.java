package controller.teacher;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.LopHocPhan;
import model.BEAN.User;
import model.BO.LopHocPhanBO;
import model.BO.UserBO;

@WebServlet("/teacher/lop-hoc-phan")
public class TeacherLopServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User teacher = AuthSession.getUser(request);
        String ma = request.getParameter("ma");
        try {
            request.setAttribute("navSection", "lop-hoc-phan");
            if (ma == null || ma.isBlank()) {
                request.setAttribute("lopList", lopBO.listByGiaoVien(teacher.getId()));
                AuthSession.forward(request, response, "/WEB-INF/views/teacher/TeacherHome.jsp");
                return;
            }
            LopHocPhan lop = lopBO.requireTeacherOwnsClass(ma, teacher.getId());
            request.setAttribute("lop", lop);
            request.setAttribute("sinhVienList", lopBO.getDanhSachSinhVien(lop.getMaHocPhan()));
            AuthSession.forward(request, response, "/WEB-INF/views/teacher/LopHocPhanChiTiet.jsp");
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (SQLException e) {
            throw new ServletException("Không thể tải chi tiết lớp học phần.", e);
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
        String ma = request.getParameter("maHocPhan");
        String action = request.getParameter("action");
        try {
            lopBO.requireTeacherOwnsClass(ma, teacher.getId());
            switch (action == null ? "" : action) {
                case "addExisting" -> {
                    lopBO.addSinhVienByKeyword(ma, request.getParameter("keyword"), teacher.getId());
                    AuthSession.flashSuccess(request, "Đã thêm sinh viên vào lớp học phần.");
                }
                case "createAndAdd" -> {
                    userBO.createStudentAndEnroll(ma,
                            request.getParameter("username"),
                            request.getParameter("password"),
                            request.getParameter("hoTen"),
                            request.getParameter("maSoSinhVien"),
                            request.getParameter("email"),
                            teacher.getId());
                    AuthSession.flashSuccess(request, "Đã tạo tài khoản sinh viên và thêm vào lớp.");
                }
                case "remove" -> {
                    lopBO.removeSinhVien(ma, Long.parseLong(request.getParameter("sinhVienId")), teacher.getId());
                    AuthSession.flashSuccess(request, "Đã gỡ sinh viên khỏi lớp.");
                }
                default -> throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật danh sách sinh viên.", e);
        }
        String encodedMa = URLEncoder.encode(ma == null ? "" : ma, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/teacher/lop-hoc-phan?ma=" + encodedMa);
    }
}
