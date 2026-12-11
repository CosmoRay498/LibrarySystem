package servlets;

import auth.SignUpService;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/api/signup")
public class SignUpServlet extends BaseServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (request.getContentType() == null || !request.getContentType().split(";", 2)[0].equalsIgnoreCase("application/json")) {
            sendErrorJson(response, 415, "JSON is required.");
            return;
        }

        try {
            JsonObject body = gson.fromJson(request.getReader(), JsonObject.class);
            String role = readText(body, "role");
            String id = readText(body, "accountId").trim();
            String name = readText(body, "fullName").trim();
            String email = readText(body, "email").trim();
            String password = readText(body, "password");
            String confirmation = readText(body, "confirmPassword");

            SignUpService.SignUpResult registration;
            if ("Student".equals(role)) {
                String year = readText(body, "yearLevel");
                if (!year.matches("[1-4]")) {
                    sendErrorJson(response, 400, "Year level must be between 1 and 4.");
                    return;
                }
                registration = SignUpService.registerStudent(id, name, email, password,
                    confirmation, readText(body, "department").trim(), Integer.parseInt(year));
            } else if ("Admin".equals(role)) {
                registration = SignUpService.requestLibrarianAccount(id, name, email, password, confirmation);
            } else {
                sendErrorJson(response, 400, "Select a valid account type.");
                return;
            }

            JsonObject result = new JsonObject();
            result.addProperty("success", registration.success);
            result.addProperty("message", registration.message);
            sendJsonResponse(response, registration.success ? 201 : 400, gson.toJson(result));
        } catch (JsonParseException e) {
            sendErrorJson(response, 400, "Invalid request.");
        }
    }

    static String readText(JsonObject body, String key) {
        JsonElement value = body == null ? null : body.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
            ? value.getAsString() : "";
    }
}
