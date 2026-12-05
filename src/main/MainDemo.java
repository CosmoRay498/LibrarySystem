package main;
import auth.SignUpService;
import auth.LoginService;
import auth.Session;
import validation.StudentIDValidator;

public class MainDemo {
    public static void main(String[] args) {
        System.out.println("===== STI COLLEGE LIBRARY — WEB BACKEND LOGIC DEMO =====\n");

        // ========== STUDENT ID VALIDATION TESTS ==========
        System.out.println("--- 1. Student ID Validation ---");
        String[] testIds = {"02000123456", "02000000001", "02001123456", "0200012345"};
        for (String id : testIds) {
            System.out.println("  " + id + " → " + (StudentIDValidator.isValid(id) ? "✅ Valid" : "❌ Invalid"));
        }
        System.out.println();

        // ========== STUDENT SIGN UP ==========
        System.out.println("--- 2. Student Registration ---");
        SignUpService.SignUpResult signupResult = SignUpService.registerStudent(
            "02000123456",
            "Juan Dela Cruz",
            "juan.delacruz@student.sti.edu.ph",
            "STIlibrary2026",
            "STIlibrary2026",
            "Information Technology",
            3
        );
        System.out.println("  Success: " + signupResult.success);
        System.out.println("  Message: " + signupResult.message);
        System.out.println("  Redirect URL: " + signupResult.redirectUrl + "\n");

        // Duplicate registration attempt
        System.out.println("--- 3. Duplicate Registration Attempt ---");
        SignUpService.SignUpResult duplicateResult = SignUpService.registerStudent(
            "02000123456",
            "Duplicate User",
            "duplicate@student.sti.edu.ph",
            "password123",
            "password123",
            "Business Administration",
            2
        );
        System.out.println("  Success: " + duplicateResult.success);
        System.out.println("  Message: " + duplicateResult.message + "\n");

        // ========== ADMIN CREATION ==========
        System.out.println("--- 4. Admin Registration ---");
        SignUpService.SignUpResult adminSignup = SignUpService.registerAdmin(
            "ADM001",
            "Maria Librarian",
            "library.admin@sti.edu.ph",
            "AdminPass2026!",
            "AdminPass2026!",
            "Full Access"
        );
        System.out.println("  Success: " + adminSignup.success);
        System.out.println("  Message: " + adminSignup.message);
        System.out.println("  Redirect URL: " + adminSignup.redirectUrl + "\n");

        // ========== LOGIN — Admin ==========
        System.out.println("--- 5. Admin Login ---");
        LoginService.LoginResult adminLogin = LoginService.authenticate(
            "library.admin@sti.edu.ph", "AdminPass2026!"
        );
        System.out.println("  Success: " + adminLogin.success);
        System.out.println("  Message: " + adminLogin.message);
        System.out.println("  Role: " + adminLogin.userRole);
        System.out.println("  Redirect URL: " + adminLogin.redirectUrl);
        System.out.println("  Session Token: " + adminLogin.sessionToken.substring(0, 12) + "...\n");

        // ========== SESSION CHECK ==========
        System.out.println("--- 6. Session Status ---");
        Session session = Session.getInstance();
        System.out.println("  Active: " + session.isActive());
        System.out.println("  Current User: " + (session.getCurrentUser() != null 
            ? session.getCurrentUser().getFullName() : "None"));
        System.out.println("  User Role: " + session.getUserRole() + "\n");

        // ========== LOGOUT ==========
        System.out.println("--- 7. Logout ---");
        String logoutMsg = LoginService.logout();
        System.out.println("  " + logoutMsg);
        System.out.println("  Session Active: " + session.isActive());
    }
}
