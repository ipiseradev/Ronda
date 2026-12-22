package app.ronda.rondas.controller;

import app.ronda.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Corre contra PostgreSQL real (Testcontainers) para cubrir el bug de
 * "could not determine data type of parameter" que solo aparece con el
 * driver real de Postgres, no con mocks ni H2.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "ronda.jwt.secret=secreto-de-test-con-al-menos-32-caracteres")
@AutoConfigureMockMvc
class RondaControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID lugarId;
    private UUID organizadorId;

    @BeforeEach
    void crearDatosDePrueba() {
        jdbcTemplate.update("DELETE FROM ronda");
        jdbcTemplate.update("DELETE FROM lugar");
        jdbcTemplate.update("DELETE FROM usuario");

        organizadorId = UUID.randomUUID();
        lugarId = UUID.randomUUID();

        jdbcTemplate.update("""
                INSERT INTO usuario (id, email, password_hash, nombre_visible, fecha_nacimiento)
                VALUES (?, ?, 'hash', 'Organizador de prueba', '1990-01-01')
                """, organizadorId, "organizador-" + organizadorId + "@test.com");

        jdbcTemplate.update("""
                INSERT INTO lugar (id, nombre, direccion, ciudad, lat, lng, tipo, estado)
                VALUES (?, 'Plaza de prueba', 'Calle Falsa 123', 'Buenos Aires',
                        -34.603722, -58.381592, 'PLAZA', 'APROBADO')
                """, lugarId);

        crearRonda("Ronda pasada", OffsetDateTime.parse("2020-01-01T15:00:00Z"));
        crearRonda("Ronda futura", OffsetDateTime.parse("2099-01-01T15:00:00Z"));
    }

    private void crearRonda(String titulo, OffsetDateTime inicio) {
        jdbcTemplate.update("""
                INSERT INTO ronda (id, organizador_id, lugar_id, titulo, inicio,
                                    duracion_min, cupo_maximo, chat_cierra_en)
                VALUES (?, ?, ?, ?, ?, 60, 6, ?)
                """, UUID.randomUUID(), organizadorId, lugarId, titulo, inicio, inicio.plusHours(2));
    }

    @Test
    void sinFiltrosDevuelveTodasLasRondasExplorables() throws Exception {
        mockMvc.perform(get("/api/v1/rondas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void conDesdeDevuelveSoloLasPosterioresAlFiltro() throws Exception {
        mockMvc.perform(get("/api/v1/rondas").param("desde", "2050-01-01T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Ronda futura"));
    }

    @Test
    void conHastaDevuelveSoloLasAnterioresAlFiltro() throws Exception {
        mockMvc.perform(get("/api/v1/rondas").param("hasta", "2050-01-01T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Ronda pasada"));
    }

    @Test
    void conDesdeYHastaDevuelveSoloLasDelRango() throws Exception {
        mockMvc.perform(get("/api/v1/rondas")
                        .param("desde", "1900-01-01T00:00:00Z")
                        .param("hasta", "2030-01-01T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Ronda pasada"));
    }
}
