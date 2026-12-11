package filters;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter({"/admin/*", "/web/admin/dashboard.html"})
public class AdminAuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        HttpSession session = request.getSession(false);

        // Check if user is logged in AND is an Admin
        if (session == null || session.getAttribute("userRole") == null ||
            !"Admin".equals(session.getAttribute("userRole"))) {
            
            response.setContentType("text/html;charset=UTF-8");
            try (var out = response.getWriter()) {
                out.println("<h2>❌ Access Denied</h2>");
                out.println("<p>Administrator privileges required.</p>");
                out.println("<a href='" + request.getContextPath() + "/web/login.html'>← Sign In</a>");
            }
            return; // Stop request chain
        }

        chain.doFilter(req, resp); // Admin authenticated — proceed
    }
}