package servlets.student;

import auth.Session;
import com.google.gson.Gson;
import dto.ReturnRequestResponse;
import models.Student;
import services.ReturnRequestService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/student/return-request")
public class ReturnRequestServlet extends HttpServlet {
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        Session session = Session.getSession(req);
        if (!Session.isStudent()) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(gson.toJson(Map.of("error", "Unauthorized")));
            return;
        }

        Student student = (Student) session.getUser();
        List<ReturnRequestResponse> requests = ReturnRequestService.getStudentRequests(student.getUserID());
        out.print(gson.toJson(requests));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        Session session = Session.getSession(req);
        if (!Session.isStudent()) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(gson.toJson(Map.of("error", "Unauthorized")));
            return;
        }

        StringBuilder sb = new StringBuilder();
        String line;
        BufferedReader reader = req.getReader();
        while ((line = reader.readLine()) != null) sb.append(line);
        Map<String, Object> body = gson.fromJson(sb.toString(), HashMap.class);

        Student student = (Student) session.getUser();
        String rentalId = (String) body.get("rentalId");
        String itemTitle = (String) body.get("itemTitle");
        String condition = (String) body.get("condition");

        String result = ReturnRequestService.submitRequest(
                rentalId,
                student.getUserID(),
                student.getFullName(),
                itemTitle,
                condition
        );

        if (result.startsWith("✅")) {
            out.print(gson.toJson(Map.of("success", true, "message", result)));
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(Map.of("success", false, "message", result)));
        }
    }
}
