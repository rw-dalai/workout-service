package at.spengergasse.workout.domain.models;

import at.spengergasse.workout.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

// SUT_ShouldXXX_WhenXXX

// SUT = What will be tested
// Should = What is expected to happen
// When = Under which condition

public class WorkoutTest {

    @Test
    public void addSchedule_ShouldThrowBusinessException_WhenSchedulesOverlap() {

        // Given (setup)
        var customer = new Customer("Ana", new Email("ana@example.com"));
        var workout = new Workout(customer, "Push Ups", false);
        var date = LocalDate.of(2026, 12, 14);
        workout.addSchedule(date, new TimeSlot(LocalTime.of(18, 0), LocalTime.of(19, 0)));

        // When, Then
        assertThrows(BusinessException.class,
            () -> workout.addSchedule(date, new TimeSlot(LocalTime.of(18, 30), LocalTime.of(19, 30))));
    }

    @Test
    public void addSchedule_ShouldAddSchedule_WhenSchedulesTouch() {

        // Given (setup)
        var customer = new Customer("Ana", new Email("ana@example.com"));
        var workout = new Workout(customer, "Push Ups", false);
        var date = LocalDate.of(2026, 12, 14);
        workout.addSchedule(date, new TimeSlot(LocalTime.of(18, 0), LocalTime.of(19, 0)));

        // When (SUT)
        workout.addSchedule(date, new TimeSlot(LocalTime.of(19, 0), LocalTime.of(20, 0)));
        workout.addSchedule(date, new TimeSlot(LocalTime.of(17, 0), LocalTime.of(18, 0)));

        // Then (assertions)
        assertEquals(3, workout.getSchedules().size());
    }
}
