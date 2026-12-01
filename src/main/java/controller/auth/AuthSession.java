package controller.auth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bean.AuthenticatedUser;

public final class AuthSession {

    public static final String USER = "authUser";
    private static final String CSRF_TOKEN = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private AuthSession() {
    }

    public static AuthenticatedUser getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        try {
            Object user = session.getAttribute(USER);
            return user instanceof AuthenticatedUser ? (AuthenticatedUser) user : null;
        } catch (IllegalStateException e) {
            return null;
        }
    }

    public static String homePath(AuthenticatedUser user) {
        return "ADMIN".equals(user.getRole()) ? "/admin/home" : "/student/home";
    }

    public static void noStore(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }

    public static void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        noStore(response);
        HttpSession session = request.getSession();
        synchronized (session) {
            if (session.getAttribute(CSRF_TOKEN) == null) {
                session.setAttribute(CSRF_TOKEN, newToken());
            }
        }
        request.getRequestDispatcher(view).forward(request, response);
    }

    public static boolean validCsrf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String submitted = request.getParameter("_csrf");
        if (session == null || submitted == null || submitted.length() != 43) {
            return false;
        }
        try {
            String expected = (String) session.getAttribute(CSRF_TOKEN);
            return expected != null && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    submitted.getBytes(StandardCharsets.UTF_8));
        } catch (IllegalStateException e) {
            return false;
        }
    }

    static void signIn(HttpServletRequest request, AuthenticatedUser user) {
        HttpSession session = request.getSession();
        synchronized (session) {
            request.changeSessionId();
            session.setAttribute(CSRF_TOKEN, newToken());
            session.setAttribute(USER, user);
        }
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
