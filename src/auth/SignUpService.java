package auth;
import database.DatabaseHelper;
import models.Student;
import models.Admin;
import validation.StudentIDValidator;
import java.util.regex.Pattern;

public class SignUpService {

    private static final Pattern STUDENT_EMAIL_PATTERN =
        Pattern.compile("^[\\w.-]+@student\\.sti\\.edu\\.ph$");
    private static final Pattern ADMIN_EMAIL_PATTERN =
        Pattern.compile("^[\\w.-]+@sti\\.edu\\.ph$");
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
            String email, String password, String confirmPassword,
            String department, int yearLevel) {

        // 1. Required fields validation
        if (isNullOrBlank(studentID) || isNullOrBlank(fullName) ||
            isNullOrBlank(email) || isNullOrBlank(password) ||
            isNullOrBlank(confirmPassword) || isNullOrBlank(department)) {
            return new SignUpResult(false, "All required fields must be filled.", null, null);
        }

        // 2. Student ID validation
        if (!StudentIDValidator.isValid(studentID)) {
            return new SignUpResult(false,
                "Invalid Student ID format. Use: 02000 + 6 digits (e.g., 02000123456)",
                null, null);
        }
        if (yearLevel < 1 || yearLevel > 4) {
            return new SignUpResult(false, "Year level must be between 1 and 4.", null, null);
        }

        // 3. Email validation
        if (!STUDENT_EMAIL_PATTERN.matcher(email).matches()) {
            return new SignUpResult(false,
                "Email must be a valid @student.sti.edu.ph address.", null, null);
        }

        // 4. Password match
        if (!password.equals(confirmPassword)) {
            return new SignUpResult(false, "Passwords do not match.", null, null);
        }

        // 5. Password length
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return new SignUpResult(false,
                "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.", null, null);
        }

        // 6. Duplicate check
        if (DatabaseHelper.userIDExists(studentID)) {
            return new SignUpResult(false, "This Student ID is already registered.", null, null);
        }
        if (DatabaseHelper.emailExists(email)) {
            return new SignUpResult(false, "This email is already registered.", null, null);
        }

        // 7. Create student account (Pending approval)
        String passwordHash = hashPassword(password);
        Student newStudent = new Student(
            studentID, fullName, email, passwordHash,
            "Pending", department, yearLevel
        );

        boolean saved = DatabaseHelper.saveUser(newStudent);
        if (!saved) {
            return new SignUpResult(false, "Failed to create account. Please try again.", null, null);
        }

        return new SignUpResult(true,
            "Student registration successful! Your account is pending approval. Please wait for library staff approval.",
            studentID, "/login?msg=signup_success");
    }

    public static SignUpResult registerAdmin(String adminID, String fullName,
            String email, String password, String confirmPassword, String accessLevel) {
        return saveAdmin(adminID, fullName, email, password, confirmPassword, accessLevel, "Active");
    }
    
        public static SignUpResult requestLibrarianAccount(String staffID, String fullName,
            String email, String password, String confirmPassword, String accessLevel, String accountStatus) {
        if (StudentIDValidator.isValid(staffID)) {
            return new SignUpResult(false, "Invalid Staff ID format. Staff IDs should not follow the Student ID format.", null, null);
        }
        return saveAdmin(staffID, fullName, email, password, confirmPassword, accessLevel, accountStatus);
    }

        private static SignUpResult saveAdmin(String adminID, String fullName,
            String email, String password, String confirmPassword, String accessLevel, String accountStatus) {
        if (isNullOrBlank(adminID) || isNullOrBlank(fullName) ||
            isNullOrBlank(email) || isNullOrBlank(password)) {
            return new SignUpResult(false, "All required fields must be filled.", null, null);
        }

        if (!ADMIN_EMAIL_PATTERN.matcher(email).matches()) {
            return new SignUpResult(false,
                "Admin email must be a valid @sti.edu.ph address.", null, null);
        }

        if (!password.equals(confirmPassword)) {
            return new SignUpResult(false, "Passwords do not match.", null, null);
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            return new SignUpResult(false,
                "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.", null, null);
        }

        if (DatabaseHelper.userIDExists(adminID)) {
            return new SignUpResult(false, "This Admin ID is already registered.", null, null);
        }
        if (DatabaseHelper.emailExists(email)) {
            return new SignUpResult(false, "This email is already registered.", null, null);
        }

        String passwordHash = hashPassword(password);
        Admin newAdmin = new Admin(adminID, fullName, email, passwordHash, accountStatus, accessLevel);

        boolean saved = DatabaseHelper.saveUser(newAdmin);
        if (!saved) {
            return new SignUpResult(false, "Failed to create admin account.", null, null);
        }

        if ("Pending".equals(accountStatus)) {
            return new SignUpResult(true,
                "Librarian registration submitted! Contact the library administrator for approval.", adminID, null);
        }

        return new SignUpResult(true,
            "Admin account created successfully.", adminID, "/admin/dashboard");
    }

    private static boolean isNullOrBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // REPLACE with BCrypt in production
    private static String hashPassword(String password) {
        return Integer.toHexString(password.hashCode());
    }
}
