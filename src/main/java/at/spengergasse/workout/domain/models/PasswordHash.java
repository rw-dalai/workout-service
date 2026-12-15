package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;

// INVARIANT: ein BCrypt Hash, nie das Passwort selbst
public record PasswordHash(String value) {

    public PasswordHash {
        value = Guard.hasText(value, "passwordHash");
    }
}
