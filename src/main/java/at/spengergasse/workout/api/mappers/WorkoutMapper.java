package at.spengergasse.workout.api.mappers;

import at.spengergasse.workout.api.dtos.CreateWorkoutRequest;
import at.spengergasse.workout.api.dtos.WorkoutResponse;
import at.spengergasse.workout.domain.models.Customer;
import at.spengergasse.workout.domain.models.Workout;

// API CONTRACT: übersetzt zwischen Entity und DTO
public final class WorkoutMapper {

    private WorkoutMapper() { }

    // Entity -> Response
    public static WorkoutResponse toResponse(Workout workout) {
        return new WorkoutResponse(
            workout.getId(),
            workout.getTitle(),
            workout.isDone()
        );
    }

    // Request -> Entity: der Konstruktor prüft Customer und Titel über den Guard
    public static Workout toEntity(CreateWorkoutRequest request, Customer customer) {
        return new Workout(customer, request.title(), false);
    }
}
