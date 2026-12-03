package controller.teacher;

import java.io.IOException;
import java.sql.SQLException;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.User;
import model.BO.LopHocPhanBO;

@WebServlet("/teacher/home")
public class TeacherHomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LopHocPhanBO lopBO = new LopHocPhanBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User teacher = AuthSession.getUser(request);
        try {
            request.setAttribute("navSection", "home");
            request.setAttribute("lopList", lopBO.listByGiaoVien(teacher.getId()));
            AuthSession.forward(request, response, "/WEB-INF/views/teacher/TeacherHome.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải trang chủ giáo viên.", e);
        }
    }
}
