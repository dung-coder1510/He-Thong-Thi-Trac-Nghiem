package controller.teacher;

import java.io.IOException;
import java.sql.SQLException;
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
import model.BEAN.CauHoiMauDe;
import model.BEAN.HocPhan;
import model.BEAN.MauDeThi;
import model.BEAN.QuyTacMaTranDe;
import model.BEAN.User;
import model.BO.CauHoiBO;
import model.BO.HocVuBO;
import model.BO.MauDeThiBO;

@WebServlet("/teacher/mau-de-thi")
public class MauDeThiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final MauDeThiBO mauDeBO = new MauDeThiBO();
    private final CauHoiBO cauHoiBO = new CauHoiBO();
    private final HocVuBO hocVuBO = new HocVuBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User teacher = AuthSession.getUser(request);
        String action = request.getParameter("action");
        try {
            request.setAttribute("navSection", "mau-de-thi");
            List<HocPhan> hocPhanList = hocVuBO.listHocPhanByGiaoVien(teacher.getId());
            if (hocPhanList.isEmpty()) {
                hocPhanList = hocVuBO.listHocPhan(true);
            }
            request.setAttribute("hocPhanList", hocPhanList);

            if ("preview".equals(action)) {
                long id = Long.parseLong(request.getParameter("id"));
                MauDeThi mauDe = mauDeBO.findById(id);
                if (mauDe == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("mauDe", mauDe);
                try {
                    request.setAttribute("drawnQuestions", mauDeBO.rutDe(id, teacher.getId()));
                } catch (IllegalArgumentException e) {
                    request.setAttribute("errorMessage", e.getMessage());
                }
                AuthSession.forward(request, response, "/WEB-INF/views/teacher/MauDeThiPreview.jsp");
                return;
            }

            if ("new".equals(action) || "edit".equals(action)) {
                Long id = AuthSession.parseLongOrNull(request.getParameter("id"));
                MauDeThi mauDe = id == null ? null : mauDeBO.findById(id);
                Long hocPhanId = mauDe != null ? mauDe.getHocPhanId()
                        : AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
                if (hocPhanId == null && !hocPhanList.isEmpty()) {
                    hocPhanId = hocPhanList.get(0).getId();
                }
                request.setAttribute("mauDe", mauDe);
                request.setAttribute("selectedHocPhanId", hocPhanId);
                if (hocPhanId != null) {
                    request.setAttribute("chuongList", cauHoiBO.listChuong(hocPhanId, true));
                    request.setAttribute("cauHoiBank",
                            cauHoiBO.search(hocPhanId, null, null, null, teacher.getId(), false));
                }
                Map<Long, String> questionRuleMap = new HashMap<>();
                if (mauDe != null) {
                    for (CauHoiMauDe item : mauDe.getCauHoiList()) {
                        questionRuleMap.put(item.getCauHoiId(), item.getLoaiQuyTac());
                    }
                }
                request.setAttribute("questionRuleMap", questionRuleMap);
                AuthSession.forward(request, response, "/WEB-INF/views/teacher/MauDeThiForm.jsp");
                return;
            }

            Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));
            String cheDo = request.getParameter("cheDo");
            request.setAttribute("mauDeList", mauDeBO.search(hocPhanId, cheDo, teacher.getId(), false));
            AuthSession.forward(request, response, "/WEB-INF/views/teacher/MauDeThiList.jsp");
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/teacher/mau-de-thi");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải ngân hàng mẫu đề.", e);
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
        Long hocPhanId = AuthSession.parseLongOrNull(request.getParameter("hocPhanId"));

        try {
            if ("delete".equals(action)) {
                mauDeBO.softDelete(Long.parseLong(request.getParameter("id")), teacher.getId(), false);
                AuthSession.flashSuccess(request, "Đã xóa mềm mẫu đề.");
                response.sendRedirect(request.getContextPath() + "/teacher/mau-de-thi");
                return;
            }

            if (hocPhanId == null) {
                throw new IllegalArgumentException("Chọn học phần cho mẫu đề.");
            }
            String cheDo = request.getParameter("cheDoTaoDe");
            List<CauHoiMauDe> cauHoiList = parseSelectedQuestions(request, cheDo);
            List<QuyTacMaTranDe> ruleList = parseMatrixRules(request, cheDo);

            long savedId = mauDeBO.save(
                    id,
                    hocPhanId,
                    request.getParameter("tieuDe"),
                    request.getParameter("moTa"),
                    cheDo,
                    request.getParameter("phamViChiaSe"),
                    cauHoiList,
                    ruleList,
                    teacher.getId(),
                    false);
            AuthSession.flashSuccess(request, "Đã lưu mẫu đề thành công.");
            response.sendRedirect(request.getContextPath() + "/teacher/mau-de-thi?action=preview&id=" + savedId);
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
            if (id != null) {
                response.sendRedirect(request.getContextPath() + "/teacher/mau-de-thi?action=edit&id=" + id);
            } else {
                response.sendRedirect(request.getContextPath() + "/teacher/mau-de-thi?action=new"
                        + (hocPhanId != null ? "&hocPhanId=" + hocPhanId : ""));
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi lưu mẫu đề.", e);
        }
    }

    private static List<CauHoiMauDe> parseSelectedQuestions(HttpServletRequest request, String cheDo) {
        List<CauHoiMauDe> list = new ArrayList<>();
        if ("MATRIX".equals(cheDo)) return list;

        String[] allIds = request.getParameterValues("questionIds");
        if (allIds == null) return list;

        int order = 1;
        for (String qIdStr : allIds) {
            Long qId = AuthSession.parseLongOrNull(qIdStr);
            if (qId == null) continue;
            if ("FIXED".equals(cheDo)) {
                if ("1".equals(request.getParameter("fixed_" + qId))) {
                    CauHoiMauDe item = new CauHoiMauDe();
                    item.setCauHoiId(qId);
                    item.setLoaiQuyTac("FIXED");
                    item.setThuTuHienThi(order++);
                    list.add(item);
                }
            } else if ("HYBRID".equals(cheDo)) {
                String mode = request.getParameter("hybrid_" + qId);
                if ("PINNED".equals(mode) || "EXCLUDED".equals(mode)) {
                    CauHoiMauDe item = new CauHoiMauDe();
                    item.setCauHoiId(qId);
                    item.setLoaiQuyTac(mode);
                    item.setThuTuHienThi("PINNED".equals(mode) ? order++ : null);
                    list.add(item);
                }
            }
        }
        return list;
    }

    private static List<QuyTacMaTranDe> parseMatrixRules(HttpServletRequest request, String cheDo) {
        List<QuyTacMaTranDe> list = new ArrayList<>();
        if ("FIXED".equals(cheDo)) return list;

        String[] chuongIds = request.getParameterValues("ruleChuongId");
        String[] doKhos = request.getParameterValues("ruleDoKho");
        String[] soLuongs = request.getParameterValues("ruleSoLuong");
        if (soLuongs == null) return list;

        for (int i = 0; i < soLuongs.length; i++) {
            int qty = AuthSession.parseIntOrDefault(soLuongs[i], 0);
            if (qty <= 0) continue;
            QuyTacMaTranDe r = new QuyTacMaTranDe();
            r.setChuongId(chuongIds != null && i < chuongIds.length ? AuthSession.parseLongOrNull(chuongIds[i]) : null);
            String dk = doKhos != null && i < doKhos.length ? doKhos[i] : "";
            r.setDoKho(dk == null || dk.isBlank() ? null : dk.trim());
            r.setSoLuongCau(qty);
            list.add(r);
        }
        return list;
    }
}
