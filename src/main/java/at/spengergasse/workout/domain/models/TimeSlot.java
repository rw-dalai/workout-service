package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;
import jakarta.persistence.Embeddable;

import java.time.Duration;
import java.time.LocalTime;

// JPA: Value Object, end allein wäre in SQL reserviert
@Embeddable
public record TimeSlot(LocalTime startTime, LocalTime endTime) {

    public TimeSlot {
        Guard.notNull(startTime, "startTime");
        Guard.notNull(endTime, "endTime");
        Guard.isTrue(startTime.isBefore(endTime),
            "startTime must be before endTime, but was " + startTime + " and " + endTime);
    }


    // --- Queries ---

    public Duration duration() {
        return Duration.between(startTime, endTime);
    }

    // RULE: nur berühren ist keine Überlappung
    public boolean overlaps(TimeSlot other) {
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }
}
