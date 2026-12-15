package at.spengergasse.workout.api.dtos;

import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

// VALIDATION: @Valid im Controller prüft @NotBlank, die Mindestlänge 3 prüft der Guard
public record CreateWorkoutRequest(@NotBlank String title, Long customerId) {

    // LOGIN: noch keiner, fehlt die customerId, gilt der erste Customer aus dem Seed
    public CreateWorkoutRequest {
        customerId = Objects.requireNonNullElse(customerId, 1L);
    }
}
