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
@DiscriminatorValue("STREAK")
public class StreakGoal extends Goal {

    // INVARIANT: positiv. JPA: die Spalte bleibt nullable (Single Table)
    private Integer targetDays;


    // --- Business Ctor ---

    public StreakGoal(Customer customer, int targetDays) {
        super(customer);
        this.targetDays = Guard.positive(targetDays, "targetDays");
    }
}
