package models;

public abstract class User {
    private String userID;
    private String fullName;
    private String email;
    private String passwordHash;
    private String role;
    private String accountStatus; // "Pending", "Active", "Suspended"

    public User(String userID, String fullName, String email,
                String passwordHash, String role, String accountStatus) {
        this.userID = userID;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.accountStatus = accountStatus;
    }

    public String getUserID() { return userID; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public String getAccountStatus() { return accountStatus; }

    public void setAccountStatus(String status) { this.accountStatus = status; }
}
