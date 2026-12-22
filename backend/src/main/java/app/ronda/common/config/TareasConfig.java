package app.ronda.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Tareas programadas (finalizar rondas, limpiar tokens). Se apagan en los tests. */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "ronda.tareas.habilitadas", matchIfMissing = true)
public class TareasConfig {
}
