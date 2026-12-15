package at.spengergasse.workout.persistence;

import at.spengergasse.workout.domain.models.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

// AGGREGAT: kein ScheduleRepository, die Termine werden über das Workout gespeichert
public interface WorkoutRepository extends JpaRepository<Workout, Long> {
}
