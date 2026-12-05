package servlets;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import models.Rental;
import database.DatabaseHelper;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@WebServlet(urlPatterns = {"/admin/rental-records", "/api/rentals"})
public class RentalRecordsServlet extends BaseServlet {
    
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String path = request.getServletPath();
        
        if ("/api/rentals".equals(path)) {
            handleApiGet(request, response);
            return;
        }

        // Web page
        if (!isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        String statusFilter = getParam(request, "status", "All");
        String sortBy = getParam(request, "sort", "DUE_DATE_ASC");
        String search = getParam(request, "search", "");

        String finalStatus = statusFilter;
        String finalSearch = search;
        CompletableFuture<List<Rental>> future = CompletableFuture.supplyAsync(() -> {
            List<Rental> records = DatabaseHelper.getRentalsByStatus(finalStatus);
            
            if (!finalSearch.isBlank()) {
                String kw = finalSearch.toLowerCase();
                records = records.stream()
                    .filter(r -> r.getStudentName().toLowerCase().contains(kw) ||
                                r.getStudentId().contains(kw) ||
                                r.getItemTitle().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
            }
            
            applySorting(records, sortBy);
            return records;
        });

        try {
            List<Rental> records = future.get();
            request.setAttribute("records", records);
            request.setAttribute("statusFilter", statusFilter);
            request.setAttribute("searchKeyword", search);
            request.setAttribute("sortBy", sortBy);
            request.getRequestDispatcher("/admin/rental-records.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Error loading records: " + e.getMessage());
            request.getRequestDispatcher("/admin/rental-records.jsp").forward(request, response);
        }
    }

    private void handleApiGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        response.setContentType(CONTENT_TYPE_JSON);
        
        String statusFilter = getParam(request, "status", "All");
        String sortBy = getParam(request, "sort", "DUE_DATE_ASC");
        String search = getParam(request, "search", "");
        
        String finalStatus = statusFilter;
        String finalSearch = search;
        
        CompletableFuture<List<Rental>> future = CompletableFuture.supplyAsync(() -> {
            List<Rental> records = DatabaseHelper.getRentalsByStatus(finalStatus);
            if (!finalSearch.isBlank()) {
                String kw = finalSearch.toLowerCase();
                records = records.stream()
                    .filter(r -> r.getStudentName().toLowerCase().contains(kw) ||
                                r.getStudentId().contains(kw) ||
                                r.getItemTitle().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
            }
            applySorting(records, sortBy);
            return records;
        });

        try {
            List<Rental> records = future.get();
            JsonArray arr = new JsonArray();
            for (Rental r : records) {
                JsonObject o = new JsonObject();
                o.addProperty("rentalId", r.getRentalId());
                o.addProperty("studentName", r.getStudentName());
                o.addProperty("studentId", r.getStudentId());
                o.addProperty("itemTitle", r.getItemTitle());
                o.addProperty("borrowDate", r.getBorrowDateStr());
                o.addProperty("dueDate", r.getDueDateStr());
                o.addProperty("returnDate", r.getReturnDateStr());
                o.addProperty("status", r.getStatus());
                arr.add(o);
            }
            sendJsonResponse(response, 200, gson.toJson(arr));
        } catch (Exception e) {
            sendErrorJson(response, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        if (!isAdmin(request.getSession(false))) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        String contentType = request.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            handleApiPost(request, response);
            return;
        }

        String action = getParam(request, "action", "");
        String rentalId = getParam(request, "rentalId", "");

        if ("markReturned".equals(action) && !rentalId.isBlank()) {
            boolean success = DatabaseHelper.markRentalAsReturned(rentalId);
            if (success) {
                request.getSession().setAttribute("message", "✅ Item marked as returned.");
            } else {
                request.getSession().setAttribute("error", "❌ Failed to update record.");
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/rental-records");
    }

    private void handleApiPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        response.setContentType(CONTENT_TYPE_JSON);
        JsonObject result = new JsonObject();

        try {
            StringBuilder sb = new StringBuilder();
            String line;
            java.io.BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) sb.append(line);
            JsonObject body = gson.fromJson(sb.toString(), JsonObject.class);

            String action = body.has("action") ? body.get("action").getAsString() : "";
            String rentalId = body.has("rentalId") ? body.get("rentalId").getAsString() : "";

            if ("markReturned".equals(action) && !rentalId.isBlank()) {
                boolean success = DatabaseHelper.markRentalAsReturned(rentalId);
                result.addProperty("success", success);
                result.addProperty("message", success ? "Marked as returned." : "Update failed.");
                sendJsonResponse(response, success ? 200 : 400, gson.toJson(result));
            } else {
                result.addProperty("success", false);
                result.addProperty("message", "Missing parameters.");
                sendJsonResponse(response, 400, gson.toJson(result));
            }
        } catch (Exception e) {
            result.addProperty("success", false);
            result.addProperty("message", "Error: " + e.getMessage());
            sendJsonResponse(response, 500, gson.toJson(result));
        }
    }

    private void applySorting(List<Rental> records, String sortBy) {
        switch (sortBy) {
            case "DUE_DATE_ASC" -> records.sort((a, b) -> a.getDueDate().compareTo(b.getDueDate()));
            case "DUE_DATE_DESC" -> records.sort((a, b) -> b.getDueDate().compareTo(a.getDueDate()));
            case "STUDENT_NAME" -> records.sort((a, b) -> a.getStudentName().compareToIgnoreCase(b.getStudentName()));
            case "TITLE" -> records.sort((a, b) -> a.getItemTitle().compareToIgnoreCase(b.getItemTitle()));
        }
    }
}
