package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
// JPA: eine Email nur einmal
@Table(uniqueConstraints = @UniqueConstraint(
    name = "uk_customer_email", columnNames = "email"))
public class Customer extends BaseEntity {

    private String name;

    // ALTERNATIVE: @Column(unique = true)
    private Email email;


    // --- Business Ctor ---

    public Customer(String name, Email email) {
        this.name = Guard.hasText(name, "name");
        this.email = Guard.notNull(email, "email");
    }
}
