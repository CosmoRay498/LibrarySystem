package models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Rental — Represents a book/item checkout record
 */
public class Rental {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private String rentalId;
    private String studentName;
    private String studentId;
    private String itemTitle;
    private String itemId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status; // ACTIVE, RETURNED, OVERDUE

    // Default constructor — required for Gson
    public Rental() {}

    public Rental(String rentalId, String studentName, String studentId,
                  String itemTitle, String itemId,
                  LocalDate borrowDate, LocalDate dueDate) {
        this.rentalId = rentalId;
        this.studentName = studentName;
        this.studentId = studentId;
        this.itemTitle = itemTitle;
        this.itemId = itemId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = "ACTIVE";
    }

    // Full constructor
    public Rental(String rentalId, String studentName, String studentId,
                  String itemTitle, String itemId,
                  LocalDate borrowDate, LocalDate dueDate,
                  LocalDate returnDate, String status) {
        this.rentalId = rentalId;
        this.studentName = studentName;
        this.studentId = studentId;
        this.itemTitle = itemTitle;
        this.itemId = itemId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    // ===== Getters =====
    public String getRentalId()       { return rentalId; }
    public String getStudentName()    { return studentName; }
    public String getStudentId()      { return studentId; }
    public String getItemTitle()      { return itemTitle; }
    public String getItemId()        { return itemId; }
    public LocalDate getBorrowDate()  { return borrowDate; }
    public LocalDate getDueDate()     { return dueDate; }
    public LocalDate getReturnDate()  { return returnDate; }
    public String getStatus()         { return status; }

    // ===== String format getters =====
    public String getBorrowDateStr() {
        return borrowDate != null ? borrowDate.format(FMT) : "";
    }

    public String getDueDateStr() {
        return dueDate != null ? dueDate.format(FMT) : "";
    }

    public String getReturnDateStr() {
        return returnDate != null ? returnDate.format(FMT) : "";
    }

    // ===== Setters =====
    public void setRentalId(String rentalId)     { this.rentalId = rentalId; }
    public void setStudentName(String name)      { this.studentName = name; }
    public void setStudentId(String id)          { this.studentId = id; }
    public void setItemTitle(String title)       { this.itemTitle = title; }
    public void setItemId(String id)             { this.itemId = id; }
    public void setBorrowDate(LocalDate date)    { this.borrowDate = date; }
    public void setDueDate(LocalDate date)       { this.dueDate = date; }
    public void setReturnDate(LocalDate date)    { this.returnDate = date; }
    public void setStatus(String status)         { this.status = status; }

    // ===== Helper Methods =====
    public boolean isOverdue() {
        return "ACTIVE".equals(status) &&
               LocalDate.now().isAfter(dueDate);
    }

    public void markAsReturned() {
        this.returnDate = LocalDate.now();
        this.status = "RETURNED";
    }

    public void refreshStatus() {
        // Only check if currently active — skip if already returned
        if ("ACTIVE".equals(this.status) && this.dueDate != null) {
            if (LocalDate.now().isAfter(this.dueDate)) {
                this.status = "OVERDUE";
            }
        }
    }
}
