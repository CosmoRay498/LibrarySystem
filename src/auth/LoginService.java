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
        public User user;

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
        return authenticate(userIdentifier, password, null);
    }

    public static LoginResult authenticate(String userIdentifier, String password, User preFetchedUser) {
        User user = preFetchedUser;

        // Look up by email or ID
        if (userIdentifier.contains("@")) {
            user = DatabaseHelper.findUserByEmail(userIdentifier);
        } else {
            user = DatabaseHelper.findUserByID(userIdentifier);
        }

        // User not found
        if (user == null || (expectedRole != null && !expectedRole.equals(user.getRole()))
        || !hashPassword(password).equals(user.getPasswordHash())) {
            return new LoginResult(false,
                "The ID, email, or password does not match the selected account type.",
                null, "/login?error=invalid_credentials", null);
        }

        // Check account status
        String status = user.getAccountStatus();
        if ("Pending".equals(status)) {
            return new LoginResult(false,
                "Your account is pending approval. Please wait for library staff approval.",
                null, "/login?error=pending_approval", null);
        }
        if (!"Active".equals(status)) {
            return new LoginResult(false,
                "Your account has been suspended. Contact the library administrator.",
                null, "/login?error=suspended", null);
        }

        // Generate session token
        String token = UUID.randomUUID().toString();
        Session.getInstance().login(user, token);

        // Role-based redirect
        String redirect = "Student".equals(user.getRole())
            ? "/student/dashboard"
            : "/web/admin/dashboard.html";

        LoginResult result = new LoginResult(true,
            "Welcome back, " + user.getFullName() + "!",
            user.getRole(), redirect, token);
        result.user = user; // Attach the user object to the result
        return result;
    }

    public static String logout() {
        Session.getInstance().logout();
        return "Logged out successfully.";
    }

    private static String hashPassword(String password) {
        return Integer.toHexString(password.hashCode());
    }
}
