package app.ronda.rondas;

import app.ronda.IntegracionBase;
import app.ronda.rondas.service.RondaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RondasIT extends IntegracionBase {

    @Autowired
    private RondaService rondaService;

    @Test
    void crearDejaAnotadoAlOrganizador() throws Exception {
        Cuenta ana = registrar("ana");
        UUID id = crearRonda(ana, crearLugar(), 6);
        get("/rondas/" + id, ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.cupoOcupado").value(1))
                .andExpect(jsonPath("$.confirmada").value(false))
                .andExpect(jsonPath("$.soyOrganizador").value(true))
                .andExpect(jsonPath("$.participantes[0].rol").value("ORGANIZADOR"))
                .andExpect(jsonPath("$.participantes[0].email").doesNotExist());
        assertThat(jdbc.queryForObject(
                "SELECT chat_cierra_en = inicio + interval '26 hours' FROM ronda", Boolean.class)).isTrue();
    }

    @Test
    void crearValidaLugarCupoYFecha() throws Exception {
        Cuenta ana = registrar("ana");
        OffsetDateTime maniana = OffsetDateTime.now().plusDays(1);
        UUID pendiente = crearLugar("Baldío", "PENDIENTE", -34.6, -58.4);
        esError(post("/rondas", ana, jsonRonda(pendiente, maniana, 6)), 400, "LUGAR_NO_APROBADO");
        esError(post("/rondas", ana, jsonRonda(UUID.randomUUID(), maniana, 6)), 400, "LUGAR_NO_APROBADO");
        UUID lugar = crearLugar();
        esError(post("/rondas", ana, jsonRonda(lugar, maniana, 3)), 400, "VALIDACION");
        esError(post("/rondas", ana, jsonRonda(lugar, maniana, 11)), 400, "VALIDACION");
        esError(post("/rondas", ana, jsonRonda(lugar, OffsetDateTime.now().minusHours(1), 6)), 400, "VALIDACION");
        esError(post("/rondas", ana, jsonRonda(lugar, OffsetDateTime.now().plusYears(2), 6)), 400, "VALIDACION");
        esError(post("/rondas", null, jsonRonda(lugar, maniana, 6)), 401, "NO_AUTENTICADO");
    }

    @Test
    void anotarseYBajarse() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        UUID id = crearRonda(ana, crearLugar(), 4);

        anotar(beto, id).andExpect(status().isCreated())
                .andExpect(jsonPath("$.cupoOcupado").value(2))
                .andExpect(jsonPath("$.soyParticipante").value(true));
        esError(anotar(beto, id), 409, "YA_ANOTADO");
        assertThat(cupoOcupado(id)).isEqualTo(2);

        delete("/rondas/" + id + "/participaciones/me", beto).andExpect(status().isNoContent());
        assertThat(cupoOcupado(id)).isEqualTo(1);
        esError(delete("/rondas/" + id + "/participaciones/me", beto), 403, "NO_PARTICIPANTE");
        esError(delete("/rondas/" + id + "/participaciones/me", ana), 409, "ORGANIZADOR_NO_PUEDE_BAJARSE");

        anotar(beto, id).andExpect(status().isCreated());
        assertThat(cupoOcupado(id)).isEqualTo(2);
        esError(anotar(beto, UUID.randomUUID()), 404, "NO_ENCONTRADO");
    }

    @Test
    void noSeAnotaEnRondaEmpezadaNiCancelada() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        UUID lugar = crearLugar();
        UUID empezada = crearRonda(ana, lugar, 4);
        empezoHace(empezada, 1);
        esError(anotar(beto, empezada), 409, "RONDA_NO_DISPONIBLE");
        UUID cancelada = crearRonda(ana, lugar, 4);
        post("/rondas/" + cancelada + "/cancelar", ana, null).andExpect(jsonPath("$.estado").value("CANCELADA"));
        esError(anotar(beto, cancelada), 409, "RONDA_NO_DISPONIBLE");
    }

    /** ADR 0003: muchas personas a la vez sobre el último lugar. */
    @Test
    void sinSobreventaConAnotacionesSimultaneas() throws Exception {
        UUID id = crearRonda(registrar("ana"), crearLugar(), 4);
        anotar(registrar("beto"), id).andExpect(status().isCreated());
        anotar(registrar("caro"), id).andExpect(status().isCreated());

        List<Cuenta> interesados = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            interesados.add(registrar("interesado" + i));
        }
        List<Integer> estados = aLaVez(interesados.stream().<Callable<Integer>>map(c ->
                () -> anotar(c, id).andReturn().getResponse().getStatus()).toList());

        assertThat(estados).filteredOn(s -> s == 201).hasSize(1);
        assertThat(estados).filteredOn(s -> s == 409).hasSize(11);
        assertThat(cupoOcupado(id)).isEqualTo(4);
        assertThat(participacionesActivas(id)).isEqualTo(4);
    }

    /** La misma persona tocando el botón varias veces, y otras entrando y saliendo. */
    @Test
    void elCupoCoincideConLosAnotadosBajoConcurrencia() throws Exception {
        UUID id = crearRonda(registrar("ana"), crearLugar(), 10);
        Cuenta beto = registrar("beto");
        Cuenta caro = registrar("caro");
        List<Callable<Integer>> acciones = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            acciones.add(() -> anotar(beto, id).andReturn().getResponse().getStatus());
            acciones.add(() -> anotar(caro, id).andReturn().getResponse().getStatus());
            acciones.add(() -> delete("/rondas/" + id + "/participaciones/me", caro)
                    .andReturn().getResponse().getStatus());
        }
        assertThat(aLaVez(acciones)).allMatch(s -> s < 500);
        assertThat(cupoOcupado(id)).isEqualTo(participacionesActivas(id));
    }

    private static List<Integer> aLaVez(List<Callable<Integer>> acciones) throws Exception {
        var largada = new CyclicBarrier(acciones.size());
        try (var hilos = Executors.newFixedThreadPool(acciones.size())) {
            var futuros = acciones.stream().map(a -> hilos.submit(() -> {
                largada.await();
                return a.call();
            })).toList();
            List<Integer> resultados = new ArrayList<>();
            for (var futuro : futuros) {
                resultados.add(futuro.get());
            }
            return resultados;
        }
    }

    @Test
    void editarSoloElOrganizadorYSinBajarElCupoDeLosAnotados() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        UUID id = crearRonda(ana, crearLugar(), 8);
        esError(patch("/rondas/" + id, beto, "{\"titulo\":\"Mía\"}"), 403, "SOLO_ORGANIZADOR");
        esError(post("/rondas/" + id + "/cancelar", beto, null), 403, "SOLO_ORGANIZADOR");

        for (int i = 0; i < 4; i++) {
            anotar(registrar("extra" + i), id).andExpect(status().isCreated());
        }
        esError(patch("/rondas/" + id, ana, "{\"cupoMaximo\":4}"), 409, "CUPO_MENOR_A_ANOTADOS");
        patch("/rondas/" + id, ana, "{\"titulo\":\"Nuevo\",\"cupoMaximo\":5,\"duracionMin\":60}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Nuevo"))
                .andExpect(jsonPath("$.descripcion").value("Traé ganas"))
                .andExpect(jsonPath("$.confirmada").value(true))
                .andExpect(jsonPath("$.cupoMaximo").value(5));
        assertThat(jdbc.queryForObject(
                "SELECT chat_cierra_en = inicio + interval '25 hours' FROM ronda", Boolean.class)).isTrue();
        esError(anotar(beto, id), 409, "RONDA_LLENA");
        empezoHace(id, 1);
        esError(patch("/rondas/" + id, ana, "{\"titulo\":\"Tarde\"}"), 409, "RONDA_NO_DISPONIBLE");
    }

    @Test
    void aportes() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        UUID id = crearRonda(ana, crearLugar(), 4);
        String ruta = "/rondas/" + id + "/aportes";
        String yerba = "{\"categoria\":\"YERBA\",\"descripcion\":\"1 kg\"}";

        esError(post(ruta, beto, yerba), 403, "NO_PARTICIPANTE");
        esError(post(ruta, ana, "{\"categoria\":\"WHISKY\",\"descripcion\":\"x\"}"), 400, "VALIDACION");
        String aporteId = leer(post(ruta, ana, yerba).andExpect(status().isCreated()), "$.id");
        get(ruta, beto).andExpect(jsonPath("$[0].usuario.nombreVisible").value("ana"));

        anotar(beto, id);
        esError(delete(ruta + "/" + aporteId, beto), 404, "NO_ENCONTRADO");
        post(ruta, beto, yerba).andExpect(status().isCreated());
        delete("/rondas/" + id + "/participaciones/me", beto);
        get("/rondas/" + id, ana).andExpect(jsonPath("$.aportes.length()").value(1));

        delete(ruta + "/" + aporteId, ana).andExpect(status().isNoContent());
        get(ruta, ana).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void explorarPorCercania() throws Exception {
        Cuenta ana = registrar("ana");
        UUID lejos = crearLugar("Lejos", "APROBADO", -34.70, -58.38);
        UUID cerca = crearLugar("Cerca", "APROBADO", -34.61, -58.38);
        crearRonda(ana, lejos, 4);
        crearRonda(ana, cerca, 4);

        get("/rondas?lat=-34.6&lng=-58.38", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].lugar.nombre").value("Cerca"))
                // 1,11 km y 11,12 km, en pasos de 500 m.
                .andExpect(jsonPath("$[0].distanciaKm").value(closeTo(1.0, 0.0001)))
                .andExpect(jsonPath("$[1].distanciaKm").value(closeTo(11.0, 0.0001)));
        get("/rondas?lat=-34.6&lng=-58.38&radioKm=5", null).andExpect(jsonPath("$.length()").value(1));
        // El radio usa la distancia real, no la redondeada.
        get("/rondas?lat=-34.6&lng=-58.38&radioKm=1.05", null).andExpect(jsonPath("$.length()").value(0));

        for (String malo : List.of("lat=1", "radioKm=5", "lat=91&lng=0", "lat=NaN&lng=0",
                "lat=0&lng=0&radioKm=-1", "lat=0&lng=0&radioKm=NaN", "desde=ayer")) {
            esError(get("/rondas?" + malo, null), 400, "VALIDACION");
        }
    }

    @Test
    void misRondasYFinalizacionAutomatica() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        UUID lugar = crearLugar();
        UUID futura = crearRonda(ana, lugar, 4);
        UUID enCurso = crearRonda(ana, lugar, 4);
        UUID terminada = crearRonda(ana, lugar, 4);
        for (UUID id : List.of(futura, enCurso, terminada)) {
            anotar(beto, id).andExpect(status().isCreated());
        }
        empezoHace(enCurso, 1);
        empezoHace(terminada, 3);
        rondaService.finalizarTerminadas();

        get("/me/rondas?tipo=proximas", beto).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(enCurso.toString()))
                .andExpect(jsonPath("$[0].estado").value("ABIERTA"));
        get("/me/rondas?tipo=pasadas", beto).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].estado").value("FINALIZADA"));
        get("/me/rondas?tipo=organizadas", beto).andExpect(jsonPath("$.length()").value(0));
        get("/me/rondas?tipo=organizadas", ana).andExpect(jsonPath("$.length()").value(3));
        esError(get("/me/rondas?tipo=otra", ana), 400, "VALIDACION");
        // Terminada: solo la ven quienes fueron.
        get("/rondas/" + terminada, beto).andExpect(status().isOk());
        esError(get("/rondas/" + terminada, registrar("caro")), 404, "NO_ENCONTRADO");
    }

    @Test
    void lugaresPropuestosQuedanPendientes() throws Exception {
        Cuenta ana = registrar("ana");
        crearLugar();
        post("/lugares", ana, """
                {"nombre":"Plaza Nueva","direccion":"Calle 1","ciudad":"Rosario","lat":-32.9,"lng":-60.6,"tipo":"PLAZA"}
                """).andExpect(status().isCreated()).andExpect(jsonPath("$.estado").value("PENDIENTE"));
        get("/lugares", ana).andExpect(jsonPath("$.length()").value(1));
        get("/lugares?ciudad=buenos aires", ana).andExpect(jsonPath("$.length()").value(1));
        get("/lugares?ciudad=Rosario", ana).andExpect(jsonPath("$.length()").value(0));
    }
}
