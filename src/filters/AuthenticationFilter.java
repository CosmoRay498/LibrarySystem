package filters;

import database.DatabaseHelper;
import models.User;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;

@WebFilter(urlPatterns = {"/web/admin/*", "/web/student/*"})
public class AuthenticationFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        Object value = session == null ? null : session.getAttribute("currentUser");

        if (!(value instanceof User)) {
            res.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        User sessionUser = (User) value;
        User currentUser = DatabaseHelper.findUserByID(sessionUser.getUserID());
        String requiredRole = req.getRequestURI().contains("/web/admin/") ? "Admin" : "Student";
        if (currentUser == null || !requiredRole.equals(currentUser.getRole())
                || !"Active".equals(currentUser.getAccountStatus())) {
            if (session != null) session.invalidate();
            res.sendRedirect(req.getContextPath() + "/web/login.html");
            return;
        }

        session.setAttribute("currentUser", currentUser);
        chain.doFilter(request, response);
    }
}
