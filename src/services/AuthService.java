package services;

import auth.Session;
import models.User;
import models.Admin;
import java.util.concurrent.CompletableFuture;

public class AuthService {

    // === Permission Result ===
    public static class PermissionResult {
        public boolean allowed;
        public String message;
        public String redirectTo;

        public PermissionResult(boolean allowed, String message, String redirectTo) {
            this.allowed = allowed;
            this.message = message;
            this.redirectTo = redirectTo;
        }
    }

    // Check if current user is an active Admin
    public CompletableFuture<PermissionResult> requireAdminAsync() {
        return CompletableFuture.supplyAsync(() -> {
            Session session = Session.getInstance();

            // Check if logged in
            if (!session.isActive()) {
                return new PermissionResult(false,
                        "Please log in to continue.", "/login");
            }

            // Check role
            if (!"Admin".equals(session.getUserRole())) {
                return new PermissionResult(false,
                        "Administrator privileges required.", "/dashboard");
            }

            // Check account status
            User user = session.getCurrentUser();
            if (!"Active".equals(user.getAccountStatus())) {
                return new PermissionResult(false,
                        "Your account is not active.", "/login");
            }

            return new PermissionResult(true, "Admin verified", null);
        });
    }

    // Get current admin info
    public Admin getCurrentAdmin() {
        Session session = Session.getInstance();
        if (session.isActive() && "Admin".equals(session.getUserRole())) {
            return (Admin) session.getCurrentUser();
        }
        return null;
    }
}
