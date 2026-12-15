package at.spengergasse.workout.api.controllers;

import at.spengergasse.workout.api.dtos.CreateWorkoutRequest;
import at.spengergasse.workout.api.dtos.WorkoutResponse;
import at.spengergasse.workout.persistence.WorkoutRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

// SUT_ShouldXXX_WhenXXX

// SUT = What will be tested
// Should = What is expected to happen
// When = Under which condition

// TESTING: die ganze App startet auf einem zufälligen Port im Profil dev, der DatabaseSeeder füllt die Datenbank
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
public class WorkoutsControllerTest {

    @LocalServerPort int port;

    @Autowired private WorkoutRepository workoutRepository;

    @BeforeEach
    public void setup() {

        RestAssured.port = port;
    }


    @Test
    public void getAllWorkouts_ShouldReturn200WithList_WhenDatabaseIsSeeded() {

        // When (Http call)
        var response =
            given()
            .when()
                .get("/api/workouts")
            .then()
                .log().all()
                .statusCode(200)
                .extract();

        // Then: Response (was der Client sieht, der API Contract)
        List<WorkoutResponse> body = response.jsonPath().getList(".", WorkoutResponse.class);
        assertTrue(body.size() >= 2);
    }


    @Test
    public void createWorkout_ShouldReturn201WithLocation_WhenRequestIsValid() {

        // Given (setup)
        var request = createWorkoutRequest("Leg Day", 1L);

        // When (Http call)
        var response =
            given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(request)
            .when()
                .post("/api/workouts")
            .then()
                .log().all()
                .statusCode(201)
                .extract();

        // Then: Response (was der Client sieht, der API Contract)
        WorkoutResponse body = response.as(WorkoutResponse.class);
        assertNotNull(body.id());
        assertEquals("/api/workouts/" + body.id(), response.header("Location"));

        // Then: Datenbank (Seiteneffekt, was wirklich passiert ist)
        assertTrue(workoutRepository.existsById(body.id()));
    }


    // --- Private Setup Helpers ---

    private static CreateWorkoutRequest createWorkoutRequest(String title, Long customerId) {
        return new CreateWorkoutRequest(title, customerId);
    }
}
