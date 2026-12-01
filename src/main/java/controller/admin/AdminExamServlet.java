
package controller.admin;

import java.io.IOException;
import java.math.BigInteger;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import config.ExamTime;
import controller.auth.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.Attempt;
import model.bean.BankTest;
import model.bean.Exam;
import model.bo.BankBO;
import model.bo.BankBO.InputException;
import model.bo.ExamBO;

@WebServlet({"/admin/exams", "/admin/exams/edit", "/admin/exams/results", "/admin/exam-results"})
public final class AdminExamServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final ExamBO exams = new ExamBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            switch (request.getServletPath()) {
                case "/admin/exams" -> list(request, response, false);
                case "/admin/exam-results" -> list(request, response, true);
                case "/admin/exams/edit" -> edit(request, response, BankBO.id(request.getParameter("id")), false);
                case "/admin/exams/results" -> results(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (InputException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException error) {
            unavailable(request, response, error);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        BigInteger id;
        try {
            id = BankBO.id(request.getParameter("id"));
        } catch (InputException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        String action = request.getParameter("action");
        try {
            switch (request.getServletPath()) {
                case "/admin/exams/edit" -> save(request, response, id, action);
                case "/admin/exams" -> changeStatus(request, response, id, action);
                default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (InputException error) {
            response.setStatus(422);
            request.setAttribute("error", error.getMessage());
            if ("/admin/exams/edit".equals(request.getServletPath())) edit(request, response, id, true);
            else try {
                list(request, response, false);
            } catch (InputException | SQLException viewError) {
                getServletContext().log("Could not render exam list after validation.", viewError);
                response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            }
        } catch (SQLException error) {
            unavailable(request, response, error);
        }
    }

    private void save(HttpServletRequest request, HttpServletResponse response, BigInteger id, String action)
            throws SQLException, InputException, IOException {
        if (!"save".equals(action) && !"publish".equals(action)) throw new InputException("Chọn lưu bài thi hoặc phát hành.");
        boolean publish = "publish".equals(action);
        ExamBO.Form form = new ExamBO.Form(request.getParameter("title"), request.getParameter("description"),
                request.getParameter("sourceId"), request.getParameter("mode"), "1".equals(request.getParameter("guests")),
                request.getParameter("opens"), request.getParameter("closes"), request.getParameter("duration"),
                request.getParameter("maxAttempts"), request.getParameter("password"));
        BigInteger saved = exams.save(id, form, AuthSession.getUser(request).getId(), publish);
        String message = publish ? "Đã phát hành bài thi và chốt nguồn câu hỏi."
                : id == null ? "Đã tạo bản nháp bài thi." : "Đã cập nhật bài thi.";
        redirect(request, response, "/admin/exams/edit?id=" + saved, message);
    }

    private void changeStatus(HttpServletRequest request, HttpServletResponse response, BigInteger id, String action)
            throws SQLException, InputException, IOException {
        boolean archive = "archive".equals(action);
        if (id == null || (!archive && !"close".equals(action))) throw new InputException("Thao tác bài thi không hợp lệ.");
        if (!exams.changeStatus(id, archive)) throw new InputException("Bài thi không còn ở trạng thái có thể thực hiện thao tác này.");
        redirect(request, response, "/admin/exams", archive ? "Đã đưa bài thi vào lưu trữ."
                : "Đã ngừng nhận lượt mới. Những lượt đang làm vẫn được tiếp tục.");
    }

    private void list(HttpServletRequest request, HttpServletResponse response, boolean results)
            throws SQLException, InputException, ServletException, IOException {
        int page = ExamBO.page(request.getParameter("page"));
        boolean archived = results || "1".equals(request.getParameter("archived"));
        setPage(request, exams.list(true, false, archived, request.getParameter("q"), page), page);
        request.setAttribute("resultsIndex", results);
        show(request, response, "list.jsp", results);
    }

    private void edit(HttpServletRequest request, HttpServletResponse response, BigInteger id, boolean submitted)
            throws ServletException, IOException {
        try {
            Exam exam = id == null ? null : exams.adminExam(id);
            if (id != null && exam == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            boolean published = exam != null && !"DRAFT".equals(exam.getStatus());
            boolean readOnly = published && !"PUBLISHED".equals(exam.getStatus());
            BankTest current = exam == null ? null : exams.source(exam.getTestVersionId());
            List<BankTest> sources = published ? List.of() : exams.sources();
            if (!published && current != null && sources.stream().noneMatch(item -> item.getId().equals(current.getId()))) {
                sources = new java.util.ArrayList<>(sources);
                sources.add(current);
            }
            String selected = submitted ? request.getParameter("sourceId") : exam == null || exam.getTestVersionId() == null
                    ? "" : exam.getTestVersionId().toString();
            request.setAttribute("sources", sources);
            request.setAttribute("selectedSource", selected);
            request.setAttribute("currentSource", current);
            request.setAttribute("exam", exam);
            LocalDateTime minimum = ExamTime.currentMinute();
            boolean keepOpen = published && !readOnly && exam.getOpensAt() != null && exam.getOpensAt().isBefore(minimum);
            boolean keepClose = published && !readOnly && exam.getClosesAt() != null && exam.getClosesAt().isBefore(minimum);
            request.setAttribute("minimumSchedule", ExamTime.input(minimum));
            request.setAttribute("minimumClose", ExamTime.input(minimum.plusMinutes(1)));
            request.setAttribute("serverNow", System.currentTimeMillis());
            request.setAttribute("keepOpen", keepOpen);
            request.setAttribute("keepClose", keepClose);
            String currentOpen = exam == null || keepOpen ? "" : exam.getOpensInput();
            String currentClose = exam == null || keepClose ? "" : exam.getClosesInput();
            request.setAttribute("formOpens", submitted ? request.getParameter("opens") : currentOpen);
            request.setAttribute("formCloses", submitted ? request.getParameter("closes") : currentClose);
            request.setAttribute("published", published);
            request.setAttribute("readOnly", readOnly);
            request.setAttribute("submitted", submitted);
            request.setAttribute("hasPassword", id != null && exams.hasPassword(id));
            show(request, response, "edit.jsp", false);
        } catch (SQLException error) {
            unavailable(request, response, error);
        }
    }

    private void results(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, InputException, ServletException, IOException {
        BigInteger id = BankBO.id(request.getParameter("id"));
        Exam exam = id == null ? null : exams.adminExam(id);
        if (exam == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        int page = ExamBO.page(request.getParameter("page"));
        BigInteger studentId = BankBO.id(request.getParameter("studentId"));
        request.setAttribute("exam", exam);
        if (studentId == null) {
            request.setAttribute("totals", exams.totals(id));
            setPage(request, exams.students(id, request.getParameter("q"), page), page);
        } else {
            List<Attempt> attempts = exams.studentAttempts(id, studentId, page);
            if (attempts.isEmpty() && page == 1) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("studentId", studentId);
            setPage(request, attempts, page);
        }
        show(request, response, "results.jsp", true);
    }

    private static void setPage(HttpServletRequest request, List<?> items, int page) {
        request.setAttribute("items", items.subList(0, Math.min(items.size(), ExamBO.PAGE_SIZE)));
        request.setAttribute("hasNext", items.size() > ExamBO.PAGE_SIZE);
        request.setAttribute("pageNo", page);
    }

    private static void show(HttpServletRequest request, HttpServletResponse response, String view, boolean results)
            throws ServletException, IOException {
        request.setAttribute("adminSection", results ? "results" : "exams");
        BankView.show(request, response, "/WEB-INF/views/admin/exams/" + view);
    }

    private static void redirect(HttpServletRequest request, HttpServletResponse response, String path, String message)
            throws IOException {
        BankFeedback.save(request, path, message);
        response.sendRedirect(request.getContextPath() + path);
    }

    private void unavailable(HttpServletRequest request, HttpServletResponse response, SQLException error) throws IOException {
        getServletContext().log("Could not access exams or results.", error);
        request.setAttribute("errorTitle", "Chưa xử lý được yêu cầu về bài thi");
        request.setAttribute("errorBackPath", "/admin/exams");
        request.setAttribute("errorBackLabel", "Bài thi");
        response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
    }
}
