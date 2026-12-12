package servlets.student;

import com.google.gson.Gson;
import dto.BorrowRequestResponse;
import models.Student;
import models.User;
import services.BorrowRequestService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/student/borrow-request")
public class BorrowRequestServlet extends HttpServlet {
    private static final Gson gson = new Gson();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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
        List<BorrowRequestResponse> requests = BorrowRequestService.getStudentRequests(student.getUserID());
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
            String itemId = (String) body.get("itemId");
            String itemTitle = (String) body.get("itemTitle");
            LocalDate pickupDate = LocalDate.parse((String) body.get("pickupDate"), DATE_FMT);
            int durationDays = ((Number) body.get("durationDays")).intValue();
            String result = BorrowRequestService.submitRequest(student.getUserID(),
                    student.getFullName(), itemId, itemTitle, pickupDate, durationDays);
            boolean success = result.startsWith("✅");
            if (!success) resp.setStatus(400);
            resp.getWriter().print(gson.toJson(Map.of("success", success, "message", result)));
        } catch (Exception e) {
            resp.setStatus(400);
            resp.getWriter().print(gson.toJson(Map.of("success", false, "message", "Invalid borrow request.")));
        }
    }
}
