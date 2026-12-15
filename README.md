# workout-service

Das Backend der Workout App: Spring Boot, H2 im Speicher, Port 8080.

## Zwei Arten zu starten

| | Profil `dev` | ohne Profil (wie in Produktion) |
|---|---|---|
| Datenbank | gefüllt vom `DatabaseSeeder` | leer |
| H2 Konsole | `http://localhost:8080/h2-console` | aus |
| Log | SQL und jeder Request | nur Start und Fehler |
| Fehlerantwort | nennt den Grund einer vergessenen Exception | nennt nie einen Grund |

Was `dev` einschaltet, steht in `src/main/resources/application-dev.yaml`.

## Starten

| Womit | Profil `dev` | ohne Profil |
|---|---|---|
| Gradle | `./gradlew bootRun` | `./gradlew bootRun --args='--spring.profiles.active=prod'` |
| Jar | `java -jar build/libs/workout-service-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev` | `java -jar build/libs/workout-service-0.0.1-SNAPSHOT.jar` |
| IntelliJ | Run Configuration von `WorkoutServiceApplication`, Feld „Active profiles": `dev` | dasselbe Feld leer lassen |

- **Gradle:** `bootRun` setzt `dev` von selbst, das steht in `build.gradle.kts`.
- **Jar:** Vorher einmal bauen mit `./gradlew bootJar`. Statt des Schalters geht auch die Umgebungsvariable `SPRING_PROFILES_ACTIVE=dev`.
- **IntelliJ:** Der grüne Pfeil startet ohne Profil. Fehlt das Feld „Active profiles", dann unter „Modify options" die „Environment variables" einblenden und `SPRING_PROFILES_ACTIVE=dev` eintragen.

## Prüfen

- `http://localhost:8080/api/workouts` zeigt mit `dev` zwei Workouts, ohne Profil `[]`.
- `http://localhost:8080/swagger-ui.html` zeigt den Vertrag.
- Im Log steht beim Start `The following 1 profile is active: "dev"` oder `No active profile set`.

## Tests

`./gradlew test`
