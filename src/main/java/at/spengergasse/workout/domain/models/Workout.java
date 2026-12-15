package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;
import at.spengergasse.workout.domain.exceptions.Rules;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// LOMBOK
@Getter
@ToString(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// JPA
@Entity
// JPA: ein Titel nur einmal je Customer
@Table(uniqueConstraints = @UniqueConstraint(
    name = "uk_workout_customer_title",
    columnNames = {"customer_id", "title"}))
public class Workout extends BaseEntity {

    // RELATION: 1:n uni, Aggregation, das Workout kennt seinen Customer, FK customer_id, not null
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @ToString.Exclude
    private Customer customer;

    // INVARIANT: mindestens 3 Zeichen
    private String title;

    // TODO: done wandert zum Termin, das Frontend liest es noch am Workout
    private boolean done;

    // JPA: Enum als Name gespeichert
    @Enumerated(EnumType.STRING)
    private Priority priority;

    // RELATION: 1:n bi, Komposition, Workout und Schedule kennen einander, der FK workout_id liegt in Schedule
    @OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private final List<Schedule> schedules = new ArrayList<>();


    // --- Business Ctor ---

    public Workout(Customer customer, String title, boolean done) {
        this.customer = Guard.notNull(customer, "customer");
        this.title = Guard.minLength(title, 3, "title");
        this.done = done;
        this.priority = Priority.MEDIUM;
    }


    // --- Business Methods ---

    public void rename(String title) {
        this.title = Guard.minLength(title, 3, "title");
    }

    public void markDone(boolean done) {
        this.done = done;
    }

    public void changePriority(Priority priority) {
        this.priority = Guard.notNull(priority, "priority");
    }

    // KOMPOSITION: legt den Termin an, setzt beide Seiten
    public Schedule addSchedule(LocalDate date, TimeSlot timeSlot) {
        Schedule schedule = new Schedule(this, date, timeSlot);

        // RULE: keine überlappenden Termine am selben Tag
        boolean overlaps = schedules.stream().anyMatch(existing ->
            existing.getDate().equals(date) && existing.getTimeSlot().overlaps(timeSlot));
        Rules.require(!overlaps, "Schedule overlaps with an existing schedule");

        schedules.add(schedule);
        return schedule;
    }


    // --- Queries ---

    // LOMBOK: eigener Getter, die Liste ist nur lesbar
    public List<Schedule> getSchedules() {
        return Collections.unmodifiableList(schedules);
    }
}
