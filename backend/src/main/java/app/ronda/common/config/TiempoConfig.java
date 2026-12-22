package app.ronda.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class TiempoConfig {

    /** Reloj inyectable: toda regla que dependa de "ahora" lo usa, así se puede testear. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
