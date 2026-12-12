package models;

import java.time.LocalDate;

/** A student's request to return an existing rental. */
public class ReturnRequest {
    private String requestId;
    private String rentalId;
    private String studentId;
    private String studentName;
    private String itemTitle;
    private String condition;
    private LocalDate requestDate;
    private String status;
    private String adminNotes;

    public ReturnRequest(String requestId, String rentalId, String studentId,
                         String studentName, String itemTitle, String condition) {
        this.requestId = requestId;
        this.rentalId = rentalId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.itemTitle = itemTitle;
        this.condition = condition;
        this.requestDate = LocalDate.now();
        this.status = "Pending";
        this.adminNotes = "";
    }

    public String getRequestId() { return requestId; }
    public String getRentalId() { return rentalId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getItemTitle() { return itemTitle; }
    public String getCondition() { return condition; }
    public LocalDate getRequestDate() { return requestDate; }
    public String getStatus() { return status; }
    public String getAdminNotes() { return adminNotes; }

    public void approve(String notes) {
        this.status = "Approved";
        this.adminNotes = notes == null ? "" : notes;
    }

    public void reject(String reason) {
        this.status = "Rejected";
        this.adminNotes = reason == null ? "" : reason;
    }
}
