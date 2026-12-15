package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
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
// JPA: Vererbung in einer Tabelle, goal_type nennt die Kindklasse
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "goal_type")
public abstract class Goal extends BaseEntity {

    // RELATION: 1:n uni, Aggregation, das Goal kennt seinen Customer, FK customer_id, not null
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @ToString.Exclude
    private Customer customer;


    // --- Business Ctor ---

    protected Goal(Customer customer) {
        this.customer = Guard.notNull(customer, "customer");
    }
}
