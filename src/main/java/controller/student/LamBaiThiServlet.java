package controller.student;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.CauHoiLuotThi;
import model.BEAN.KyThi;
import model.BEAN.LuotThi;
import model.BEAN.User;
import model.BO.KyThiBO;
import model.BO.LuotThiBO;

@WebServlet("/student/lam-bai")
public class LamBaiThiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final LuotThiBO luotThiBO = new LuotThiBO();
    private final KyThiBO kyThiBO = new KyThiBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User student = AuthSession.getUser(request);
        Long luotId = AuthSession.parseLongOrNull(request.getParameter("luotId"));
        if (luotId == null) {
            response.sendRedirect(request.getContextPath() + "/student/lop-hoc-phan");
            return;
        }
        try {
            LuotThi lt = luotThiBO.requireOwnedAttempt(luotId, student.getId());
            if (!"IN_PROGRESS".equals(lt.getTrangThai())) {
                response.sendRedirect(request.getContextPath() + "/student/ket-qua?luotId=" + luotId);
                return;
            }
            KyThi kt = kyThiBO.findById(lt.getKyThiId());
            long remainingSeconds = Math.max(0L, Duration.between(LocalDateTime.now(), lt.getHanNopBai()).getSeconds());

            request.setAttribute("navSection", "lop-hoc-phan");
            request.setAttribute("luotThi", lt);
            request.setAttribute("kyThi", kt);
            request.setAttribute("questions", luotThiBO.loadQuestions(luotId));
            request.setAttribute("remainingSeconds", remainingSeconds);
            AuthSession.forward(request, response, "/WEB-INF/views/student/LamBaiThi.jsp");
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/student/lop-hoc-phan");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải bài thi.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        User student = AuthSession.getUser(request);
        String action = request.getParameter("action");

        try {
            if ("start".equals(action)) {
                long kyThiId = Long.parseLong(request.getParameter("kyThiId"));
                long luotId = luotThiBO.batDauThi(kyThiId, student.getId(), request.getParameter("matKhau"));
                response.sendRedirect(request.getContextPath() + "/student/lam-bai?luotId=" + luotId);
                return;
            }

            long luotId = Long.parseLong(request.getParameter("luotId"));
            List<CauHoiLuotThi> questions = luotThiBO.loadQuestions(luotId);
            Map<Long, List<Long>> answers = new HashMap<>();
            for (CauHoiLuotThi q : questions) {
                String[] selected = request.getParameterValues("q_" + q.getCauHoiId());
                if (selected != null) {
                    List<Long> ids = new ArrayList<>();
                    for (String s : selected) {
                        Long optId = AuthSession.parseLongOrNull(s);
                        if (optId != null) ids.add(optId);
                    }
                    if (!ids.isEmpty()) {
                        answers.put(q.getCauHoiId(), ids);
                    }
                }
            }

            boolean submitNow = "submit".equals(action);
            luotThiBO.luuVaNopBai(luotId, student.getId(), answers, submitNow);
            if (submitNow) {
                AuthSession.flashSuccess(request, "Đã nộp bài thành công.");
                response.sendRedirect(request.getContextPath() + "/student/ket-qua?luotId=" + luotId);
            } else {
                AuthSession.flashSuccess(request, "Đã lưu tạm đáp án.");
                response.sendRedirect(request.getContextPath() + "/student/lam-bai?luotId=" + luotId);
            }
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            String ma = request.getParameter("maHocPhan");
            if (ma != null && !ma.isBlank()) {
                response.sendRedirect(request.getContextPath() + "/student/lop-hoc-phan?ma=" + ma);
            } else {
                response.sendRedirect(request.getContextPath() + "/student/lop-hoc-phan");
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi lưu hoặc nộp bài thi.", e);
        }
    }
}
