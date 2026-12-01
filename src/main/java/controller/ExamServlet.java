
package controller;

import java.io.IOException;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;

import controller.auth.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bean.Attempt;
import model.bean.AuthenticatedUser;
import model.bean.Exam;
import model.bean.ExamParticipant;
import model.bo.AuthBO;
import model.bo.BankBO;
import model.bo.BankBO.InputException;
import model.bo.ExamBO;
import model.dao.AttemptDAO;

@WebServlet({"/exams", "/exams/start", "/exams/attempt", "/exams/submit", "/exams/result", "/exams/history"})
public final class ExamServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String GUEST_COOKIE = "SQEXAM";
    private static final String SESSION_GUEST = ExamServlet.class.getName() + ".guest";
    private final ExamBO exams = new ExamBO();
    private final AuthBO auth = new AuthBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        AuthSession.noStore(response);
        try {
            ExamParticipant owner = owner(request);
            switch (request.getServletPath()) {
                case "/exams" -> showCatalogOrDetails(request, response, owner);
                case "/exams/attempt" -> showAttempt(request, response, owner, id(request), ExamBO.position(request.getParameter("position")));
                case "/exams/result" -> showResult(request, response, owner);
                case "/exams/history" -> showHistory(request, response, owner);
                default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (InputException error) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException error) {
            unavailable(request, response, error);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        AuthSession.noStore(response);
        boolean json = ("/exams/attempt".equals(request.getServletPath())
                || "/exams/submit".equals(request.getServletPath())) && wantsJson(request);
        if (!AuthSession.validCsrf(request)) {
            if (json) sendJson(response, 403, "SESSION", 0);
            else response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            ExamParticipant owner = owner(request);
            switch (request.getServletPath()) {
                case "/exams/start" -> start(request, response, owner);
                case "/exams/attempt" -> saveAnswer(request, response, owner, json);
                case "/exams/submit" -> submit(request, response, owner, json);
                default -> response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (InputException error) {
            if (json) sendJson(response, 422, "INVALID", 0);
            else response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException error) {
            if (json) {
                getServletContext().log("Could not save an exam answer.", error);
                sendJson(response, 503, "UNAVAILABLE", 0);
            } else {
                unavailable(request, response, error);
            }
        }
    }

    private ExamParticipant owner(HttpServletRequest request) throws SQLException {
        AuthenticatedUser signedIn = AuthSession.getUser(request);
        if (signedIn != null) {
            AuthenticatedUser current = auth.findActiveAccount(signedIn.getId());
            HttpSession session = request.getSession(false);
            if (current == null) {
                if (session != null) session.invalidate();
                request.setAttribute("accountExpired", true);
                return null;
            }
            if (session != null) session.setAttribute(AuthSession.USER, current);
            request.setAttribute("isAdmin", "ADMIN".equals(current.getRole()));
            return "STUDENT".equals(current.getRole()) ? new ExamParticipant(current.getId(), false) : null;
        }

        String token = guestToken(request);
        BigInteger id = exams.guest(token, false);
        if (id == null) return null;
        request.setAttribute("guestToken", token);
        return new ExamParticipant(id, true);
    }

    private static String guestToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) if (GUEST_COOKIE.equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }

    private ExamParticipant createGuest(HttpServletRequest request, HttpServletResponse response) throws SQLException {
        HttpSession session = request.getSession();
        synchronized (session) {
            String token = (String) session.getAttribute(SESSION_GUEST);
            BigInteger id = exams.guest(token, false);
            if (id == null) {
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                id = exams.guest(token, true);
                session.setAttribute(SESSION_GUEST, token);
            }
            setGuestCookie(request, response, token);
            return new ExamParticipant(id, true);
        }
    }

    private static void setGuestCookie(HttpServletRequest request, HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(GUEST_COOKIE, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        cookie.setAttribute("SameSite", "Lax");
        cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        cookie.setMaxAge(7 * 86_400 + ExamBO.MAX_DURATION * 60);
        response.addCookie(cookie);
    }

    private void showCatalogOrDetails(HttpServletRequest request, HttpServletResponse response, ExamParticipant owner)
            throws InputException, SQLException, IOException, ServletException {
        BigInteger id = BankBO.id(request.getParameter("id"));
        if (id != null) {
            showDetails(request, response, id, owner);
            return;
        }
        int page = ExamBO.page(request.getParameter("page"));
        List<Exam> entries = exams.list(false, owner == null || owner.guest(), false, request.getParameter("q"), page);
        setPage(request, entries, page);
        useActiveBanner(request, owner);
        show(request, response, "catalog.jsp");
    }

    private void useActiveBanner(HttpServletRequest request, ExamParticipant owner) throws SQLException {
        Attempt active = exams.active(owner);
        if (active != null) {
            request.setAttribute("active", active);
            request.setAttribute("activeExam", exams.adminExam(active.getExamId()));
        }
    }

    private void showDetails(HttpServletRequest request, HttpServletResponse response, BigInteger id, ExamParticipant owner)
            throws SQLException, IOException, ServletException {
        boolean guest = owner == null || owner.guest();
        Exam exam = exams.visibleExam(id);
        if (exam == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (guest && !"PUBLIC".equals(exam.getAccessMode()) && !Boolean.TRUE.equals(request.getAttribute("isAdmin"))) {
            redirect(request, response, "/login");
            return;
        }
        request.setAttribute("exam", exam);
        request.setAttribute("canStart", exams.canStart(exam));
        request.setAttribute("needsLogin", guest && !exam.isAllowGuests());
        useActiveBanner(request, owner);
        request.setAttribute("used", exams.used(exam.getId(), owner));
        request.setAttribute("latestCompleted", exams.latestCompleted(exam.getId(), owner));
        show(request, response, "details.jsp");
    }

    private void start(HttpServletRequest request, HttpServletResponse response, ExamParticipant owner)
            throws InputException, SQLException, IOException, ServletException {
        BigInteger id = id(request);
        if (Boolean.TRUE.equals(request.getAttribute("accountExpired"))) {
            redirect(request, response, "/login");
            return;
        }
        Exam exam = exams.visibleExam(id);
        if (exam == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (Boolean.TRUE.equals(request.getAttribute("isAdmin"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (owner == null || owner.guest()) {
            if (!exam.isAllowGuests() || !"PUBLIC".equals(exam.getAccessMode())) {
                redirect(request, response, "/login");
                return;
            }
            if (owner == null && exams.canStart(exam)) owner = createGuest(request, response);
        }
        try {
            if (owner == null) throw new InputException("Bài thi hiện chưa mở hoặc đã ngừng nhận lượt mới.");
            Attempt started = exams.start(id, owner, request.getParameter("password"));
            if (!started.getExamId().equals(id)) {
                response.setStatus(409);
                request.setAttribute("error", "Bạn đang làm một bài thi khác. Hãy hoàn tất lượt hiện tại trước.");
                showDetails(request, response, id, owner);
                return;
            }
            if (owner.guest() && request.getAttribute("guestToken") instanceof String token) {
                setGuestCookie(request, response, token);
            }
            redirect(request, response, "/exams/attempt?id=" + started.getId());
        } catch (InputException error) {
            response.setStatus(422);
            request.setAttribute("error", error.getMessage());
            showDetails(request, response, id, owner);
        }
    }

    private void showAttempt(HttpServletRequest request, HttpServletResponse response, ExamParticipant owner,
            BigInteger id, int position) throws SQLException, IOException, ServletException {
        Attempt attempt = exams.owned(id, owner);
        if (attempt == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (!"IN_PROGRESS".equals(attempt.getStatus())) {
            redirect(request, response, "/exams/result?id=" + id);
            return;
        }
        AttemptDAO.Progress progress = exams.progress(id);
        AttemptDAO.Question question = position <= progress.total() ? exams.question(id, position) : null;
        if (question == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        int first = ((position - 1) / ExamBO.QUESTION_BLOCK) * ExamBO.QUESTION_BLOCK + 1;
        int last = Math.min(progress.total(), first + ExamBO.QUESTION_BLOCK - 1);
        request.setAttribute("exam", exams.adminExam(attempt.getExamId()));
        request.setAttribute("attempt", attempt);
        request.setAttribute("question", question);
        request.setAttribute("progress", progress);
        request.setAttribute("position", position);
        request.setAttribute("positions", exams.positions(id, first, last));
        request.setAttribute("firstPosition", first);
        request.setAttribute("lastPosition", last);
        request.setAttribute("serverTime", System.currentTimeMillis());
        request.setAttribute("deadline", attempt.getDeadlineAt().toInstant(ZoneOffset.UTC).toEpochMilli());
        show(request, response, "attempt.jsp");
    }

    private void saveAnswer(HttpServletRequest request, HttpServletResponse response, ExamParticipant owner, boolean json)
            throws InputException, SQLException, IOException, ServletException {
        BigInteger id = id(request);
        int position = ExamBO.position(request.getParameter("position"));
        AttemptDAO.Save saved = exams.saveAnswer(id, owner, position, request.getParameterValues("previous"),
                request.getParameterValues("option"));
        if (json) {
            int status = switch (saved.state()) {
                case "SAVED", "COMPLETE" -> 200;
                case "CONFLICT" -> 409;
                case "MISSING" -> 404;
                default -> 422;
            };
            sendJson(response, status, saved.state(), saved.answered());
            return;
        }
        switch (saved.state()) {
            case "COMPLETE" -> redirect(request, response, "/exams/result?id=" + id);
            case "SAVED" -> redirect(request, response, "/exams/attempt?id=" + id + "&position=" + position);
            case "MISSING" -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            default -> {
                response.setStatus("CONFLICT".equals(saved.state()) ? 409 : 422);
                request.setAttribute("error", "CONFLICT".equals(saved.state())
                        ? "Đáp án đã thay đổi ở một tab khác. Hãy kiểm tra lại lựa chọn."
                        : "Phương án trả lời không hợp lệ.");
                showAttempt(request, response, owner, id, position);
            }
        }
    }

    private void submit(HttpServletRequest request, HttpServletResponse response, ExamParticipant owner, boolean json)
            throws InputException, SQLException, IOException {
        BigInteger id = id(request);
        if (exams.submit(id, owner) == null) {
            if (json) sendJson(response, 404, "MISSING", 0);
            else response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (json) sendJson(response, 200, "COMPLETE", 0);
        else redirect(request, response, "/exams/result?id=" + id);
    }

    private void showResult(HttpServletRequest request, HttpServletResponse response, ExamParticipant owner)
            throws InputException, SQLException, IOException, ServletException {
        BigInteger id = id(request);
        Attempt attempt = exams.owned(id, owner);
        if (attempt == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if ("IN_PROGRESS".equals(attempt.getStatus())) {
            redirect(request, response, "/exams/attempt?id=" + id);
            return;
        }
        request.setAttribute("attempt", attempt);
        request.setAttribute("exam", exams.adminExam(attempt.getExamId()));
        request.setAttribute("progress", exams.progress(id));
        show(request, response, "result.jsp");
    }

    private void showHistory(HttpServletRequest request, HttpServletResponse response, ExamParticipant owner)
            throws InputException, SQLException, IOException, ServletException {
        if (owner == null || owner.guest()) {
            if (Boolean.TRUE.equals(request.getAttribute("isAdmin"))) response.sendError(HttpServletResponse.SC_FORBIDDEN);
            else redirect(request, response, "/login");
            return;
        }
        int page = ExamBO.page(request.getParameter("page"));
        useActiveBanner(request, owner);
        setPage(request, exams.history(owner, page), page);
        show(request, response, "history.jsp");
    }

    private static void setPage(HttpServletRequest request, List<?> items, int page) {
        request.setAttribute("items", items.subList(0, Math.min(items.size(), ExamBO.PAGE_SIZE)));
        request.setAttribute("hasNext", items.size() > ExamBO.PAGE_SIZE);
        request.setAttribute("pageNo", page);
    }

    private static BigInteger id(HttpServletRequest request) throws InputException {
        BigInteger id = BankBO.id(request.getParameter("id"));
        if (id == null) throw new InputException("Thiếu mã định danh.");
        return id;
    }

    private static boolean wantsJson(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }

    private static void sendJson(HttpServletResponse response, int status, String state, int answered) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json; charset=UTF-8");
        response.getWriter().write("{\"state\":\"" + state + "\",\"answered\":" + answered + "}");
    }

    private static void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        AuthSession.show(request, response, "/WEB-INF/views/exam/live/" + view);
    }

    private static void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    private void unavailable(HttpServletRequest request, HttpServletResponse response, SQLException error) throws IOException {
        getServletContext().log("Could not access an exam attempt.", error);
        request.setAttribute("errorTitle", "Chưa xử lý được yêu cầu về bài thi");
        request.setAttribute("errorBackPath", "/exams");
        request.setAttribute("errorBackLabel", "Danh sách bài thi");
        response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
    }
}
