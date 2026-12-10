package services;

import auth.Session;
import database.DatabaseHelper;
import models.Student;
import dto.StudentProfileResponse;
import java.util.regex.Pattern;

public class StudentProfileService {
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[\\w.-]+@student\\.sti\\.edu\\.ph$");

    public static StudentProfileResponse getProfile() {
        StudentProfileResponse resp = new StudentProfileResponse();
        try {
            Session session = Session.getInstance();
            Student s = (Student) session.getCurrentUser();
            resp.setStudentId(s.getUserID());
            resp.setFullName(s.getFullName());
            resp.setEmail(s.getEmail());
            resp.setDepartment(s.getDepartment());
            resp.setYearLevel(s.getYearLevel());
            resp.setSuccess(true);
        } catch (Exception e) {
            resp.setSuccess(false);
            resp.setMessage("Session error — please log in again");
        }
        return resp;
    }

    public static StudentProfileResponse updateNameAndEmail(String newName, String newEmail) {
        StudentProfileResponse resp = new StudentProfileResponse();
        
        try {
            Session session = Session.getInstance();
            Student s = (Student) session.getCurrentUser();
            String studentId = s.getUserID();
            
            // Validation
            if (newName == null || newName.isBlank()) {
                resp.setSuccess(false);
                resp.setMessage("Full name cannot be empty");
                return resp;
            }
            if (!EMAIL_PATTERN.matcher(newEmail).matches()) {
                resp.setSuccess(false);
                resp.setMessage("Email must be a valid @student.sti.edu.ph address");
                return resp;
            }
            if (!newEmail.equals(s.getEmail()) && DatabaseHelper.emailExists(newEmail)) {
                resp.setSuccess(false);
                resp.setMessage("This email is already registered");
                return resp;
            }
            
            boolean updated = DatabaseHelper.updateUserInfo(studentId, newName, newEmail);
            if (updated) {
                resp.setSuccess(true);
                resp.setMessage("Profile updated successfully");
                // Refresh session data
                session.refreshCurrentUser();
            } else {
                resp.setSuccess(false);
                resp.setMessage("Update failed — please try again");
            }
        } catch (Exception e) {
            resp.setSuccess(false);
            resp.setMessage("Error: " + e.getMessage());
        }
        return resp;
    }

    public static StudentProfileResponse changePassword(String currentPass, String newPass, String confirmPass) {
        StudentProfileResponse resp = new StudentProfileResponse();
        
        try {
            Session session = Session.getInstance();
            Student s = (Student) session.getCurrentUser();
            
            if (currentPass.isBlank() || newPass.isBlank() || confirmPass.isBlank()) {
                resp.setSuccess(false);
                resp.setMessage("All fields are required");
                return resp;
            }
            if (newPass.length() < 8) {
                resp.setSuccess(false);
                resp.setMessage("New password must be at least 8 characters");
                return resp;
            }
            if (!newPass.equals(confirmPass)) {
                resp.setSuccess(false);
                resp.setMessage("New passwords do not match");
                return resp;
            }
            
            // Verify current password
            String currentHash = String.valueOf(currentPass.hashCode());
            if (!currentHash.equals(s.getPasswordHash())) {
                resp.setSuccess(false);
                resp.setMessage("Current password is incorrect");
                return resp;
            }
            
            String newHash = String.valueOf(newPass.hashCode());
            boolean updated = DatabaseHelper.updateUserPassword(s.getUserID(), newHash);
            
            if (updated) {
                resp.setSuccess(true);
                resp.setMessage("Password changed successfully");
            } else {
                resp.setSuccess(false);
                resp.setMessage("Password update failed");
            }
        } catch (Exception e) {
            resp.setSuccess(false);
            resp.setMessage("Error: " + e.getMessage());
        }
        return resp;
    }
}
