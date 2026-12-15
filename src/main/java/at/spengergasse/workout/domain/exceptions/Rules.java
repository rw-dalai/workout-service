package at.spengergasse.workout.domain.exceptions;

// RULES: prüft Business Regeln, wirft BusinessException (409)
public final class Rules {

    private Rules() { }

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new BusinessException(message);
        }
    }
}
