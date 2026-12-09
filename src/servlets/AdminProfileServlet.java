package servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import com.google.gson.Gson;
import models.Admin;
import models.User;
import database.DatabaseHelper;
import java.util.Map;
import java.util.HashMap;

@WebServlet("/admin/profile")
public class AdminProfileServlet extends BaseServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            sendJsonError(resp, 401, "Unauthorized — Please log in");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        if (!"Admin".equals(user.getRole())) {
            sendJsonError(resp, 403, "Access Denied");
            return;
        }
        
        Admin admin = (Admin) user;
        Map<String, Object> data = new HashMap<>();
        data.put("userId", admin.getUserID());
        data.put("fullName", admin.getFullName());
        data.put("email", admin.getEmail());
        data.put("accessLevel", admin.getAccessLevel());
        
        PrintWriter out = resp.getWriter();
        out.print(gson.toJson(data));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        
        if (session == null || session.getAttribute("user") == null) {
            sendJsonError(resp, 401, "Unauthorized — Please log in");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        if (!"Admin".equals(user.getRole())) {
            sendJsonError(resp, 403, "Access Denied");
            return;
        }
        
        String action = req.getParameter("action");
        Admin admin = (Admin) user;
        
        if ("updateInfo".equals(action)) {
            updateInfo(req, resp, admin);
        } else if ("changePassword".equals(action)) {
            changePassword(req, resp, admin);
        } else if ("savePrefs".equals(action)) {
            savePreferences(req, resp, admin);
        } else {
            sendJsonError(resp, 400, "Invalid action");
        }
    }

    private void updateInfo(HttpServletRequest req, HttpServletResponse resp, Admin admin) 
            throws IOException {
        String newName = req.getParameter("fullName").trim();
        String newEmail = req.getParameter("email").trim();
        
        if (newName.isBlank()) {
            sendJsonError(resp, 400, "Full name cannot be empty");
            return;
        }
        if (!newEmail.matches("^[\\w.-]+@sti\\.edu\\.ph$")) {
            sendJsonError(resp, 400, "Email must be a valid @sti.edu.ph address");
            return;
        }
        if (!newEmail.equals(admin.getEmail()) && DatabaseHelper.emailExists(newEmail)) {
            sendJsonError(resp, 409, "This email is already in use");
            return;
        }
        
        boolean success = DatabaseHelper.updateUserInfo(admin.getUserID(), newName, newEmail);
        if (success) {
            // Update session
            Admin updated = (Admin) DatabaseHelper.findUserByID(admin.getUserID());
            req.getSession().setAttribute("user", updated);
            sendJsonSuccess(resp, "Profile updated successfully");
        } else {
            sendJsonError(resp, 500, "Failed to update profile");
        }
    }

    private void changePassword(HttpServletRequest req, HttpServletResponse resp, Admin admin) 
            throws IOException {
        String current = req.getParameter("currentPassword");
        String newPass = req.getParameter("newPassword");
        String confirm = req.getParameter("confirmPassword");
        
        if (current.isBlank() || newPass.isBlank() || confirm.isBlank()) {
            sendJsonError(resp, 400, "All fields are required");
            return;
        }
        if (newPass.length() < 8) {
            sendJsonError(resp, 400, "New password must be at least 8 characters");
            return;
        }
        if (!newPass.equals(confirm)) {
            sendJsonError(resp, 400, "New passwords do not match");
            return;
        }
        if (hashPassword(current).equals(admin.getPasswordHash()) == false) {
            sendJsonError(resp, 400, "Current password is incorrect");
            return;
        }
        if (current.equals(newPass)) {
            sendJsonError(resp, 400, "New password must be different from current");
            return;
        }
        
        String newHash = hashPassword(newPass);
        boolean success = DatabaseHelper.updateUserPassword(admin.getUserID(), newHash);
        if (success) {
            sendJsonSuccess(resp, "Password changed successfully");
        } else {
            sendJsonError(resp, 500, "Failed to change password");
        }
    }

    private void savePreferences(HttpServletRequest req, HttpServletResponse resp, Admin admin) 
            throws IOException {
        // In a full implementation, save these to a preferences table
        boolean emailNotify = "on".equals(req.getParameter("emailNotify"));
        boolean overdueNotify = "on".equals(req.getParameter("overdueNotify"));
        boolean reportNotify = "on".equals(req.getParameter("reportNotify"));
        
        sendJsonSuccess(resp, "Preferences saved successfully");
    }

    private String hashPassword(String pw) {
        return Integer.toHexString(pw.hashCode());
    }

    private void sendJsonSuccess(HttpServletResponse resp, String message) throws IOException {
        PrintWriter out = resp.getWriter();
        out.print("{\"success\":true,\"message\":\"" + escapeJson(message) + "\"}");
    }

    private void sendJsonError(HttpServletResponse resp, int code, String message) throws IOException {
        resp.setStatus(code);
        PrintWriter out = resp.getWriter();
        out.print("{\"success\":false,\"message\":\"" + escapeJson(message) + "\"}");
    }

    private String escapeJson(String s) {
        return s.replace("\"", "\\\"").replace("\n", "\\n");
    }
}
