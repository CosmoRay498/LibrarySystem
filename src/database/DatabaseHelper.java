package database;

import models.Admin;
import models.Rental;
import models.Student;
import models.User;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class DatabaseHelper {
    // ========== RENTAL METHODS ==========
    private static final Map<String, models.Rental> rentalsById = new java.util.HashMap<>();

    public static java.util.List<models.Rental> getRentalsByStatus(String status) {
        if ("All".equals(status)) {
        return new java.util.ArrayList<>(rentalsById.values());
        }
        return rentalsById.values().stream()
        .filter(r -> status.equals(r.getStatus()))
        .collect(java.util.stream.Collectors.toList());
    }

    public static boolean markRentalAsReturned(String rentalId) {
        models.Rental rental = rentalsById.get(rentalId);
        if (rental == null) return false;
        rental.setStatus("Returned");
        rental.setReturnDate(java.time.LocalDate.now());
        return true;
    }

    public static void saveRental(models.Rental rental) {
        rentalsById.put(rental.getRentalId(), rental);
    }

    private static final Map<String, User> usersByID = new HashMap<>();
    private static final Map<String, User> usersByEmail = new HashMap<>();

    public static boolean saveUser(User user) {
        if (usersByID.containsKey(user.getUserID())) {
            return false;
        }
        usersByID.put(user.getUserID(), user);
        usersByEmail.put(user.getEmail(), user);
        return true;
    }
    public static User findUserByID(String userID) {
        return usersByID.get(userID);
    }
    public static User findUserByEmail(String email) {
        return usersByEmail.get(email);
    }
    public static boolean userIDExists(String userID) {
        return usersByID.containsKey(userID);
    }
    public static boolean emailExists(String email) {
        return usersByEmail.containsKey(email);
    }

    public static void clearAll() {
        usersByID.clear();
        usersByEmail.clear();
    }

        // =====================================================
    // === ADMIN PROFILE — MISSING METHODS (ADD THESE) ===
    // =====================================================

    public static boolean updateUserInfo(String userId, String newFullName, String newEmail) {
        User user = findUserByID(userId);
        if (user == null) {
            return false;
        }

        // Remove old email mapping if email changed
        if (!newEmail.equals(user.getEmail())) {
            usersByEmail.remove(user.getEmail());
        }

        // Create updated user based on type
        User updatedUser;
        if (user instanceof Admin) {
            Admin a = (Admin) user;
            updatedUser = new Admin(
                a.getUserID(),
                newFullName,
                newEmail,
                a.getPasswordHash(),
                a.getAccountStatus(),
                a.getAccessLevel()
            );
        } else if (user instanceof models.Student) {
            models.Student s = (models.Student) user;
            updatedUser = new models.Student(
                s.getUserID(),
                newFullName,
                newEmail,
                s.getPasswordHash(),
                s.getAccountStatus(),
                s.getDepartment(),
                s.getYearLevel()
            );
        } else {
            return false;
        }

        // Save back to both maps
        usersByID.put(userId, updatedUser);
        usersByEmail.put(newEmail, updatedUser);
        return true;
    }

    /**
     * Update user's password hash
     */
    public static boolean updateUserPassword(String userId, String newPasswordHash) {
        User user = findUserByID(userId);
        if (user == null) {
            return false;
        }

        User updatedUser;
        if (user instanceof Admin) {
            Admin a = (Admin) user;
            updatedUser = new Admin(
                a.getUserID(),
                a.getFullName(),
                a.getEmail(),
                newPasswordHash,
                a.getAccountStatus(),
                a.getAccessLevel()
            );
        } else if (user instanceof models.Student) {
            models.Student s = (models.Student) user;
            updatedUser = new models.Student(
                s.getUserID(),
                s.getFullName(),
                s.getEmail(),
                newPasswordHash,
                s.getAccountStatus(),
                s.getDepartment(),
                s.getYearLevel()
            );
        } else {
            return false;
        }

        usersByID.put(userId, updatedUser);
        usersByEmail.put(updatedUser.getEmail(), updatedUser);
        return true;
    }


        // ===== STUDENT STATISTICS =====
    public static Map<String, Object> getStudentStats(String studentId) {
        Map<String, Object> stats = new HashMap<>();
        List<Rental> allRentals = getRentalsByStudentId(studentId);
        
        long total = allRentals.size();
        long active = allRentals.stream()
                .filter(r -> !"Returned".equals(r.getStatus()))
                .count();
        long overdue = allRentals.stream()
                .filter(r -> !"Returned".equals(r.getStatus()) && isOverdue(r))
                .count();
        long returned = allRentals.stream()
                .filter(r -> "Returned".equals(r.getStatus()))
                .count();

        stats.put("totalRentals", total);
        stats.put("activeRentals", active);
        stats.put("overdueCount", overdue);
        stats.put("returnedCount", returned);
        return stats;
    }

    public static List<Rental> getRentalsByStudentId(String studentId) {
        return rentalsById.values().stream()
                .filter(r -> studentId.equals(r.getStudentId()))
                .collect(java.util.stream.Collectors.toList());
    }

    private static boolean isOverdue(Rental rental) {
        try {
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd");
            java.time.LocalDate dueDate = java.time.LocalDate.parse(rental.getDueDateStr(), fmt);
            return java.time.LocalDate.now().isAfter(dueDate) && !"Returned".equals(rental.getStatus());
        } catch (Exception e) {
            return false;
        }
    }

    public static String getStudentIdPrefix(String fullId) {
        if (fullId == null || fullId.length() < 5) return fullId;
        return fullId.substring(0, 5);
    }

    public static List<Student> getAllStudents() {
        return usersByID.values().stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .collect(java.util.stream.Collectors.toList());
    }

    public static List<Student> searchStudents(String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        if (kw.isBlank()) return getAllStudents();
        
        return getAllStudents().stream()
                .filter(s -> s.getFullName().toLowerCase().contains(kw)
                        || s.getUserID().toLowerCase().contains(kw)
                        || s.getDepartment().toLowerCase().contains(kw))
                .collect(java.util.stream.Collectors.toList());
    }
}
