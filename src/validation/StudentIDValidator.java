package validation;

import java.util.regex.Pattern;

public class StudentIDValidator {
    private static final String STUDENT_ID_PREFIX = "02000";
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^02000\\d{6}$");
    private static final int TOTAL_LENGTH = 11;

    public static boolean isValid(String studentId) {
        if (studentId == null || studentId.length() != TOTAL_LENGTH) {
            return false;
        }
        return STUDENT_ID_PATTERN.matcher(studentId).matches();
    }

    public static String getPrefix() {
        return STUDENT_ID_PREFIX;
    }

    public static String formatDisplay(String studentId) {
        if (!isValid(studentId)) return studentId;
        return studentId.substring(0, 5) + "-" + studentId.substring(5);
    }

    public static String generateNewId(int sequenceNumber) {
        if (sequenceNumber < 0 || sequenceNumber > 999999) {
            throw new IllegalArgumentException("Sequence number must be between 000000 and 999999");
        }
        return String.format("02000%06d", sequenceNumber);
    }
}
