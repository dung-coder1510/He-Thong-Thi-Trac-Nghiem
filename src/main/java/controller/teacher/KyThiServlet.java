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
import model.BEAN.KyThi;
import model.BEAN.LopHocPhan;
import model.BEAN.LuotThi;
import model.BEAN.User;
import model.BO.KyThiBO;
import model.BO.LopHocPhanBO;
import model.BO.LuotThiBO;
import model.BO.MauDeThiBO;

@WebServlet("/teacher/ky-thi")
public class KyThiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final KyThiBO kyThiBO = new KyThiBO();
    private final LopHocPhanBO lopBO = new LopHocPhanBO();
    private final MauDeThiBO mauDeBO = new MauDeThiBO();
    private final LuotThiBO luotThiBO = new LuotThiBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User teacher = AuthSession.getUser(request);
        String action = request.getParameter("action");
        try {
            request.setAttribute("navSection", "ky-thi");
            List<LopHocPhan> lopList = lopBO.listByGiaoVien(teacher.getId());
            request.setAttribute("lopList", lopList);

            if ("results".equals(action)) {
                long id = Long.parseLong(request.getParameter("id"));
                KyThi kt = kyThiBO.requireTeacherOwnsExam(id, teacher.getId());
                request.setAttribute("kyThi", kt);
                request.setAttribute("thongKe", kyThiBO.getThongKe(id));
                request.setAttribute("ketQuaList", kyThiBO.getKetQuaLop(id));
                AuthSession.forward(request, response, "/WEB-INF/views/teacher/KetQuaLop.jsp");
                return;
            }

            if ("review".equals(action)) {
                long luotId = Long.parseLong(request.getParameter("luotId"));
                LuotThi lt = luotThiBO.findForReview(luotId, teacher.getId(), true);
                KyThi kt = kyThiBO.findById(lt.getKyThiId());
                request.setAttribute("luotThi", lt);
                request.setAttribute("kyThi", kt);
                request.setAttribute("questions", luotThiBO.loadQuestions(luotId));
                request.setAttribute("allowReview", true);
                request.setAttribute("backUrl", "/teacher/ky-thi?action=results&id=" + lt.getKyThiId());
                AuthSession.forward(request, response, "/WEB-INF/views/student/KetQuaThi.jsp");
                return;
            }

            if ("new".equals(action) || "edit".equals(action)) {
                Long id = AuthSession.parseLongOrNull(request.getParameter("id"));
                KyThi kt = id == null ? null : kyThiBO.requireTeacherOwnsExam(id, teacher.getId());
                String maHocPhan = kt != null ? kt.getMaHocPhan() : request.getParameter("maHocPhan");
                if ((maHocPhan == null || maHocPhan.isBlank()) && !lopList.isEmpty()) {
                    maHocPhan = lopList.get(0).getMaHocPhan();
                }
                request.setAttribute("kyThi", kt);
                request.setAttribute("selectedMaHocPhan", maHocPhan);
                if (maHocPhan != null && !maHocPhan.isBlank()) {
                    LopHocPhan lop = lopBO.findByMaHocPhan(maHocPhan);
                    if (lop != null) {
                        request.setAttribute("mauDeList",
                                mauDeBO.listReadyByHocPhan(lop.getHocPhanId(), teacher.getId()));
                    }
                }
                AuthSession.forward(request, response, "/WEB-INF/views/teacher/KyThiForm.jsp");
                return;
            }

            String maHocPhan = request.getParameter("maHocPhan");
            String keyword = request.getParameter("q");
            request.setAttribute("kyThiList", kyThiBO.listByGiaoVien(teacher.getId(), maHocPhan, keyword));
            AuthSession.forward(request, response, "/WEB-INF/views/teacher/KyThiList.jsp");
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/teacher/ky-thi");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh sách kỳ thi.", e);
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
        Long id = AuthSession.parseLongOrNull(request.getParameter("id"));
        try {
            switch (action == null ? "" : action) {
                case "save", "publish" -> {
                    long savedId = kyThiBO.save(
                            id,
                            request.getParameter("maHocPhan"),
                            Long.parseLong(request.getParameter("mauDeThiId")),
                            request.getParameter("tieuDe"),
                            request.getParameter("moTa"),
                            request.getParameter("phamViRutDe"),
                            "1".equals(request.getParameter("tronCauHoi")),
                            "1".equals(request.getParameter("tronDapAn")),
                            request.getParameter("thoiGianMo"),
                            request.getParameter("thoiGianDong"),
                            AuthSession.parseIntOrDefault(request.getParameter("thoiLuongPhut"), 45),
                            AuthSession.parseIntOrDefault(request.getParameter("soLuotToiDa"), 1),
                            request.getParameter("matKhau"),
                            request.getParameter("chinhSachXemDapAn"),
                            teacher.getId(),
                            "publish".equals(action));
                    AuthSession.flashSuccess(request, "publish".equals(action)
                            ? "Đã phát hành kỳ thi thành công." : "Đã lưu kỳ thi.");
                    response.sendRedirect(request.getContextPath() + "/teacher/ky-thi?action=edit&id=" + savedId);
                    return;
                }
                case "close" -> {
                    kyThiBO.changeStatus(Long.parseLong(request.getParameter("id")), "CLOSED", teacher.getId());
                    AuthSession.flashSuccess(request, "Đã đóng kỳ thi.");
                }
                case "archive" -> {
                    kyThiBO.changeStatus(Long.parseLong(request.getParameter("id")), "ARCHIVED", teacher.getId());
                    AuthSession.flashSuccess(request, "Đã lưu trữ kỳ thi.");
                }
                case "delete" -> {
                    kyThiBO.deleteDraft(Long.parseLong(request.getParameter("id")), teacher.getId());
                    AuthSession.flashSuccess(request, "Đã xóa bản nháp kỳ thi.");
                }
                default -> throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
            response.sendRedirect(request.getContextPath() + "/teacher/ky-thi");
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            if (id != null) {
                response.sendRedirect(request.getContextPath() + "/teacher/ky-thi?action=edit&id=" + id);
            } else {
                response.sendRedirect(request.getContextPath() + "/teacher/ky-thi");
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý kỳ thi.", e);
        }
    }
}
