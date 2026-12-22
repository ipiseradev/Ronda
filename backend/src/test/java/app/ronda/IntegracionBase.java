package app.ronda;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Base de los tests de integración: app completa contra PostgreSQL real, con la base limpia en cada test. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public abstract class IntegracionBase {

    protected static final String PASSWORD = "mate-amargo-1";

    public record Cuenta(UUID id, String email, String access, String refresh) {
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void limpiarBase() {
        jdbc.execute("TRUNCATE usuario, lugar CASCADE");
    }

    protected ResultActions pedir(HttpMethod metodo, String ruta, Cuenta cuenta, String json) throws Exception {
        var pedido = request(metodo, "/api/v1" + ruta);
        if (cuenta != null) {
            pedido.header("Authorization", "Bearer " + cuenta.access());
        }
        if (json != null) {
            pedido.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mockMvc.perform(pedido);
    }

    protected ResultActions get(String ruta, Cuenta cuenta) throws Exception {
        return pedir(HttpMethod.GET, ruta, cuenta, null);
    }

    protected ResultActions post(String ruta, Cuenta cuenta, String json) throws Exception {
        return pedir(HttpMethod.POST, ruta, cuenta, json);
    }

    protected ResultActions patch(String ruta, Cuenta cuenta, String json) throws Exception {
        return pedir(HttpMethod.PATCH, ruta, cuenta, json);
    }

    protected ResultActions delete(String ruta, Cuenta cuenta) throws Exception {
        return pedir(HttpMethod.DELETE, ruta, cuenta, null);
    }

    protected static void esError(ResultActions respuesta, int http, String codigo) throws Exception {
        respuesta.andExpect(status().is(http)).andExpect(jsonPath("$.codigo").value(codigo));
    }

    protected static <T> T leer(ResultActions respuesta, String path) throws Exception {
        return JsonPath.read(respuesta.andReturn().getResponse().getContentAsString(), path);
    }

    protected Cuenta registrar(String nombre) throws Exception {
        String email = nombre + "@test.com";
        var respuesta = post("/auth/registro", null, """
                {"email":"%s","password":"%s","nombreVisible":"%s","fechaNacimiento":"1990-05-10"}
                """.formatted(email, PASSWORD, nombre)).andExpect(status().isCreated());
        return cuenta(email, respuesta);
    }

    /** Cambia el rol y vuelve a entrar, porque el rol viaja en el token. */
    protected Cuenta registrarConRol(String nombre, String rol) throws Exception {
        registrar(nombre);
        jdbc.update("UPDATE usuario SET rol = ? WHERE email = ?", rol, nombre + "@test.com");
        return cuenta(nombre + "@test.com", login(nombre + "@test.com", PASSWORD).andExpect(status().isOk()));
    }

    protected ResultActions login(String email, String password) throws Exception {
        return post("/auth/login", null, """
                {"email":"%s","password":"%s"}""".formatted(email, password));
    }

    private Cuenta cuenta(String email, ResultActions tokens) throws Exception {
        UUID id = jdbc.queryForObject("SELECT id FROM usuario WHERE email = ?", UUID.class, email);
        return new Cuenta(id, email, leer(tokens, "$.accessToken"), leer(tokens, "$.refreshToken"));
    }

    protected UUID crearLugar(String nombre, String estado, double lat, double lng) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO lugar (id, nombre, direccion, ciudad, lat, lng, tipo, estado)
                VALUES (?, ?, 'Calle Falsa 123', 'Buenos Aires', ?, ?, 'PLAZA', ?)
                """, id, nombre, lat, lng, estado);
        return id;
    }

    protected UUID crearLugar() {
        return crearLugar("Plaza de prueba", "APROBADO", -34.603722, -58.381592);
    }

    protected static String jsonRonda(UUID lugarId, OffsetDateTime inicio, int cupo) {
        return """
                {"lugarId":"%s","titulo":"Mate en la plaza","descripcion":"Traé ganas",
                 "inicio":"%s","duracionMin":120,"cupoMaximo":%d}
                """.formatted(lugarId, inicio, cupo);
    }

    protected UUID crearRonda(Cuenta organizador, UUID lugarId, int cupo) throws Exception {
        String id = leer(post("/rondas", organizador, jsonRonda(lugarId, OffsetDateTime.now().plusDays(3), cupo))
                .andExpect(status().isCreated()), "$.id");
        return UUID.fromString(id);
    }

    protected ResultActions anotar(Cuenta cuenta, UUID rondaId) throws Exception {
        return post("/rondas/" + rondaId + "/participaciones", cuenta, null);
    }

    /** Mueve la ronda al pasado; {@code horas} es cuánto hace que empezó (dura 2 h, el chat cierra a las 26). */
    protected void empezoHace(UUID rondaId, int horas) {
        jdbc.update("""
                UPDATE ronda SET inicio = now() - make_interval(hours => ?),
                                 chat_cierra_en = now() - make_interval(hours => ?) + interval '26 hours'
                WHERE id = ?
                """, horas, horas, rondaId);
    }

    protected int cupoOcupado(UUID rondaId) {
        return jdbc.queryForObject("SELECT cupo_ocupado FROM ronda WHERE id = ?", Integer.class, rondaId);
    }

    protected int participacionesActivas(UUID rondaId) {
        return jdbc.queryForObject(
                "SELECT count(*) FROM participacion WHERE ronda_id = ? AND estado = 'ACTIVA'", Integer.class, rondaId);
    }
}
