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
import model.BEAN.HocKy;
import model.BEAN.KyThi;
import model.BEAN.LuotThi;
import model.BEAN.User;
import model.BO.HocVuBO;
import model.BO.KyThiBO;
import model.BO.LuotThiBO;

@WebServlet("/student/ket-qua")
public class KetQuaThiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LuotThiBO luotThiBO = new LuotThiBO();
    private final KyThiBO kyThiBO = new KyThiBO();
    private final HocVuBO hocVuBO = new HocVuBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User student = AuthSession.getUser(request);
        Long luotId = AuthSession.parseLongOrNull(request.getParameter("luotId"));
        try {
            if (luotId == null) {
                String rawHocKyId = request.getParameter("hocKyId");
                Long hocKyId = AuthSession.parseLongOrNull(rawHocKyId);
                if (rawHocKyId != null && !rawHocKyId.isBlank() && (hocKyId == null || hocKyId <= 0)) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Học kỳ không hợp lệ.");
                    return;
                }
                List<HocKy> hocKyList = hocVuBO.listHocKy(false);
                if (hocKyId != null && hocKyList.stream().noneMatch(hk -> hk.getId() == hocKyId.longValue())) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Học kỳ không tồn tại.");
                    return;
                }
                request.setAttribute("navSection", "ket-qua");
                request.setAttribute("hocKyList", hocKyList);
                request.setAttribute("selectedHocKyId", hocKyId);
                request.setAttribute("historyList", luotThiBO.historyByStudent(student.getId(), hocKyId));
                AuthSession.forward(request, response, "/WEB-INF/views/student/LichSuThi.jsp");
                return;
            }

            LuotThi lt = luotThiBO.findForReview(luotId, student.getId(), false);
            if ("IN_PROGRESS".equals(lt.getTrangThai())) {
                response.sendRedirect(request.getContextPath() + "/student/lam-bai?luotId=" + luotId);
                return;
            }
            KyThi kt = kyThiBO.findById(lt.getKyThiId());
            boolean allowReview = luotThiBO.canReviewAnswers(kt);
            request.setAttribute("navSection", "ket-qua");
            request.setAttribute("luotThi", lt);
            request.setAttribute("kyThi", kt);
            request.setAttribute("soLuotDaLam", luotThiBO.countAttemptsByStudent(lt.getKyThiId(), student.getId()));
            request.setAttribute("allowReview", allowReview);
            if (allowReview) {
                request.setAttribute("questions", luotThiBO.loadQuestions(luotId));
            }
            request.setAttribute("backUrl", "/student/ket-qua");
            AuthSession.forward(request, response, "/WEB-INF/views/student/KetQuaThi.jsp");
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/student/ket-qua");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải kết quả thi.", e);
        }
    }
}
