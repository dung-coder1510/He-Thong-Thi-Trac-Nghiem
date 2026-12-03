package controller.student;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.KyThi;
import model.BEAN.LuotThi;
import model.BEAN.User;
import model.BO.KyThiBO;
import model.BO.LopHocPhanBO;
import model.BO.LuotThiBO;

@WebServlet("/student/home")
public class StudentHomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final KyThiBO kyThiBO = new KyThiBO();
    private final LuotThiBO luotThiBO = new LuotThiBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User student = AuthSession.getUser(request);
        try {
            List<KyThi> kyThiList = kyThiBO.listAllForStudent(student.getId());
            List<LuotThi> historyList = luotThiBO.historyByStudent(student.getId());

            long openExamCount = kyThiList.stream().filter(KyThi::isDangTrongGioMo).count();
            long completedAttemptCount = historyList.stream()
                    .filter(lt -> !"IN_PROGRESS".equals(lt.getTrangThai()))
                    .count();

            request.setAttribute("navSection", "home");
            request.setAttribute("lopList", lopBO.listBySinhVien(student.getId()));
            request.setAttribute("kyThiList", kyThiList);
            request.setAttribute("historyList", historyList);
            request.setAttribute("openExamCount", openExamCount);
            request.setAttribute("completedAttemptCount", completedAttemptCount);
            AuthSession.forward(request, response, "/WEB-INF/views/student/StudentHome.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải trang chủ sinh viên.", e);
        }
    }
}
