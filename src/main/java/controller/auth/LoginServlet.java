package controller.auth;

import java.io.IOException;
import java.sql.SQLException;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.User;
import model.BO.AuthBO;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/Login.jsp";
    private final AuthBO authBO = new AuthBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AuthSession.noStore(response);
        User current = AuthSession.getUser(request);
        if (current != null) {
            response.sendRedirect(request.getContextPath() + AuthSession.homePath(current));
            return;
        }
        request.setAttribute("registered", "1".equals(request.getParameter("registered")));
        AuthSession.forward(request, response, VIEW);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AuthSession.noStore(response);
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        try {
            User user = authBO.login(username, password);
            if (user != null) {
                AuthSession.signIn(request, user);
                response.sendRedirect(request.getContextPath() + AuthSession.homePath(user));
                return;
            }
            request.setAttribute("username", username);
            request.setAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.");
            AuthSession.forward(request, response, VIEW);
        } catch (SQLException e) {
            throw new ServletException("Lỗi xác thực tài khoản.", e);
        }
    }
}
