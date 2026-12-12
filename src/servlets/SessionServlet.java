package servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import models.User;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/session")
public class SessionServlet extends BaseServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (!isLoggedIn(session)) {
            sendErrorJson(response, 401, "You are not signed in.");
            return;
        }

        User user = (User) session.getAttribute("currentUser");
        JsonObject result = new JsonObject();
        result.addProperty("success", true);
        result.addProperty("id", user.getUserID());
        result.addProperty("fullName", user.getFullName());
        result.addProperty("email", user.getEmail());
        result.addProperty("role", user.getRole());
        result.addProperty("accountStatus", user.getAccountStatus());
        sendJsonResponse(response, 200, gson.toJson(result));
    }
}
