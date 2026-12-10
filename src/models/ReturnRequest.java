package models;

public class ReturnRequest {
    private String requestId;
    private String studentId;
    private String studentName;
    private String itemId;
    private String itemTitle;
    private LocalDate requestDate;
    private LocalDate expectedReturnDate;
    private String status;
    private String adminNotes;

    public ReturnRequest(String requestId, String studentId, String studentName, String itemId, String itemTitle, LocalDate expectedReturnDate) {
        this.requestId = requestId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.requestDate = LocalDate.now();
        this.expectedReturnDate = expectedReturnDate;
        this.status = "Pending";
        this.adminNotes = "";
    }

    // Getters only — no setters (immutable except for admin actions)
    public String getRequestId() { return requestId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getItemId() { return itemId; }
    public String getItemTitle() { return itemTitle; }
    public LocalDate getRequestDate() { return requestDate; }
    public LocalDate getExpectedReturnDate() { return expectedReturnDate; }
    public String getStatus() { return status; }
    public String getAdminNotes() { return adminNotes; }

    // Admin actions
    public void approve(String notes) {
        this.status = "Approved";
        this.adminNotes = notes;
    }

    public void reject(String reason) {
        this.status = "Rejected";
        this.adminNotes = reason;
    }
}
