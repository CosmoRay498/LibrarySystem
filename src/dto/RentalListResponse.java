package dto;

import models.Rental;
import java.util.List;

public class RentalListResponse {
    private List<Rental> rentals;
    private int activeCount;
    private int overdueCount;
    private int returnedCount;
    private String message;
    private boolean success;

    // Getters & Setters
    public List<Rental> getRentals() { return rentals; }
    public void setRentals(List<Rental> rentals) { this.rentals = rentals; }
    public int getActiveCount() { return activeCount; }
    public void setActiveCount(int activeCount) { this.activeCount = activeCount; }
    public int getOverdueCount() { return overdueCount; }
    public void setOverdueCount(int overdueCount) { this.overdueCount = overdueCount; }
    public int getReturnedCount() { return returnedCount; }
    public void setReturnedCount(int returnedCount) { this.returnedCount = returnedCount; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}
