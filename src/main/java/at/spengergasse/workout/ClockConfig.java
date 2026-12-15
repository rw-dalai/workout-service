package at.spengergasse.workout;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ClockConfig {

    // CLOCK: "heute" kommt aus dieser einen Uhr, nie aus einem statischen now()
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
