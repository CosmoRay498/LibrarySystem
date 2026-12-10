package dto;

import models.BorrowRequest;
import java.time.format.DateTimeFormatter;

public class BorrowRequestResponse {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private String requestId;
    private String itemTitle;
    private String requestDate;
    private String expectedPickupDate;
    private int durationDays;
    private String status;
    private String adminNotes;

    public BorrowRequestResponse(BorrowRequest req) {
        this.requestId = req.getRequestId();
        this.itemTitle = req.getItemTitle();
        this.requestDate = req.getRequestDate().format(DATE_FMT);
        this.expectedPickupDate = req.getExpectedPickupDate().format(DATE_FMT);
        this.durationDays = req.getDurationDays();
        this.status = req.getStatus();
        this.adminNotes = req.getAdminNotes();
    }

    // Getters for JSON serialization
    public String getRequestId() { return requestId; }
    public String getItemTitle() { return itemTitle; }
    public String getRequestDate() { return requestDate; }
    public String getExpectedPickupDate() { return expectedPickupDate; }
    public int getDurationDays() { return durationDays; }
    public String getStatus() { return status; }
    public String getAdminNotes() { return adminNotes; }
}
