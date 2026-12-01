package filter;

import java.io.IOException;
import java.sql.SQLException;

import controller.auth.AuthSession;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.bean.AuthenticatedUser;
import model.bo.AuthBO;

@WebFilter({"/admin/*", "/student/*"})
public class RoleFilter implements Filter {

    private final AuthBO auth = new AuthBO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        AuthSession.noStore(httpResponse);

        AuthenticatedUser sessionUser = AuthSession.getUser(httpRequest);
        if (sessionUser == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        AuthenticatedUser currentUser;
        try {
            currentUser = auth.findActiveAccount(sessionUser.getId());
        } catch (SQLException e) {
            httpRequest.getServletContext().log("Could not check the account status.", e);
            httpResponse.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        if (session == null) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        try {
            if (currentUser == null) {
                session.invalidate();
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
                return;
            }
            session.setAttribute(AuthSession.USER, currentUser);
        } catch (IllegalStateException e) {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        String path = httpRequest.getServletPath();
        String requiredRole = path.equals("/admin") || path.startsWith("/admin/") ? "ADMIN" : "STUDENT";
        if (!requiredRole.equals(currentUser.getRole())) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }
}
