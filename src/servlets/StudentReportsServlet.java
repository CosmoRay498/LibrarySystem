package servlets;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import models.Student;
import models.Rental;
import database.DatabaseHelper;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/admin/student-reports", "/api/students/reports"})
public class StudentReportsServlet extends BaseServlet {
    
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String path = request.getServletPath();
        
        if ("/api/students/reports".equals(path)) {
            handleApiGet(request, response);
            return;
        }

        if (!isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String deptFilter = getParam(request, "dept", "All");
        String studentId = getParam(request, "studentId", "");

        if (!studentId.isBlank()) {
            getStudentDetail(request, response, studentId);
            return;
        }

        String finalDept = deptFilter;
        CompletableFuture<List<StudentReportRow>> future = CompletableFuture.supplyAsync(() -> {
            List<Student> students = DatabaseHelper.getAllStudents();
            
            if (!"All".equals(finalDept)) {
                students = students.stream()
                    .filter(s -> finalDept.equals(s.getDepartment()))
                    .collect(Collectors.toList());
            }

            List<StudentReportRow> rows = new ArrayList<>();
            for (Student s : students) {
                Map<String, Object> stats = DatabaseHelper.getStudentStats(s.getUserID());
                String permId = DatabaseHelper.getStudentIdPrefix(s.getUserID());
                rows.add(new StudentReportRow(
                    permId,
                    s.getUserID(),
                    s.getFullName(),
                    s.getDepartment(),
                    s.getYearLevel(),
                    (Long) stats.get("totalRentals"),
                    (Long) stats.get("activeRentals"),
                    (Long) stats.get("overdueCount"),
                    (Long) stats.get("returnedCount")
                ));
            }
            return rows;
        });

        try {
            List<StudentReportRow> report = future.get();
            request.setAttribute("report", report);
            request.setAttribute("deptFilter", deptFilter);
            request.getRequestDispatcher("/admin/student-reports.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Error generating report: " + e.getMessage());
            request.getRequestDispatcher("/admin/student-reports.jsp").forward(request, response);
        }
    }

    private void handleApiGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        if (!isAdmin(request.getSession(false))) {
            sendErrorJson(response, 403, "Unauthorized");
            return;
        }

        response.setContentType(CONTENT_TYPE_JSON);
        String deptFilter = getParam(request, "dept", "All");
        String studentId = getParam(request, "studentId", "");

        if (!studentId.isBlank()) {
            getStudentDetailJson(response, studentId);
            return;
        }

        String finalDept = deptFilter;
        CompletableFuture<List<StudentReportRow>> future = CompletableFuture.supplyAsync(() -> {
            List<Student> students = DatabaseHelper.getAllStudents();
            if (!"All".equals(finalDept)) {
                students = students.stream()
                    .filter(s -> finalDept.equals(s.getDepartment()))
                    .collect(Collectors.toList());
            }
            List<StudentReportRow> rows = new ArrayList<>();
            for (Student s : students) {
                Map<String, Object> stats = DatabaseHelper.getStudentStats(s.getUserID());
                String permId = DatabaseHelper.getStudentIdPrefix(s.getUserID());
                rows.add(new StudentReportRow(
                    permId, s.getUserID(), s.getFullName(), s.getDepartment(), s.getYearLevel(),
                    (Long) stats.get("totalRentals"), (Long) stats.get("activeRentals"),
                    (Long) stats.get("overdueCount"), (Long) stats.get("returnedCount")
                ));
            }
            return rows;
        });

