package models;

public class Student extends User {
    private String department;
    private int yearLevel;

    public Student(String userID, String fullName, String email, String passwordHash,
                   String accountStatus, String department, int yearLevel) {
        super(userID, fullName, email, passwordHash, "Student", accountStatus);
        this.department = department;
        this.yearLevel = yearLevel;
    }

    public String getDepartment() { return department; }
    public int getYearLevel() { return yearLevel; }
}
