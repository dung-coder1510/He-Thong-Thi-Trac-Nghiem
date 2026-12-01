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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/register.jsp";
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

        AuthenticatedUser user = AuthSession.getUser(request);
        if (user != null) {
            response.sendRedirect(request.getContextPath() + AuthSession.homePath(user));
            return;
        }

        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        try {
            AuthBO.RegistrationResult result = auth.register(fullName, username,
                    request.getParameter("password"), request.getParameter("confirmPassword"));
            if (result == AuthBO.RegistrationResult.CREATED) {
                response.sendRedirect(request.getContextPath() + "/login?registered=1");
                return;
            }

            request.setAttribute("fullName", fullName);
            request.setAttribute("username", username);
            request.setAttribute("error", messageFor(result));
            AuthSession.show(request, response, VIEW);
        } catch (SQLException e) {
            getServletContext().log("Could not register the account.", e);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }

    private static String messageFor(AuthBO.RegistrationResult result) {
        switch (result) {
            case INVALID_NAME:
                return "Nhập họ tên hợp lệ, tối đa 150 ký tự.";
            case INVALID_USERNAME:
                return "Tên đăng nhập cần 3–50 ký tự, chỉ gồm chữ cái, số, dấu chấm, gạch dưới hoặc gạch ngang.";
            case INVALID_PASSWORD:
                return "Nhập mật khẩu có ít nhất một ký tự ngoài khoảng trắng, tối đa 128 ký tự.";
            case PASSWORD_MISMATCH:
                return "Mật khẩu xác nhận chưa khớp.";
            case USERNAME_TAKEN:
                return "Tên đăng nhập đã được sử dụng.";
            default:
                throw new IllegalArgumentException("Unexpected registration status: " + result);
        }
    }
}
