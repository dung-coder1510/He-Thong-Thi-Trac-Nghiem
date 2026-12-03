package filter;

import java.io.IOException;
import java.sql.SQLException;

import controller.AuthSession;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.BEAN.User;
import model.BO.AuthBO;

/**
 * Kiểm tra đăng nhập, trạng thái ACTIVE và vai trò cho các đường dẫn /admin/*, /teacher/*, /student/*.
 * Guest chỉ được truy cập vùng công khai bên ngoài (/lop-hoc-phan).
 */
@WebFilter({"/admin/*", "/teacher/*", "/student/*"})
public final class RoleFilter implements Filter {

    private final AuthBO authBO = new AuthBO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        AuthSession.noStore(resp);

        User sessionUser = AuthSession.getUser(req);
        if (sessionUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        User currentUser;
        try {
            currentUser = authBO.findActiveById(sessionUser.getId());
        } catch (SQLException e) {
            req.getServletContext().log("Không thể kiểm tra trạng thái tài khoản.", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        HttpSession session = req.getSession(false);
        if (currentUser == null) {
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (session != null) {
            session.setAttribute(AuthSession.USER, currentUser);
        }

        String path = req.getServletPath();
        String requiredRole;
        if (path.startsWith("/admin")) {
            requiredRole = "ADMIN";
        } else if (path.startsWith("/teacher")) {
            requiredRole = "TEACHER";
        } else {
            requiredRole = "STUDENT";
        }

        if (!requiredRole.equalsIgnoreCase(currentUser.getVaiTro())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }
}
