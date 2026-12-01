package controller.auth;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.bean.AuthenticatedUser;
import model.bo.AuthBO;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/login.jsp";
    private static final int TOO_MANY_REQUESTS = 429;
    private final AuthBO auth = new AuthBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AuthSession.noStore(response);
        AuthenticatedUser user = AuthSession.getUser(request);
        if (user != null) {
            response.sendRedirect(request.getContextPath() + AuthSession.homePath(user));
            return;
        }

        request.setAttribute("registered", "1".equals(request.getParameter("registered")));
        AuthSession.show(request, response, VIEW);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AuthSession.noStore(response);
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        AuthenticatedUser existing = AuthSession.getUser(request);
        if (existing != null) {
            response.sendRedirect(request.getContextPath() + AuthSession.homePath(existing));
            return;
        }

        String username = request.getParameter("username");
        try {
            AuthBO.LoginResult result = auth.login(username, request.getParameter("password"),
                    request.getRemoteAddr());
            switch (result.getStatus()) {
                case SUCCESS:
                    AuthSession.signIn(request, result.getUser());
                    response.sendRedirect(request.getContextPath() + AuthSession.homePath(result.getUser()));
                    return;
                case TOO_MANY_ATTEMPTS:
                    response.setStatus(TOO_MANY_REQUESTS);
                    response.setHeader("Retry-After", "600");
                    request.setAttribute("error", "Bạn đã thử quá nhiều lần. Hãy thử lại sau vài phút.");
                    break;
                default:
                    request.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
            }

            request.setAttribute("username", username);
            AuthSession.show(request, response, VIEW);
        } catch (SQLException e) {
            getServletContext().log("Could not authenticate the account.", e);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }
}
