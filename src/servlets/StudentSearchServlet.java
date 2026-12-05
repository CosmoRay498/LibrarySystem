package servlets;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import models.Student;
import database.DatabaseHelper;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

@WebServlet(urlPatterns = {"/admin/search-student", "/api/students/search"})
public class StudentSearchServlet extends BaseServlet {
    
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String path = request.getServletPath();
        
        if ("/api/students/search".equals(path)) {
            handleApiGet(request, response);
            return;
        }

        if (!isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String keyword = getParam(request, "q", "");
        String finalKeyword = keyword;

        CompletableFuture<List<Student>> future = CompletableFuture.supplyAsync(() ->
            searchStudents(finalKeyword)
        );

        try {
            List<Student> results = future.get();
            request.setAttribute("students", results);
            request.setAttribute("keyword", keyword);
            request.getRequestDispatcher("/admin/student-search.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Search error: " + e.getMessage());
            request.getRequestDispatcher("/admin/student-search.jsp").forward(request, response);
        }
    }

    private void handleApiGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        if (!isAdmin(request.getSession(false))) {
            sendErrorJson(response, 403, "Unauthorized");
            return;
        }

        response.setContentType(CONTENT_TYPE_JSON);
        String keyword = getParam(request, "q", "");
        String finalKeyword = keyword;

        CompletableFuture<List<Student>> future = CompletableFuture.supplyAsync(() ->
            searchStudents(finalKeyword)
        );

        try {
            List<Student> results = future.get();
            JsonArray jsonArr = new JsonArray();
            for (Student s : results) {
                JsonObject obj = new JsonObject();
                String permId = s.getUserID().length() >= 5 ? s.getUserID().substring(0, 5) : s.getUserID();
                obj.addProperty("id", s.getUserID());
                obj.addProperty("permId", permId);
                obj.addProperty("name", s.getFullName());
                obj.addProperty("dept", s.getDepartment());
                obj.addProperty("year", s.getYearLevel());
                jsonArr.add(obj);
            }
            sendJsonResponse(response, 200, gson.toJson(jsonArr));
        } catch (Exception e) {
            sendErrorJson(response, 500, e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private List<Student> searchStudents(String keyword) {
        for (Method method : DatabaseHelper.class.getMethods()) {
            String name = method.getName().toLowerCase();
            if (Modifier.isStatic(method.getModifiers())
                    && List.class.isAssignableFrom(method.getReturnType())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class
                    && name.contains("student")
                    && (name.contains("search") || name.contains("find"))) {
                try {
                    return (List<Student>) method.invoke(null, keyword);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Unable to search students", e);
                }
            }
        }
        throw new IllegalStateException("DatabaseHelper does not provide a student search method");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        if (!isAdmin(request.getSession(false))) {
            sendErrorJson(response, 403, "Unauthorized");
            return;
        }

        response.setContentType(CONTENT_TYPE_JSON);
        String studentId = getParam(request, "studentId", "");

        if (studentId.isBlank()) {
            sendErrorJson(response, 400, "Missing student ID");
            return;
        }

        try {
            Map<String, Object> stats = DatabaseHelper.getStudentStats(studentId);
            JsonObject json = new JsonObject();
            json.addProperty("total", ((Long) stats.get("totalRentals")).intValue());
            json.addProperty("active", ((Long) stats.get("activeRentals")).intValue());
            json.addProperty("overdue", ((Long) stats.get("overdueCount")).intValue());
            json.addProperty("returned", ((Long) stats.get("returnedCount")).intValue());
            sendJsonResponse(response, 200, gson.toJson(json));
        } catch (Exception e) {
            sendErrorJson(response, 500, e.getMessage());
        }
    }
    
}
