package at.spengergasse.workout.persistence;

import at.spengergasse.workout.AuditConfig;
import at.spengergasse.workout.ClockConfig;
import at.spengergasse.workout.domain.models.Account;
import at.spengergasse.workout.domain.models.Customer;
import at.spengergasse.workout.domain.models.Email;
import at.spengergasse.workout.domain.models.Goal;
import at.spengergasse.workout.domain.models.PasswordHash;
import at.spengergasse.workout.domain.models.Role;
import at.spengergasse.workout.domain.models.StreakGoal;
import at.spengergasse.workout.domain.models.TimeSlot;
import at.spengergasse.workout.domain.models.Workout;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

// SUT_ShouldXXX_WhenXXX

// SUT = What will be tested
// Should = What is expected to happen
// When = Under which condition

// AUDIT: @DataJpaTest lädt die zwei Configs nicht von selbst, ohne sie bleiben die Audit Felder leer
@DataJpaTest
@Import({AuditConfig.class, ClockConfig.class})
public class WorkoutRepositoryTest {

    @Autowired private CustomerRepository customerRepository;
    @Autowired private AccountRepository accountRepository;
    @Autowired private WorkoutRepository workoutRepository;
    @Autowired private GoalRepository goalRepository;
    @Autowired private TestEntityManager entityManager;

    // Famous Save and Retrieve Test: prüft das Mapping Entity -> DB und DB -> Entity für den ganzen Graphen
    @Test
    public void findById_ShouldReturnWholeGraph_WhenGraphIsSaved() {

        // Given (setup)
        var customer = customerRepository.save(createCustomer());
        // RELATION: 1:1 uni, Aggregation, der Account kennt seinen Customer, gesetzt im Konstruktor
        var account = accountRepository.save(new Account(customer, new PasswordHash("$2a$10$hash"), Role.USER));

        // RELATION: 1:n uni, Aggregation, das Workout kennt seinen Customer, gesetzt im Konstruktor
        var workout = createWorkout(customer, "Push Ups");
        // RELATION: 1:n bi, Komposition, Workout und Schedule kennen einander, addSchedule setzt beide Seiten
        workout.addSchedule(LocalDate.of(2026, 12, 14), new TimeSlot(LocalTime.of(18, 0), LocalTime.of(19, 0)));
        workoutRepository.save(workout); // Entity -> DB

        // RELATION: 1:n uni, Aggregation, das Goal kennt seinen Customer, Vererbung in einer Tabelle
        var goal = goalRepository.save(new StreakGoal(customer, 7));
        entityManager.clear(); // leert den Cache

        // When (SUT)
        Workout loadedWorkout = workoutRepository.findById(workout.getId()).orElseThrow(); // DB -> Entity
        Account loadedAccount = accountRepository.findById(account.getId()).orElseThrow();
        Goal loadedGoal = goalRepository.findById(goal.getId()).orElseThrow();

        // Then (assertions)
        assertEquals(1, loadedWorkout.getSchedules().size());
        assertEquals(Role.USER, loadedAccount.getRole());
        assertInstanceOf(StreakGoal.class, loadedGoal);
    }

    @Test
    public void save_ShouldFail_WhenEmailAlreadyExists() {

        // Given (setup)
        customerRepository.save(createCustomer());

        // When, Then
        assertThrows(DataIntegrityViolationException.class,
            () -> customerRepository.saveAndFlush(new Customer("Ana", new Email("Ana@Example.COM"))));
    }

    @Test
    public void save_ShouldFail_WhenTitleExistsForSameCustomer() {

        // Given (setup)
        var customer = customerRepository.save(createCustomer());
        workoutRepository.save(createWorkout(customer, "Push Ups"));

        // When, Then
        assertThrows(DataIntegrityViolationException.class,
            () -> workoutRepository.saveAndFlush(createWorkout(customer, "Push Ups")));
    }

    @Test
    public void save_ShouldSucceed_WhenSameTitleForOtherCustomer() {

        // Given (setup)
        var ana = customerRepository.save(createCustomer());
        var berta = customerRepository.save(new Customer("Berta", new Email("berta@example.com")));
        workoutRepository.save(createWorkout(ana, "Push Ups"));

        // When (SUT)
        Workout saved = workoutRepository.saveAndFlush(createWorkout(berta, "Push Ups"));

        // Then (assertions)
        assertNotNull(saved.getId());
    }


    // --- Private Setup Helpers ---

    private static Customer createCustomer() {
        return new Customer("Ana", new Email("ana@example.com"));
    }

    private static Workout createWorkout(Customer customer, String title) {
        return new Workout(customer, title, false);
    }
}
