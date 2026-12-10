package services;

import database.DatabaseHelper;
import dto.BorrowRequestResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class BorrowRequestService {

    public static String submitRequest(String studentId, String studentName, String itemId,
                                        String itemTitle, LocalDate pickupDate, int durationDays) {
        return DatabaseHelper.submitBorrowRequest(studentId, studentName, itemId,
                itemTitle, pickupDate, durationDays);
    }

    public static List<BorrowRequestResponse> getStudentRequests(String studentId) {
        return DatabaseHelper.getBorrowRequestsByStudent(studentId).stream()
                .map(BorrowRequestResponse::new)
                .collect(Collectors.toList());
    }
}
