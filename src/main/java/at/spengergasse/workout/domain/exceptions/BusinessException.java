package at.spengergasse.workout.domain.exceptions;

// BUSINESS EXCEPTION: der Zustand erlaubt die Aktion nicht
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
