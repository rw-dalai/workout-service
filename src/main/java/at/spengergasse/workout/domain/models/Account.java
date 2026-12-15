package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.Guard;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToOne;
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
public class Account extends BaseEntity {

    // RELATION: 1:1 uni, Aggregation, der Account kennt seinen Customer, FK customer_id, not null, unique
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @ToString.Exclude
    private Customer customer;

    @ToString.Exclude
    private PasswordHash passwordHash;

    // JPA: Enum als Name gespeichert
    @Enumerated(EnumType.STRING)
    private Role role;


    // --- Business Ctor ---

    public Account(Customer customer, PasswordHash passwordHash, Role role) {
        this.customer = Guard.notNull(customer, "customer");
        this.passwordHash = Guard.notNull(passwordHash, "passwordHash");
        this.role = Guard.notNull(role, "role");
    }
}
