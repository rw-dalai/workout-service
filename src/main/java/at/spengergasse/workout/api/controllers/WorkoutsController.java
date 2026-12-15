package at.spengergasse.workout.api.controllers;

import at.spengergasse.workout.api.dtos.CreateWorkoutRequest;
import at.spengergasse.workout.api.dtos.UpdateWorkoutRequest;
import at.spengergasse.workout.api.dtos.WorkoutResponse;
import at.spengergasse.workout.api.mappers.WorkoutMapper;
import at.spengergasse.workout.domain.models.Workout;
import at.spengergasse.workout.persistence.CustomerRepository;
import at.spengergasse.workout.persistence.WorkoutRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/workouts")
public class WorkoutsController {

    // SERVICE: noch keiner, der Controller spricht direkt mit dem Repository
    private final WorkoutRepository workoutRepository;
    private final CustomerRepository customerRepository;

    // GET /api/workouts
    // 200 OK -> List<WorkoutResponse>
    @GetMapping
    public ResponseEntity<List<WorkoutResponse>> getAllWorkouts() {

        // fetch
        List<Workout> workouts = workoutRepository.findAll();

        return ResponseEntity.ok(workouts
            .stream()
            .map(WorkoutMapper::toResponse)
            .toList()); // map to 200
    }

    // GET /api/workouts/{id}
    // 200 OK -> WorkoutResponse
    // 404 NOT FOUND -> ProblemDetail
    @GetMapping("/{id}")
    public ResponseEntity<?> getOneWorkout(@PathVariable Long id) {

        // fetch
        return workoutRepository.findById(id)
            .map(workout -> ResponseEntity.ok(WorkoutMapper.toResponse(workout))) // map to 200
            .orElseGet(() -> problem(HttpStatus.NOT_FOUND, "Workout " + id + " not found")); // map to 404
    }

    // POST /api/workouts
    // 201 CREATED + Location -> WorkoutResponse
    // 400 BAD REQUEST -> ProblemDetail
    // 404 NOT FOUND -> ProblemDetail
    // 409 CONFLICT -> ProblemDetail
    @PostMapping
    public ResponseEntity<?> createWorkout(@Valid @RequestBody CreateWorkoutRequest request) {

        // fetch
        return customerRepository.findById(request.customerId())
            .map(customer -> {
                try {
                    Workout workout = WorkoutMapper.toEntity(request, customer);
                    Workout saved = workoutRepository.save(workout);

                    return ResponseEntity
                        .created(URI.create("/api/workouts/" + saved.getId()))
                        .body(WorkoutMapper.toResponse(saved)); // map to 201

                } catch (IllegalArgumentException exception) {
                    return problem(HttpStatus.BAD_REQUEST, exception.getMessage()); // map to 400

                } catch (DataIntegrityViolationException exception) {
                    return problem(HttpStatus.CONFLICT, "A workout with this title already exists"); // map to 409
                }
            })
            .orElseGet(() -> problem(HttpStatus.NOT_FOUND, "Customer " + request.customerId() + " not found")); // map to 404
    }

    // PUT /api/workouts/{id}
    // 200 OK -> WorkoutResponse
    // 400 BAD REQUEST -> ProblemDetail
    // 404 NOT FOUND -> ProblemDetail
    // 409 CONFLICT -> ProblemDetail
    @PutMapping("/{id}")
    public ResponseEntity<?> updateWorkout(@PathVariable Long id, @Valid @RequestBody UpdateWorkoutRequest request) {

        // fetch
        return workoutRepository.findById(id)
            .map(workout -> {
                try {
                    workout.rename(request.title());
                    workout.markDone(request.done());

                    // TRANSAKTION: noch keine, save öffnet sie, beim Commit schreibt Hibernate das Update (Dirty Checking)
                    Workout saved = workoutRepository.save(workout);

                    return ResponseEntity.ok(WorkoutMapper.toResponse(saved)); // map to 200

                } catch (IllegalArgumentException exception) {
                    return problem(HttpStatus.BAD_REQUEST, exception.getMessage()); // map to 400

                } catch (DataIntegrityViolationException exception) {
                    return problem(HttpStatus.CONFLICT, "A workout with this title already exists"); // map to 409
                }
            })
            .orElseGet(() -> problem(HttpStatus.NOT_FOUND, "Workout " + id + " not found")); // map to 404
    }

    // DELETE /api/workouts/{id}
    // 204 NO CONTENT
    // 404 NOT FOUND -> ProblemDetail
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWorkout(@PathVariable Long id) {

        // fetch
        return workoutRepository.findById(id)
            .map(workout -> {
                // JPA: die Termine gehen mit (cascade)
                workoutRepository.delete(workout);

                return ResponseEntity.noContent().build(); // map to 204
            })
            .orElseGet(() -> problem(HttpStatus.NOT_FOUND, "Workout " + id + " not found")); // map to 404
    }

    // DELETE /api/workouts
    // 204 NO CONTENT
    @DeleteMapping
    public ResponseEntity<Void> deleteAllWorkouts() {

        // JPA: lädt jedes Workout und löscht es samt Terminen (cascade)
        workoutRepository.deleteAll();

        return ResponseEntity.noContent().build(); // map to 204
    }


    // RFC 9457 Problem Details, generisch <T>: passt in .orElseGet(...) neben ResponseEntity.ok(...)
    private static <T> ResponseEntity<T> problem(HttpStatus status, String detail) {
        return ResponseEntity.of(ProblemDetail.forStatusAndDetail(status, detail)).build();
    }
}
