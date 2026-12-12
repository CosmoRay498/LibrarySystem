package servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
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
        HttpSession session = request.getSession(false);
        if (isLoggedIn(session)) {
            User user = (User) session.getAttribute("currentUser");
            String target = "Admin".equals(user.getRole())
                    ? "/web/admin/dashboard.html" : "/web/student/dashboard.html";
            response.sendRedirect(request.getContextPath() + target);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/web/login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getContentType() == null
                || !request.getContentType().split(";", 2)[0].equalsIgnoreCase("application/json")) {
            sendErrorJson(response, 415, "JSON is required.");
            return;
        }

        try {
            StringBuilder bodyText = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) bodyText.append(line);
            }
            JsonObject body = gson.fromJson(bodyText.toString(), JsonObject.class);
            String identifier = SignUpServlet.readText(body, "identifier").trim();
            String password = SignUpServlet.readText(body, "password");
            String role = SignUpServlet.readText(body, "role");

            if (identifier.isEmpty() || password.isEmpty()
                    || !("Student".equals(role) || "Admin".equals(role))) {
                JsonObject error = new JsonObject();
                error.addProperty("success", false);
                error.addProperty("message", "Select an account type and fill in all fields.");
                sendJsonResponse(response, 400, gson.toJson(error));
                return;
            }

            LoginService.LoginResult login = LoginService.authenticate(identifier, password, role);
            JsonObject result = new JsonObject();
            result.addProperty("success", login.success);
            result.addProperty("message", login.message);

            if (!login.success) {
                sendJsonResponse(response, 401, gson.toJson(result));
                return;
            }

            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute("currentUser", login.user);
            session.setAttribute("userRole", login.userRole);
            session.setMaxInactiveInterval(3600);

            result.addProperty("role", login.userRole);
            result.addProperty("redirectUrl", request.getContextPath() + login.redirectUrl);
            sendJsonResponse(response, 200, gson.toJson(result));
        } catch (com.google.gson.JsonParseException e) {
            sendErrorJson(response, 400, "Invalid JSON request.");
        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("success", false);
            error.addProperty("message", "Sign-in is unavailable. Please try again later.");
            sendJsonResponse(response, 500, gson.toJson(error));
        }
    }
}
