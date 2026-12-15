package at.spengergasse.workout.api.dtos;

// API CONTRACT: genau die drei Felder des Vertrags, nie die Entity
public record WorkoutResponse(
    Long id,
    String title,
    boolean done
) {
}
