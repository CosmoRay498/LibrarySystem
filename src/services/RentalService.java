package services;

import auth.Session;
import database.DatabaseHelper;
import models.Rental;
import models.Student;
import dto.RentalListResponse;
import java.util.List;

public class RentalService {

    public static RentalListResponse getStudentRentals() {
        RentalListResponse response = new RentalListResponse();
        
        try {
            if (!(Session.getInstance().getCurrentUser() instanceof Student)) {
                response.setSuccess(false);
                response.setMessage("Access denied — student only");
                return response;
            }
            
            Student student = (Student) Session.getInstance().getCurrentUser();
            List<Rental> allRentals = DatabaseHelper.getRentalsByStudentId(student.getUserID());
            
            // Auto-refresh overdue status
            for (Rental r : allRentals) {
                r.refreshStatus();
            }
            
            response.setRentals(allRentals);
            response.setActiveCount((int) allRentals.stream()
                .filter(r -> "Active".equals(r.getStatus())).count());
            response.setOverdueCount((int) allRentals.stream()
                .filter(r -> "Overdue".equals(r.getStatus())).count());
            response.setReturnedCount((int) allRentals.stream()
                .filter(r -> "Returned".equals(r.getStatus())).count());
            response.setSuccess(true);
            response.setMessage("Loaded " + allRentals.size() + " record(s)");
            
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error: " + e.getMessage());
        }
        return response;
    }
}
