package at.spengergasse.workout.domain.exceptions;

import java.util.regex.Pattern;

// GUARD: prüft Argumente, wirft IllegalArgumentException (400)
public final class Guard {

    // REGEX: absichtlich einfach, etwas@etwas.etwas
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Guard() { }

    // --- Common Guards ---

    public static <T> T notNull(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " cannot be null");
        }
        return value;
    }

    public static String hasText(String value, String field) {
        // check
        notNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        // normalize
        return value.strip();
    }

    public static String minLength(String value, int min, String field) {
        // normalize
        String text = hasText(value, field);
        // check
        if (text.length() < min) {
            throw new IllegalArgumentException(
                field + " must have at least " + min + " characters, but was " + text);
        }
        return text;
    }

    public static int positive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive, but was " + value);
        }
        return value;
    }

    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    // --- Domain Guards ---

    public static String email(String value, String field) {
        // normalize
        String email = hasText(value, field).toLowerCase();
        // check
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException(
                field + " must be a valid email address, but was " + email);
        }
        return email;
    }
}
