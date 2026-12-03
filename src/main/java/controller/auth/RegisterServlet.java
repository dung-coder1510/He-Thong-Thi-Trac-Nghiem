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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/Register.jsp";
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
        String hoTen = request.getParameter("hoTen");
        String maSoSinhVien = request.getParameter("maSoSinhVien");
        String email = request.getParameter("email");
        String username = request.getParameter("username");
        try {
            authBO.registerStudent(hoTen, maSoSinhVien, email, username,
                    request.getParameter("password"), request.getParameter("confirmPassword"));
            response.sendRedirect(request.getContextPath() + "/login?registered=1");
        } catch (IllegalArgumentException e) {
            request.setAttribute("hoTen", hoTen);
            request.setAttribute("maSoSinhVien", maSoSinhVien);
            request.setAttribute("email", email);
            request.setAttribute("username", username);
            request.setAttribute("errorMessage", e.getMessage());
            AuthSession.forward(request, response, VIEW);
        } catch (SQLException e) {
            throw new ServletException("Không thể đăng ký tài khoản sinh viên.", e);
        }
    }
}