        try {
            List<StudentReportRow> report = future.get();
            JsonArray arr = new JsonArray();
            for (StudentReportRow row : report) {
                JsonObject o = new JsonObject();
                o.addProperty("permId", row.permId);
                o.addProperty("fullId", row.fullId);
                o.addProperty("name", row.name);
                o.addProperty("dept", row.dept);
                o.addProperty("year", row.year);
                o.addProperty("total", row.total);
                o.addProperty("active", row.active);
                o.addProperty("overdue", row.overdue);
                o.addProperty("returned", row.returned);
                arr.add(o);
            }
            sendJsonResponse(response, 200, gson.toJson(arr));
        } catch (Exception e) {
            sendErrorJson(response, 500, e.getMessage());
        }
    }

    private void getStudentDetail(HttpServletRequest request, HttpServletResponse response, String studentId)
            throws ServletException, IOException {
        
        CompletableFuture<Student> studentFuture = CompletableFuture.supplyAsync(() ->
            DatabaseHelper.getAllStudents().stream()
                .filter(s -> s.getUserID().equals(studentId))
                .findFirst().orElse(null)
        );
        CompletableFuture<List<Rental>> rentalsFuture = CompletableFuture.supplyAsync(() ->
            DatabaseHelper.getRentalsByStudentId(studentId)
        );
        CompletableFuture<Map<String, Object>> statsFuture = CompletableFuture.supplyAsync(() ->
            DatabaseHelper.getStudentStats(studentId)
        );

        try {
            Student student = studentFuture.get();
            List<Rental> rentals = rentalsFuture.get();
            Map<String, Object> stats = statsFuture.get();

            if (student == null) {
                request.setAttribute("error", "Student not found");
                request.getRequestDispatcher("/admin/student-reports.jsp").forward(request, response);
                return;
            }

            request.setAttribute("selectedStudent", student);
            request.setAttribute("permId", DatabaseHelper.getStudentIdPrefix(student.getUserID()));
            request.setAttribute("rentalHistory", rentals);
            request.setAttribute("stats", stats);
            request.getRequestDispatcher("/admin/student-detail.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Error loading student details: " + e.getMessage());
            request.getRequestDispatcher("/admin/student-reports.jsp").forward(request, response);
        }
    }

    private void getStudentDetailJson(HttpServletResponse response, String studentId)
            throws IOException {
        
        CompletableFuture<Student> studentFuture = CompletableFuture.supplyAsync(() ->
            DatabaseHelper.getAllStudents().stream()
                .filter(s -> s.getUserID().equals(studentId))
                .findFirst().orElse(null)
        );
        CompletableFuture<List<Rental>> rentalsFuture = CompletableFuture.supplyAsync(() ->
            DatabaseHelper.getRentalsByStudentId(studentId)
        );
        CompletableFuture<Map<String, Object>> statsFuture = CompletableFuture.supplyAsync(() ->
            DatabaseHelper.getStudentStats(studentId)
        );

        try {
            Student student = studentFuture.get();
            List<Rental> rentals = rentalsFuture.get();
            Map<String, Object> stats = statsFuture.get();

            if (student == null) {
                sendErrorJson(response, 404, "Student not found");
                return;
            }

            JsonObject result = new JsonObject();
            JsonObject studentObj = new JsonObject();
            studentObj.addProperty("id", student.getUserID());
            studentObj.addProperty("permId", DatabaseHelper.getStudentIdPrefix(student.getUserID()));
            studentObj.addProperty("name", student.getFullName());
            studentObj.addProperty("dept", student.getDepartment());
            studentObj.addProperty("year", student.getYearLevel());
            result.add("student", studentObj);

            JsonObject statsObj = new JsonObject();
            statsObj.addProperty("total", ((Long) stats.get("totalRentals")).intValue());
            statsObj.addProperty("active", ((Long) stats.get("activeRentals")).intValue());
            statsObj.addProperty("overdue", ((Long) stats.get("overdueCount")).intValue());
            statsObj.addProperty("returned", ((Long) stats.get("returnedCount")).intValue());
            result.add("stats", statsObj);

            JsonArray rentalArr = new JsonArray();
            for (Rental r : rentals) {
                JsonObject ro = new JsonObject();
                ro.addProperty("rentalId", r.getRentalId());
                ro.addProperty("itemTitle", r.getItemTitle());
                ro.addProperty("borrowDate", r.getBorrowDateStr());
                ro.addProperty("dueDate", r.getDueDateStr());
                ro.addProperty("returnDate", r.getReturnDateStr());
                ro.addProperty("status", r.getStatus());
                rentalArr.add(ro);
            }
            result.add("rentalHistory", rentalArr);

            sendJsonResponse(response, 200, gson.toJson(result));
        } catch (Exception e) {
            sendErrorJson(response, 500, e.getMessage());
        }
    }

    public static class StudentReportRow {
        public String permId, fullId, name, dept;
        public int year;
        public long total, active, overdue, returned;

        public StudentReportRow(String permId, String fullId, String name, String dept, int year,
                                 long total, long active, long overdue, long returned) {
            this.permId = permId;
            this.fullId = fullId;
            this.name = name;
            this.dept = dept;
            this.year = year;
            this.total = total;
            this.active = active;
            this.overdue = overdue;
            this.returned = returned;
        }
    }
}

