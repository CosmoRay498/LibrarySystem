package servlets.student;

import com.google.gson.Gson;
import dto.ReturnRequestResponse;
import models.Student;
import services.ReturnRequestService;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/student/return-request")
public class ReturnRequestServlet extends HttpServlet {
    private static final Gson gson = new Gson();

    private Student currentStudent(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Object value = session == null ? null : session.getAttribute("currentUser");
        return value instanceof Student ? (Student) value : null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Student student = currentStudent(req);
        if (student == null) {
            resp.setStatus(401);
            resp.getWriter().print(gson.toJson(Map.of("error", "Unauthorized")));
            return;
        }
        List<ReturnRequestResponse> requests = ReturnRequestService.getStudentRequests(student.getUserID());
        resp.getWriter().print(gson.toJson(requests));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Student student = currentStudent(req);
        if (student == null) {
            resp.setStatus(401);
            resp.getWriter().print(gson.toJson(Map.of("error", "Unauthorized")));
            return;
        }
        try (BufferedReader reader = req.getReader()) {
            Map<String, Object> body = gson.fromJson(reader, HashMap.class);
            String result = ReturnRequestService.submitRequest(
                    (String) body.get("rentalId"), student.getUserID(),
                    student.getFullName(), (String) body.get("itemTitle"),
                    (String) body.get("condition"));
            boolean success = result.startsWith("✅");
            if (!success) resp.setStatus(400);
            resp.getWriter().print(gson.toJson(Map.of("success", success, "message", result)));
        } catch (Exception e) {
            resp.setStatus(400);
            resp.getWriter().print(gson.toJson(Map.of("success", false, "message", "Invalid return request.")));
        }
    }
}
