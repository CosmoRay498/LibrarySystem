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

        public LoginResult(boolean success, String message, String userRole, String redirectUrl, String sessionToken) {
            this.success = success;
            this.message = message;
            this.userRole = userRole;
            this.redirectUrl = redirectUrl;
            this.sessionToken = sessionToken;
        }
    }

    public static LoginResult authenticate(String identifier, String password) {
        return authenticate(identifier, password, null);
    }

    public static LoginResult authenticate(String identifier, String password, String expectedRole) {
        if (identifier == null || password == null || identifier.trim().isEmpty() || password.isEmpty()) {
            return failed("Enter your ID/email and password.", "/login?error=missing_fields");
        }

        String lookup = identifier.trim();
        User user = lookup.contains("@")
            ? DatabaseHelper.findUserByEmail(lookup.toLowerCase())
            : DatabaseHelper.findUserByID(lookup);

        if (user == null || (expectedRole != null && !expectedRole.equals(user.getRole()))
                || !hashPassword(password).equals(user.getPasswordHash())) {
            return failed("The ID, email, or password does not match the selected account type.",
                    "/login?error=invalid_credentials");
        }

        String status = user.getAccountStatus();
        if ("Pending".equals(status)) {
            return failed("Your account is pending approval. Please wait for library staff approval.",
                    "/login?error=pending_approval");
        }
        if (!"Active".equals(status)) {
            return failed("Your account is suspended or inactive. Contact the library administrator.",
                    "/login?error=suspended");
        }

        String token = UUID.randomUUID().toString();
        Session.getInstance().login(user, token);
        String redirect = "Student".equals(user.getRole())
                ? "/web/student/dashboard.html" : "/web/admin/dashboard.html";

        LoginResult result = new LoginResult(true, "Welcome back, " + user.getFullName() + "!",
                user.getRole(), redirect, token);
        result.user = user;
        return result;
    }

    private static LoginResult failed(String message, String redirect) {
        return new LoginResult(false, message, null, redirect, null);
    }

    public static String logout() {
        Session.getInstance().logout();
        return "Logged out successfully.";
    }

    // Kept compatible with the existing registration service.
    private static String hashPassword(String password) {
        return Integer.toHexString(password.hashCode());
    }
}
