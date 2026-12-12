package database;

import models.Admin;
import models.BorrowRequest;
import models.Rental;
import models.ReturnRequest;
import models.Student;
import models.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class DatabaseHelper {
    /** Forces account repository initialization during web application startup. */
    public static void initializeAccountStorage() {
        // The static initializer loads the account file before this method is entered.
    }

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

    // Load the shared account repository once when the application starts.
    static {
        try {
            for (User user : AccountStore.loadUsers()) {
                usersByID.put(user.getUserID(), user);
                usersByEmail.put(user.getEmail().toLowerCase(java.util.Locale.ROOT), user);
            }
            System.out.println("[AccountStore] Loaded " + usersByID.size() + " saved accounts.");
        } catch (java.io.IOException e) {
            throw new ExceptionInInitializerError("Unable to load saved accounts: " + e.getMessage());
        }
    }

    public static synchronized boolean saveUser(User user) {
        if (user == null || user.getUserID() == null || user.getEmail() == null) return false;
        String emailKey = user.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (usersByID.containsKey(user.getUserID()) || usersByEmail.containsKey(emailKey)) return false;

        usersByID.put(user.getUserID(), user);
        usersByEmail.put(emailKey, user);
        try {
            persistUsers();
            return true;
        } catch (java.io.IOException e) {
            usersByID.remove(user.getUserID());
            usersByEmail.remove(emailKey);
            System.err.println("[AccountStore] Account save failed: " + e.getMessage());
            return false;
        }
    }

    public static synchronized User findUserByID(String userID) {
        return usersByID.get(userID);
    }

    public static synchronized User findUserByEmail(String email) {
        return email == null ? null : usersByEmail.get(email.trim().toLowerCase(java.util.Locale.ROOT));
    }

    public static synchronized boolean userIDExists(String userID) {
        return usersByID.containsKey(userID);
    }

    public static synchronized boolean emailExists(String email) {
        return email != null && usersByEmail.containsKey(email.trim().toLowerCase(java.util.Locale.ROOT));
    }

    public static synchronized boolean updateAccountStatus(String userID, String status) {
        User user = usersByID.get(userID);
        if (user == null || status == null) return false;
        String previous = user.getAccountStatus();
        user.setAccountStatus(status);
        try {
            persistUsers();
            return true;
        } catch (java.io.IOException e) {
            user.setAccountStatus(previous);
            System.err.println("[AccountStore] Status update failed: " + e.getMessage());
            return false;
        }
    }

    private static void persistUsers() throws java.io.IOException {
        AccountStore.saveUsers(new java.util.ArrayList<>(usersByID.values()));
    }

    public static synchronized void clearAll() {
        usersByID.clear();
        usersByEmail.clear();
        try {
            persistUsers();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Unable to clear saved accounts.", e);
        }
    }

        // =====================================================
    // === ADMIN PROFILE — MISSING METHODS (ADD THESE) ===
    // =====================================================

    public static synchronized boolean updateUserInfo(String userId, String newFullName, String newEmail) {
        User user = findUserByID(userId);
        if (user == null) {
            return false;
        }

        String normalizedEmail = newEmail == null ? "" : newEmail.trim().toLowerCase(java.util.Locale.ROOT);
        User emailOwner = usersByEmail.get(normalizedEmail);
        if (normalizedEmail.isEmpty() || (emailOwner != null && !emailOwner.getUserID().equals(userId))) {
            return false;
        }
        String oldEmail = user.getEmail();
        if (!normalizedEmail.equals(oldEmail.toLowerCase(java.util.Locale.ROOT))) {
            usersByEmail.remove(oldEmail.toLowerCase(java.util.Locale.ROOT));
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
        usersByEmail.put(normalizedEmail, updatedUser);
        try {
            persistUsers();
            return true;
        } catch (java.io.IOException e) {
            usersByID.put(userId, user);
            usersByEmail.remove(normalizedEmail);
            usersByEmail.put(oldEmail.toLowerCase(java.util.Locale.ROOT), user);
            System.err.println("[AccountStore] Profile update failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update user's password hash
     */
    public static synchronized boolean updateUserPassword(String userId, String newPasswordHash) {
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
        usersByEmail.put(updatedUser.getEmail().toLowerCase(java.util.Locale.ROOT), updatedUser);
        try {
            persistUsers();
            return true;
        } catch (java.io.IOException e) {
            usersByID.put(userId, user);
            usersByEmail.put(user.getEmail().toLowerCase(java.util.Locale.ROOT), user);
            System.err.println("[AccountStore] Password update failed: " + e.getMessage());
            return false;
        }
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

        // === BORROW & RETURN REQUEST STORES ===
    private static final List<BorrowRequest> allBorrowRequests = new ArrayList<>();
    private static final List<ReturnRequest> allReturnRequests = new ArrayList<>();
    private static int borrowRequestCounter = 1000;
    private static int returnRequestCounter = 5000;

    // === BORROW REQUEST METHODS ===
    public static String submitBorrowRequest(String studentId, String studentName,
                                              String itemId, String itemTitle,
                                              LocalDate pickupDate, int durationDays) {
        // Validation 1: Active rental limit
        long activeRentals = getRentalsByStudentId(studentId).stream()
                .filter(r -> "Active".equals(r.getStatus()))
                .count();
        if (activeRentals >= 5) {
            return "❌ Limit Reached — You may only have 5 active rentals at a time.";
        }

        // Validation 2: Pending request limit
        long pendingReqs = allBorrowRequests.stream()
                .filter(r -> studentId.equals(r.getStudentId())
                        && "Pending".equals(r.getStatus()))
                .count();
        if (pendingReqs >= 2) {
            return "❌ Pending Requests — You already have 2 pending borrow requests.";
        }

        // Validation 3: Pickup date not in past
        if (pickupDate.isBefore(LocalDate.now())) {
            return "❌ Invalid Date — Pickup date cannot be in the past.";
        }

        // Validation 4: Duration limits
        if (durationDays < 1 || durationDays > 30) {
            return "❌ Invalid Duration — Must be between 1 and 30 days.";
        }

        // Create request
        String reqId = "BRQ-" + (++borrowRequestCounter);
        BorrowRequest req = new BorrowRequest(reqId, studentId, studentName,
                itemId, itemTitle, pickupDate, durationDays);
        allBorrowRequests.add(req);
        return "✅ Request Submitted! Request ID: " + reqId;
    }

    public static List<BorrowRequest> getBorrowRequestsByStudent(String studentId) {
        return allBorrowRequests.stream()
                .filter(r -> studentId.equals(r.getStudentId()))
                .sorted((a, b) -> b.getRequestDate().compareTo(a.getRequestDate()))
                .collect(Collectors.toList());
    }

    public static List<BorrowRequest> getAllBorrowRequests() {
        return new ArrayList<>(allBorrowRequests);
    }

    public static boolean approveBorrowRequest(String requestId, String notes) {
        for (BorrowRequest req : allBorrowRequests) {
            if (requestId.equals(req.getRequestId()) && "Pending".equals(req.getStatus())) {
                req.approve(notes);
                // Auto-create rental record on approval
                LocalDate due = req.getExpectedPickupDate().plusDays(req.getDurationDays());
                Rental newRental = new Rental(
                        "R-" + System.currentTimeMillis(),
                        req.getStudentId(),
                        req.getStudentName(),
                        req.getItemId(),
                        req.getItemTitle(),
                        req.getExpectedPickupDate(),
                        due
                );
                allRentals.add(newRental);
                return true;
            }
        }
        return false;
    }

    public static boolean rejectBorrowRequest(String requestId, String reason) {
        for (BorrowRequest req : allBorrowRequests) {
            if (requestId.equals(req.getRequestId()) && "Pending".equals(req.getStatus())) {
                req.reject(reason);
                return true;
            }
        }
        return false;
    }

    // === RETURN REQUEST METHODS ===
    public static String submitReturnRequest(String rentalId, String studentId, String studentName,
                                              String itemTitle, String condition) {
        // Check if rental exists and is active
        Rental rental = allRentals.stream()
                .filter(r -> rentalId.equals(r.getRentalId()) && "Active".equals(r.getStatus()))
                .findFirst()
                .orElse(null);
        if (rental == null) {
            return "❌ Not Found — No active rental matches this record.";
        }

        // Check for existing pending return request
        boolean exists = allReturnRequests.stream()
                .anyMatch(r -> rentalId.equals(r.getRentalId())
                        && "Pending".equals(r.getStatus()));
        if (exists) {
            return "❌ Pending — A return request for this item is already pending.";
        }

        String reqId = "RRQ-" + (++returnRequestCounter);
        ReturnRequest req = new ReturnRequest(reqId, rentalId, studentId, studentName,
                itemTitle, condition);
        allReturnRequests.add(req);
        return "✅ Return Request Submitted! Request ID: " + reqId;
    }

    public static List<ReturnRequest> getReturnRequestsByStudent(String studentId) {
        return allReturnRequests.stream()
                .filter(r -> studentId.equals(r.getStudentId()))
                .sorted((a, b) -> b.getRequestDate().compareTo(a.getRequestDate()))
                .collect(Collectors.toList());
    }

    public static List<ReturnRequest> getAllReturnRequests() {
        return new ArrayList<>(allReturnRequests);
    }

    public static boolean approveReturnRequest(String requestId, String notes) {
        for (ReturnRequest req : allReturnRequests) {
            if (requestId.equals(req.getRequestId()) && "Pending".equals(req.getStatus())) {
                req.approve(notes);
                // Mark rental as returned
                markRentalAsReturned(req.getRentalId());
                return true;
            }
        }
        return false;
    }

    public static boolean rejectReturnRequest(String requestId, String reason) {
        for (ReturnRequest req : allReturnRequests) {
            if (requestId.equals(req.getRequestId()) && "Pending".equals(req.getStatus())) {
                req.reject(reason);
                return true;
            }
        }
        return false;
    }

}
