package at.spengergasse.workout.persistence;

import at.spengergasse.workout.AuditConfig;
import at.spengergasse.workout.ClockConfig;
import at.spengergasse.workout.domain.models.Customer;
import at.spengergasse.workout.domain.models.Email;
import at.spengergasse.workout.domain.models.Workout;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.convention.TestBean;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

// SUT_ShouldXXX_WhenXXX

// SUT = What will be tested
// Should = What is expected to happen
// When = Under which condition

// AUDIT: @DataJpaTest lädt die zwei Configs nicht von selbst, ohne sie bleiben die Audit Felder leer
@DataJpaTest
@Import({AuditConfig.class, ClockConfig.class})
public class AuditFieldsTest {

    private static final Instant NOW = Instant.parse("2026-12-14T10:00:00Z");

    // CLOCK: ersetzt die Bean aus ClockConfig, die Methode clock() unten liefert die feste Uhr
    @TestBean private Clock clock;

    @Autowired private CustomerRepository customerRepository;
    @Autowired private WorkoutRepository workoutRepository;

    @Test
    public void save_ShouldSetAuditFieldsFromClock_WhenWorkoutIsSaved() {

        // Given (setup)
        var customer = customerRepository.save(new Customer("Ana", new Email("ana@example.com")));
        var workout = new Workout(customer, "Push Ups", false);

        // When (SUT)
        Workout saved = workoutRepository.save(workout);

        // Then (assertions)
        assertEquals(NOW, saved.getCreatedAt());
        assertEquals(NOW, saved.getUpdatedAt());
    }

    // --- Private Setup Helpers ---

    static Clock clock() {
        return Clock.fixed(NOW, ZoneOffset.UTC);
    }
}
