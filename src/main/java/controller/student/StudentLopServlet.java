package controller.student;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.KyThi;
import model.BEAN.LopHocPhan;
import model.BEAN.User;
import model.BO.KyThiBO;
import model.BO.LopHocPhanBO;

@WebServlet("/student/lop-hoc-phan")
public class StudentLopServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final KyThiBO kyThiBO = new KyThiBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User student = AuthSession.getUser(request);
        String ma = request.getParameter("ma");
        String view = request.getParameter("view");
        try {
            if (ma == null || ma.isBlank()) {
                List<LopHocPhan> lopList = lopBO.listBySinhVien(student.getId());
                if ("ky-thi".equals(view)) {
                    List<KyThi> allExams = kyThiBO.listAllForStudent(student.getId());
                    Map<String, List<KyThi>> examsByClass = new LinkedHashMap<>();
                    for (LopHocPhan lopItem : lopList) {
                        examsByClass.put(lopItem.getMaHocPhan(), new ArrayList<>());
                    }
                    for (KyThi kt : allExams) {
                        examsByClass
                                .computeIfAbsent(kt.getMaHocPhan(), k -> new ArrayList<>())
                                .add(kt);
                    }
                    request.setAttribute("navSection", "ky-thi-theo-lop");
                    request.setAttribute("lopList", lopList);
                    request.setAttribute("examsByClass", examsByClass);
                    AuthSession.forward(request, response, "/WEB-INF/views/student/KyThiTheoLop.jsp");
                    return;
                }
                request.setAttribute("navSection", "lop-hoc-phan");
                request.setAttribute("lopList", lopList);
                AuthSession.forward(request, response, "/WEB-INF/views/student/LopCuaToi.jsp");
                return;
            }
            request.setAttribute("navSection", "lop-hoc-phan");
            LopHocPhan lop = lopBO.requireStudentInClass(ma, student.getId());
            request.setAttribute("lop", lop);
            request.setAttribute("kyThiList", kyThiBO.listByLopForStudent(lop.getMaHocPhan(), student.getId()));
            AuthSession.forward(request, response, "/WEB-INF/views/student/KyThiLop.jsp");
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/student/lop-hoc-phan");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh sách lớp hoặc kỳ thi.", e);
        }
    }
}
