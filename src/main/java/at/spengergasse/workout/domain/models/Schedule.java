package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

// LOMBOK
@Getter
@ToString(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// JPA
@Entity
public class Schedule extends BaseEntity {

    // RELATION: 1:n bi, Komposition, Workout und Schedule kennen einander, FK workout_id, not null
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @ToString.Exclude
    private Workout workout;

    private LocalDate date;

    // JPA: Value Object, zwei Spalten in dieser Tabelle
    @Embedded
    private TimeSlot timeSlot;


    // --- Business Ctor ---

    // KOMPOSITION: nur das Workout legt einen Termin an
    Schedule(Workout workout, LocalDate date, TimeSlot timeSlot) {
        this.workout = Guard.notNull(workout, "workout");
        this.date = Guard.notNull(date, "date");
        this.timeSlot = Guard.notNull(timeSlot, "timeSlot");
    }
}
