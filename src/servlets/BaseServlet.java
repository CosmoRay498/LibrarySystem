package servlets;

import models.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

public abstract class BaseServlet extends HttpServlet {
    
    protected static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";
    
    protected boolean isLoggedIn(HttpSession session) {
        return session != null && session.getAttribute("currentUser") instanceof User;
    }
    
    protected boolean isAdmin(HttpSession session) {
        if (!isLoggedIn(session)) return false;
        User user = (User) session.getAttribute("currentUser");
        return "Admin".equals(user.getRole());
    }
    
    protected boolean isStudent(HttpSession session) {
        if (!isLoggedIn(session)) return false;
        User user = (User) session.getAttribute("currentUser");
        return "Student".equals(user.getRole());
    }
    
    protected void sendJsonResponse(HttpServletResponse response, int status, String json) 
            throws IOException {
        response.setStatus(status);
        response.setContentType(CONTENT_TYPE_JSON);
        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
    }
    
    protected void sendErrorJson(HttpServletResponse response, int status, String message) 
            throws IOException {
        sendJsonResponse(response, status, 
            String.format("{\"error\": true, \"message\": \"%s\"}", 
                escapeJson(message)));
    }
    
    private String escapeJson(String s) {
        return s.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
    
    protected String getParam(HttpServletRequest req, String name, String defaultValue) {
        String value = req.getParameter(name);
        return value == null ? defaultValue : value.trim();
    }
}
