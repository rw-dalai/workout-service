package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;

// INVARIANT: gültige Adresse, klein geschrieben
public record Email(String value) {

    public Email {
        value = Guard.email(value, "email");
    }
}
