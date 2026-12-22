package app.ronda.rondas.controller;

import app.ronda.IntegracionBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Corre contra PostgreSQL real (Testcontainers) para cubrir el bug de
 * "could not determine data type of parameter" que solo aparece con el
 * driver real de Postgres, no con mocks ni H2.
 */
class RondaControllerIT extends IntegracionBase {

    private UUID lugarId;
    private UUID organizadorId;

    @BeforeEach
    void crearDatosDePrueba() {
        organizadorId = UUID.randomUUID();
        lugarId = UUID.randomUUID();

        jdbc.update("""
                INSERT INTO usuario (id, email, password_hash, nombre_visible, fecha_nacimiento)
                VALUES (?, ?, 'hash', 'Organizador de prueba', '1990-01-01')
                """, organizadorId, "organizador-" + organizadorId + "@test.com");

        jdbc.update("""
                INSERT INTO lugar (id, nombre, direccion, ciudad, lat, lng, tipo, estado)
                VALUES (?, 'Plaza de prueba', 'Calle Falsa 123', 'Buenos Aires',
                        -34.603722, -58.381592, 'PLAZA', 'APROBADO')
                """, lugarId);

        crearRonda("Ronda pasada", OffsetDateTime.parse("2020-01-01T15:00:00Z"));
        crearRonda("Ronda futura", OffsetDateTime.parse("2099-01-01T15:00:00Z"));
    }

    private void crearRonda(String titulo, OffsetDateTime inicio) {
        jdbc.update("""
                INSERT INTO ronda (id, organizador_id, lugar_id, titulo, inicio,
                                    duracion_min, cupo_maximo, chat_cierra_en)
                VALUES (?, ?, ?, ?, ?, 60, 6, ?)
                """, UUID.randomUUID(), organizadorId, lugarId, titulo, inicio, inicio.plusHours(2));
    }

    @Test
    void sinFiltrosDevuelveSoloLasFuturas() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/rondas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Ronda futura"));
    }

    @Test
    void conDesdeDevuelveSoloLasPosterioresAlFiltro() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/rondas").param("desde", "2050-01-01T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Ronda futura"));
    }

    @Test
    void conHastaDevuelveDesdeAhoraHastaElFiltro() throws Exception {
        crearRonda("Ronda intermedia", OffsetDateTime.now().plusDays(1));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/rondas").param("hasta", OffsetDateTime.now().plusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Ronda intermedia"));
    }

    @Test
    void conDesdeYHastaDevuelveSoloLasDelRango() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/v1/rondas")
                        .param("desde", "1900-01-01T00:00:00Z")
                        .param("hasta", "2030-01-01T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Ronda pasada"));
    }
}
