package at.spengergasse.workout.domain.models;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Objects;

// LOMBOK
@Getter
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)

// JPA: keine eigene Tabelle, jede Kindklasse erbt Id, Audit Felder und Gleichheit
@MappedSuperclass
// AUDIT: der Listener von Spring Data füllt die Felder vor Insert und Update
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    // --- Id ---

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-increment
    private Long id;


    // --- Audit ---

    // AUDIT: Spring Data setzt beide Zeitpunkte aus der Clock, siehe AuditConfig
    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;


    // --- Equality ---

    // --- ide generated, dazu isTransient: ohne Id ist ein Objekt nur sich selbst gleich ---
    // EQUALITY: im HashSet nach dem Speichern verloren, Entity ungleich Proxy
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return !isTransient() && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    // JPA: transient, noch nie gespeichert
    private boolean isTransient() {
        return id == null;
    }

    // --- bullet proof: nach Vlad Mihalcea, gleich über Id und Klasse, fester Hash je Klasse ---
    // @Override
    // public boolean equals(Object o) {
    //     if (this == o) return true;
    //     if (!getClass().isInstance(o)) return false;
    //     BaseEntity that = (BaseEntity) o;
    //     return !isTransient() && id.equals(that.getId());
    // }
    //
    // @Override
    // public int hashCode() {
    //     return getClass().hashCode();
    // }
}
