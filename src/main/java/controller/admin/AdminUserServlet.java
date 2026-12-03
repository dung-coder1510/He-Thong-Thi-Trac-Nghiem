package controller.admin;

import java.io.IOException;
import java.sql.SQLException;

import controller.AuthSession;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BEAN.User;
import model.BO.UserBO;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("navSection", "users");
            Long editId = AuthSession.parseLongOrNull(request.getParameter("editId"));
            if (editId != null) {
                request.setAttribute("editUser", userBO.findById(editId));
            }
            request.setAttribute("userList", userBO.search(request.getParameter("q"), request.getParameter("vaiTro")));
            AuthSession.forward(request, response, "/WEB-INF/views/admin/Users.jsp");
        } catch (SQLException e) {
            throw new ServletException("Không thể tải danh sách tài khoản.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!AuthSession.validCsrf(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        User admin = AuthSession.getUser(request);
        String action = request.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "create" -> {
                    userBO.createUser(
                            request.getParameter("username"),
                            request.getParameter("password"),
                            request.getParameter("hoTen"),
                            request.getParameter("maSoSinhVien"),
                            request.getParameter("email"),
                            request.getParameter("vaiTro"),
                            admin.getId());
                    AuthSession.flashSuccess(request, "Đã tạo tài khoản mới.");
                }
                case "update" -> {
                    userBO.updateUser(
                            Long.parseLong(request.getParameter("id")),
                            request.getParameter("hoTen"),
                            request.getParameter("maSoSinhVien"),
                            request.getParameter("email"),
                            request.getParameter("vaiTro"),
                            request.getParameter("trangThai"),
                            request.getParameter("newPassword"));
                    AuthSession.flashSuccess(request, "Đã cập nhật tài khoản.");
                }
                case "toggle" -> {
                    userBO.toggleStatus(Long.parseLong(request.getParameter("id")), admin.getId());
                    AuthSession.flashSuccess(request, "Đã đổi trạng thái tài khoản.");
                }
                default -> throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
        } catch (IllegalArgumentException e) {
            AuthSession.flashError(request, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Lỗi thao tác tài khoản.", e);
        }
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }
}
