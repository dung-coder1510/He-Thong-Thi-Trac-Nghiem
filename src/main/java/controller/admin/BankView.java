package controller.admin;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import controller.auth.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

final class BankView {
    private static final Map<String, String> DIFFICULTY_LABELS;

    static {
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put("EASY", "Dễ");
        labels.put("MEDIUM", "Trung bình");
        labels.put("HARD", "Khó");
        DIFFICULTY_LABELS = Collections.unmodifiableMap(labels);
    }

    private BankView() {}

    static void show(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.setAttribute("difficultyLabels", DIFFICULTY_LABELS);
        BankFeedback.show(request);
        AuthSession.show(request, response, view);
    }
}
