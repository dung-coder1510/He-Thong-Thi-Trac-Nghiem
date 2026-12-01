package controller.admin;

import java.util.LinkedHashMap;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

final class BankFeedback {
    private static final String SESSION_KEY = BankFeedback.class.getName();
    private static final int MAX_PENDING = 12;

    private BankFeedback() {}

    private static final class Pending extends LinkedHashMap<String, String> {
        private static final long serialVersionUID = 1L;
    }

    static void save(HttpServletRequest request, String destination, String message) {
        HttpSession session = request.getSession();
        synchronized (session) {
            Pending pending = session.getAttribute(SESSION_KEY) instanceof Pending stored ? stored : new Pending();
            pending.put(destination, message);
            if (pending.size() > MAX_PENDING) pending.pollFirstEntry();
            session.setAttribute(SESSION_KEY, pending);
        }
    }

    static void show(HttpServletRequest request) {
        if (!"GET".equals(request.getMethod())) return;
        HttpSession session = request.getSession(false);
        if (session == null) return;
        String target = request.getServletPath();
        String query = request.getQueryString();
        if (query != null) target += "?" + query;
        synchronized (session) {
            if (session.getAttribute(SESSION_KEY) instanceof Pending pending) {
                request.setAttribute("success", pending.remove(target));
                if (pending.isEmpty()) session.removeAttribute(SESSION_KEY);
            }
        }
    }
}
