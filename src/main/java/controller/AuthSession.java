package controller;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.BEAN.User;

/**
 * Tiện ích quản lý phiên đăng nhập, CSRF token, flash message và forward view.
 */
public final class AuthSession {

    public static final String USER = "authUser";
    public static final String CSRF = "csrfToken";
    private static final String FLASH_OK = "flashSuccess";
    private static final String FLASH_ERR = "flashError";
    private static final SecureRandom RANDOM = new SecureRandom();

    private AuthSession() {
    }

    public static void noStore(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
    }

    public static User getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute(USER);
    }

    public static String homePath(User user) {
        if (user == null || user.getVaiTro() == null) return "/lop-hoc-phan";
        return switch (user.getVaiTro().toUpperCase()) {
            case "ADMIN" -> "/admin/home";
            case "TEACHER" -> "/teacher/home";
            default -> "/student/home";
        };
    }

    public static void signIn(HttpServletRequest request, User user) {
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute(USER, user);
        ensureCsrf(request);
    }

    public static void signOut(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    public static String ensureCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(CSRF);
        if (token == null) {
            byte[] bytes = new byte[24];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CSRF, token);
        }
        return token;
    }

    public static boolean validCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        String expected = (String) session.getAttribute(CSRF);
        String actual = request.getParameter("_csrf");
        if (expected == null || actual == null) return false;
        return MessageDigest.isEqual(expected.getBytes(), actual.getBytes());
    }

    public static void flashSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_OK, message);
    }

    public static void flashError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_ERR, message);
    }

    public static void consumeFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        Object ok = session.getAttribute(FLASH_OK);
        if (ok != null) {
            request.setAttribute("successMessage", ok);
            session.removeAttribute(FLASH_OK);
        }
        Object err = session.getAttribute(FLASH_ERR);
        if (err != null) {
            request.setAttribute("errorMessage", err);
            session.removeAttribute(FLASH_ERR);
        }
    }

    public static void forward(HttpServletRequest request, HttpServletResponse response, String viewPath)
            throws ServletException, IOException {
        ensureCsrf(request);
        consumeFlash(request);
        request.getRequestDispatcher(viewPath).forward(request, response);
    }

    public static Long parseLongOrNull(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static int parseIntOrDefault(String raw, int fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
