package at.spengergasse.workout.api.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// VALIDATION: Pflichtfeld als Text mit @NotBlank, alles andere als Wrapper Typ mit @NotNull
public record UpdateWorkoutRequest(@NotBlank String title, @NotNull Boolean done) {
}
