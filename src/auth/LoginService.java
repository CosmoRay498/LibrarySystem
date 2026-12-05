package auth;

import database.DatabaseHelper;
import models.User;
import java.util.UUID;

public class LoginService {

    public static class LoginResult {
        public boolean success;
        public String message;
        public String userRole;
        public String redirectUrl;
        public String sessionToken;

        public LoginResult(boolean success, String message, String userRole,
                           String redirectUrl, String sessionToken) {
            this.success = success;
            this.message = message;
            this.userRole = userRole;
            this.redirectUrl = redirectUrl;
            this.sessionToken = sessionToken;
        }
    }

    public static LoginResult authenticate(String userIdentifier, String password) {
        User user;

        // Look up by email or ID
        if (userIdentifier.contains("@")) {
            user = DatabaseHelper.findUserByEmail(userIdentifier);
        } else {
            user = DatabaseHelper.findUserByID(userIdentifier);
        }

        // User not found
        if (user == null) {
            return new LoginResult(false,
                "User not found. Please check your Student ID or email.",
                null, "/login?error=invalid_credentials", null);
        }

        // Check account status
        String status = user.getAccountStatus();
        if ("Pending".equals(status)) {
            return new LoginResult(false,
                "Your account is pending approval. Please wait for library staff approval.",
                null, "/login?error=pending_approval", null);
        }
        if ("Suspended".equals(status)) {
            return new LoginResult(false,
                "Your account has been suspended. Contact the library administrator.",
                null, "/login?error=suspended", null);
        }

        // Verify password
        String inputHash = hashPassword(password);
        if (!inputHash.equals(user.getPasswordHash())) {
            return new LoginResult(false,
                "Incorrect password. Please try again.",
                null, "/login?error=invalid_credentials", null);
        }

        // Generate session token
        String token = UUID.randomUUID().toString();
        Session.getInstance().login(user, token);

        // Role-based redirect
        String redirect = "Student".equals(user.getRole())
            ? "/student/dashboard"
            : "/admin/dashboard";

        return new LoginResult(true,
            "Welcome back, " + user.getFullName() + "!",
            user.getRole(), redirect, token);
    }

    public static String logout() {
        Session.getInstance().logout();
        return "Logged out successfully.";
    }

    private static String hashPassword(String password) {
        return Integer.toHexString(password.hashCode());
    }
}
