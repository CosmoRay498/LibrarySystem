package auth;
import models.User;
import database.DatabaseHelper;

public class Session {
    private static Session instance;
    private User currentUser;
    private boolean isActive;
    private String sessionToken;

    private Session() {
        this.isActive = false;
        this.currentUser = null;
        this.sessionToken = null;
    }

    public void refreshCurrentUser() {
        if (currentUser != null) {
            String userId = currentUser.getUserID();
            // Fetch fresh copy from database
            User freshUser = DatabaseHelper.findUserByID(userId);
            if (freshUser != null) {
                this.currentUser = freshUser;
            }
        }
    }

    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public void login(User user, String token) {
        this.currentUser = user;
        this.isActive = true;
        this.sessionToken = token;
    }

    public void logout() {
        this.currentUser = null;
        this.isActive = false;
        this.sessionToken = null;
    }

    public static boolean isStudent() {
        Session s = getInstance();
        return s.isActive && "Student".equals(s.getUserRole());
    }

    public User getCurrentUser() { return currentUser; }
    public boolean isActive() { return isActive; }
    public String getUserRole() { return isActive ? currentUser.getRole() : null; }
    public String getSessionToken() { return sessionToken; }
}
