package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

// LOMBOK
@Getter
@ToString(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// JPA
@Entity
@DiscriminatorValue("DURATION")
public class DurationGoal extends Goal {

    // INVARIANT: positiv. JPA: die Spalte bleibt nullable (Single Table)
    private Integer targetMinutesPerWeek;


    // --- Business Ctor ---

    public DurationGoal(Customer customer, int targetMinutesPerWeek) {
        super(customer);
        this.targetMinutesPerWeek = Guard.positive(targetMinutesPerWeek, "targetMinutesPerWeek");
    }
}
