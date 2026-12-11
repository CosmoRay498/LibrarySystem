package auth;

import database.DatabaseHelper;
import models.Student;
import models.Admin;
import validation.StudentIDValidator;
import java.util.Locale;
import java.util.regex.Pattern;

public class SignUpService {
    private static final Pattern STUDENT_EMAIL_PATTERN =
        Pattern.compile("^[\\w.-]+@student\\.sti\\.edu\\.ph$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ADMIN_EMAIL_PATTERN =
        Pattern.compile("^[\\w.-]+@sti\\.edu\\.ph$", Pattern.CASE_INSENSITIVE);
    private static final int MIN_PASSWORD_LENGTH = 8;

    public static class SignUpResult {
        public boolean success;
        public String message;
        public String userId;
        public String redirectUrl;

        public SignUpResult(boolean success, String message, String userId, String redirectUrl) {
            this.success = success;
            this.message = message;
            this.userId = userId;
            this.redirectUrl = redirectUrl;
        }
    }

    public static SignUpResult registerStudent(String studentID, String fullName,
            String email, String password, String confirmPassword, String department, int yearLevel) {
        if (isNullOrBlank(studentID) || isNullOrBlank(fullName) || isNullOrBlank(email)
                || isNullOrBlank(password) || isNullOrBlank(confirmPassword) || isNullOrBlank(department)) {
            return fail("All required fields must be filled.");
        }
        studentID = studentID.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        fullName = fullName.trim();
        department = department.trim();

        if (!StudentIDValidator.isValid(studentID)) {
            return fail("Invalid Student ID format. Use: 02000 + 6 digits (e.g., 02000123456).");
        }
        if (yearLevel < 1 || yearLevel > 4) return fail("Year level must be between 1 and 4.");
        if (!STUDENT_EMAIL_PATTERN.matcher(email).matches()) {
            return fail("Email must be a valid @student.sti.edu.ph address.");
        }
        if (!password.equals(confirmPassword)) return fail("Passwords do not match.");
        if (password.length() < MIN_PASSWORD_LENGTH) return fail("Password must be at least 8 characters.");
        if (DatabaseHelper.userIDExists(studentID)) return fail("This Student ID is already registered.");
        if (DatabaseHelper.emailExists(email)) return fail("This email is already registered.");

        Student student = new Student(studentID, fullName, email, hashPassword(password),
                "Pending", department, yearLevel);
        if (!DatabaseHelper.saveUser(student)) return fail("Failed to create account. Please try again.");

        return new SignUpResult(true,
                "Student registration successful! Your account is pending approval. Please wait for library staff approval.",
                studentID, null);
    }

    public static SignUpResult registerAdmin(String adminID, String fullName, String email,
            String password, String confirmPassword, String accessLevel) {
        return saveAdmin(adminID, fullName, email, password, confirmPassword, accessLevel, "Active");
    }

    // Public signup must never grant active administrator privileges.
    public static SignUpResult requestLibrarianAccount(String staffID, String fullName,
            String email, String password, String confirmPassword) {
        return requestLibrarianAccount(staffID, fullName, email, password, confirmPassword,
                "Librarian", "Pending");
    }

    public static SignUpResult requestLibrarianAccount(String staffID, String fullName,
            String email, String password, String confirmPassword, String accessLevel, String accountStatus) {
        if (isNullOrBlank(staffID) || StudentIDValidator.isValid(staffID)) {
            return fail("Enter a valid Staff ID that is different from the student ID format.");
        }
        return saveAdmin(staffID.trim(), fullName, email, password, confirmPassword,
                accessLevel, "Pending");
    }

    private static SignUpResult saveAdmin(String adminID, String fullName, String email,
            String password, String confirmPassword, String accessLevel, String accountStatus) {
        if (isNullOrBlank(adminID) || isNullOrBlank(fullName) || isNullOrBlank(email)
                || isNullOrBlank(password) || isNullOrBlank(confirmPassword)) {
            return fail("All required fields must be filled.");
        }
        adminID = adminID.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        fullName = fullName.trim();
        if (!ADMIN_EMAIL_PATTERN.matcher(email).matches()) return fail("Admin email must be a valid @sti.edu.ph address.");
        if (!password.equals(confirmPassword)) return fail("Passwords do not match.");
        if (password.length() < MIN_PASSWORD_LENGTH) return fail("Password must be at least 8 characters.");
        if (DatabaseHelper.userIDExists(adminID)) return fail("This Staff ID is already registered.");
        if (DatabaseHelper.emailExists(email)) return fail("This email is already registered.");

        Admin admin = new Admin(adminID, fullName, email, hashPassword(password), accountStatus, accessLevel);
        if (!DatabaseHelper.saveUser(admin)) return fail("Failed to create staff account. Please try again.");
        return new SignUpResult(true,
                "Librarian registration submitted! Your account is pending administrator approval.",
                adminID, null);
    }

    private static SignUpResult fail(String message) {
        return new SignUpResult(false, message, null, null);
    }

    private static boolean isNullOrBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Existing account records use this hash; migrate to BCrypt before production deployment.
    private static String hashPassword(String password) {
        return Integer.toHexString(password.hashCode());
    }
}
