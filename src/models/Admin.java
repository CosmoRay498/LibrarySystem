package models;

public class Admin extends User {
    private String accessLevel;

    public Admin(String userID, String fullName, String email,
                 String passwordHash, String accountStatus, String accessLevel) {
        super(userID, fullName, email, passwordHash, "Admin", accountStatus);
        this.accessLevel = accessLevel;
    }

    public String getAccessLevel() { return accessLevel; }
}
