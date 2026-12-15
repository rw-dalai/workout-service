package at.spengergasse.workout.persistence;

import at.spengergasse.workout.domain.models.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

// VERERBUNG: ein Repository für alle Goals, findAll liefert StreakGoal und DurationGoal
public interface GoalRepository extends JpaRepository<Goal, Long> {
}
