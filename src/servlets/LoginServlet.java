package servlets;

import com.google.gson.JsonObject;
import com.google.gson.Gson;
import auth.LoginService;
import models.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.IOException;

@WebServlet("/api/login")
public class LoginServlet extends BaseServlet {
    
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // If already logged in, redirect to dashboard
        HttpSession session = request.getSession(false);
        if (isLoggedIn(session)) {
            User user = (User) session.getAttribute("currentUser");
            if ("Admin".equals(user.getRole())) {
                response.sendRedirect(request.getContextPath() + "/web/admin/dashboard.html");
            } else {
                response.sendRedirect(request.getContextPath() + "/web/student/dashboard.html");
            }
            return;
        }
        request.sendRedirect(request.getContextPath() + "/web/login.html").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType(CONTENT_TYPE_JSON);
        JsonObject result = new JsonObject();

        try {
            if (request.getContentType() == null || !request.getContentType().split(";")[0].equalsIgnoreCase("application/json")) {
                sendErrorJson(response, 415, "JSON is required.");
                return;
            }
            // Read JSON body
            StringBuilder sb = new StringBuilder();
            String line;
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            JsonObject body = gson.fromJson(sb.toString(), JsonObject.class);
            
            String identifier = SignUpServlet.readText(body, "identifier").trim();
            String password = SignUpServlet.readText(body, "password");
            String role = SignUpServlet.readText(body, "role"); // Optional: can be null

            if (identifier.isBlank() || password.isBlank() || !("Student".equals(role) || "Admin".equals(role))) {
                result.addProperty("success", false);
                result.addProperty("message", "Select an account type and fill in all fields.");
                sendJsonResponse(response, 400, gson.toJson(result));
                return;
            }

            // Authenticate
            LoginService.LoginResult loginResult = LoginService.authenticate(identifier, password, role);
            
            if (loginResult.success) {
                HttpSession session = request.getSession(true);
                request.changeSessionId(); // Prevent session fixation
                session.setAttribute("currentUser", loginResult.user);
                session.setAttribute("userRole", loginResult.userRole);
                session.setMaxInactiveInterval(3600); // 1 hour
                
                result.addProperty("success", true);
                result.addProperty("message", loginResult.message);
                result.addProperty("role", loginResult.userRole);
                result.addProperty("redirectUrl", request.getContextPath() + loginResult.redirectUrl);
                
                sendJsonResponse(response, 200, gson.toJson(result));
            } else {
                result.addProperty("success", false);
                result.addProperty("message", loginResult.message);
                sendJsonResponse(response, 401, gson.toJson(result));
            }
            
        } catch (com.google.gson.JsonParseException e) {
            sendErrorJson(response, 400, gson.toJson(result));
        } catch (Exception e) {
            result.addProperty("success", false);
            result.addProperty("message", "Sign-in is unavailable. Please try again later.");
            sendJsonResponse(response, 500, gson.toJson(result));
        }
    }
}
