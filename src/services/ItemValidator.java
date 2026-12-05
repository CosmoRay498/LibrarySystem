package services;
import java.util.regex.Pattern;

public class ItemValidator {
    private static final Pattern ISBN_PATTERN = 
        Pattern.compile("^(\\d[- ]?){10,17}$");

    public static ValidationResult validateId(String id) {
        if (id == null || id.isBlank())
            return new ValidationResult(false, "Item ID cannot be empty.");
        return new ValidationResult(true, "");
    }

    public static ValidationResult validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank())
            return new ValidationResult(false, fieldName + " cannot be empty.");
        return new ValidationResult(true, "");
    }

    public static ValidationResult validateIsbn(String isbn) {
        if (isbn == null || isbn.isBlank())
            return new ValidationResult(true, ""); // Optional field
        if (!ISBN_PATTERN.matcher(isbn.trim()).matches())
            return new ValidationResult(false, "Invalid ISBN/ISSN format.");
        return new ValidationResult(true, "");
    }

    public static class ValidationResult {
        public final boolean valid;
        public final String message;
        public ValidationResult(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }
    }
}