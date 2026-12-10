package services;

import database.DatabaseHelper;
import dto.ReturnRequestResponse;
import java.util.List;
import java.util.stream.Collectors;

public class ReturnRequestService {

    public static String submitRequest(String rentalId, String studentId, String studentName,
                                        String itemTitle, String condition) {
        return DatabaseHelper.submitReturnRequest(rentalId, studentId, studentName,
                itemTitle, condition);
    }

    public static List<ReturnRequestResponse> getStudentRequests(String studentId) {
        return DatabaseHelper.getReturnRequestsByStudent(studentId).stream()
                .map(ReturnRequestResponse::new)
                .collect(Collectors.toList());
    }
}
