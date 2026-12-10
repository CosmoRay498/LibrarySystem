package dto;

import models.ReturnRequest;
import java.time.format.DateTimeFormatter;

public class ReturnRequestResponse {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    private String requestId;
    private String itemTitle;
    private String requestDate;
    private String condition;
    private String status;
    private String adminNotes;

    public ReturnRequestResponse(ReturnRequest req) {
        this.requestId = req.getRequestId();
        this.itemTitle = req.getItemTitle();
        this.requestDate = req.getRequestDate().format(DATE_FMT);
        this.condition = req.getCondition();
        this.status = req.getStatus();
        this.adminNotes = req.getAdminNotes();
    }

    // Getters
    public String getRequestId() { return requestId; }
    public String getItemTitle() { return itemTitle; }
    public String getRequestDate() { return requestDate; }
    public String getCondition() { return condition; }
    public String getStatus() { return status; }
    public String getAdminNotes() { return adminNotes; }
}
