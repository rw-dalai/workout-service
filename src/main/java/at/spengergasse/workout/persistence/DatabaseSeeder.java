package at.spengergasse.workout.persistence;

import at.spengergasse.workout.domain.models.Account;
import at.spengergasse.workout.domain.models.Customer;
import at.spengergasse.workout.domain.models.DurationGoal;
import at.spengergasse.workout.domain.models.Email;
import at.spengergasse.workout.domain.models.PasswordHash;
import at.spengergasse.workout.domain.models.Priority;
import at.spengergasse.workout.domain.models.Role;
import at.spengergasse.workout.domain.models.StreakGoal;
import at.spengergasse.workout.domain.models.TimeSlot;
import at.spengergasse.workout.domain.models.Workout;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

// PROFIL DEV: füllt die leere Datenbank über die Domäne, mit ihren Regeln
@RequiredArgsConstructor
@Component
@Profile("dev")
public class DatabaseSeeder implements CommandLineRunner {

    // SEED: ein BCrypt Hash, beide Accounts teilen ihn
    private static final String PASSWORD_HASH = "$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5BWX2nB1p9ZV3Zf8XoYpQyGsqjv2K";

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final WorkoutRepository workoutRepository;
    private final GoalRepository goalRepository;

    // CLOCK: die Bean kommt aus ClockConfig
    private final Clock clock;

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            return; // schon gefüllt
        }
        Customer ana = seedCustomers();
        seedWorkouts(ana);
        seedGoals(ana);
    }

    // SEED: gibt Ana zurück, ihr gehören alle Workouts und Goals
    private Customer seedCustomers() {
        Customer ana = customerRepository.save(new Customer("Ana", new Email("ana@example.com")));
        Customer sam = customerRepository.save(new Customer("Sam Admin", new Email("sam@example.com")));

        accountRepository.save(new Account(ana, new PasswordHash(PASSWORD_HASH), Role.USER));
        accountRepository.save(new Account(sam, new PasswordHash(PASSWORD_HASH), Role.ADMIN));
        return ana;
    }

    // SEED: genau diese zwei Workouts, das Frontend erwartet sie
    private void seedWorkouts(Customer ana) {
        // CLOCK: Termine relativ zu heute, so veraltet der Seed nicht
        LocalDate today = LocalDate.now(clock);

        Workout pushUps = new Workout(ana, "Push Ups", false);
        pushUps.changePriority(Priority.HIGH);
        pushUps.addSchedule(today, slot("07:00", "07:30"));
        pushUps.addSchedule(today.plusDays(1), slot("07:00", "07:30"));
        // JPA: cascade speichert die Termine mit
        workoutRepository.save(pushUps);

        Workout sleeping = new Workout(ana, "Sleeping", true);
        sleeping.addSchedule(today.minusDays(1), slot("22:00", "23:00"));
        sleeping.addSchedule(today, slot("22:00", "23:00"));
        workoutRepository.save(sleeping);
    }

    private void seedGoals(Customer ana) {
        goalRepository.save(new StreakGoal(ana, 7));
        goalRepository.save(new DurationGoal(ana, 150));
    }

    private static TimeSlot slot(String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end));
    }
}
