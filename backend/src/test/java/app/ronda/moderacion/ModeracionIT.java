package app.ronda.moderacion;

import app.ronda.IntegracionBase;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ModeracionIT extends IntegracionBase {

    private ResultActions bloquear(Cuenta quien, Cuenta aQuien) throws Exception {
        return post("/bloqueos", quien, "{\"usuarioId\":\"" + aQuien.id() + "\"}");
    }

    @Test
    void elBloqueoOcultaEnAmbasDirecciones() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        Cuenta caro = registrar("caro");
        UUID lugar = crearLugar();
        UUID deAna = crearRonda(ana, lugar, 6);
        UUID deBeto = crearRonda(beto, lugar, 6);
        UUID deCaro = crearRonda(caro, lugar, 6);
        anotar(ana, deCaro).andExpect(status().isCreated());

        bloquear(ana, beto).andExpect(status().isNoContent());
        bloquear(ana, beto).andExpect(status().isNoContent());
        esError(bloquear(ana, ana), 400, "VALIDACION");

        esError(get("/usuarios/" + beto.id(), ana), 404, "NO_ENCONTRADO");
        esError(get("/usuarios/" + ana.id(), beto), 404, "NO_ENCONTRADO");
        // Beto no ve la de Ana ni la de Caro, donde Ana está anotada.
        get("/rondas", beto).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(deBeto.toString()));
        get("/rondas", ana).andExpect(jsonPath("$.length()").value(2));
        get("/rondas", caro).andExpect(jsonPath("$.length()").value(3));
        get("/rondas", null).andExpect(jsonPath("$.length()").value(3));
        esError(get("/rondas/" + deAna, beto), 404, "NO_ENCONTRADO");
        esError(get("/rondas/" + deCaro + "/aportes", beto), 404, "NO_ENCONTRADO");
        esError(anotar(beto, deCaro), 409, "CONFLICTO_DE_BLOQUEO");
        esError(anotar(ana, deBeto), 409, "CONFLICTO_DE_BLOQUEO");
        assertThat(cupoOcupado(deCaro)).isEqualTo(2);

        get("/me/bloqueos", ana).andExpect(jsonPath("$[0].usuario.id").value(beto.id().toString()));
        get("/me/bloqueos", beto).andExpect(jsonPath("$.length()").value(0));
        // Beto no puede levantar el bloqueo de Ana.
        delete("/bloqueos/" + ana.id(), beto).andExpect(status().isNoContent());
        esError(get("/usuarios/" + ana.id(), beto), 404, "NO_ENCONTRADO");
        delete("/bloqueos/" + beto.id(), ana).andExpect(status().isNoContent());
        get("/usuarios/" + ana.id(), beto).andExpect(status().isOk());
    }

    @Test
    void alBloquearSeSeparanEnLasRondasFuturasCompartidas() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        Cuenta caro = registrar("caro");
        UUID lugar = crearLugar();
        UUID deCaro = crearRonda(caro, lugar, 6);
        UUID deBeto = crearRonda(beto, lugar, 6);
        UUID pasada = crearRonda(caro, lugar, 6);
        anotar(ana, deCaro);
        anotar(beto, deCaro);
        anotar(ana, deBeto);
        anotar(ana, pasada);
        anotar(beto, pasada);
        post("/rondas/" + pasada + "/mensajes", beto, "{\"contenido\":\"hola\"}").andExpect(status().isCreated());
        empezoHace(pasada, 3);

        bloquear(ana, beto).andExpect(status().isNoContent());

        // Sale Beto; en la que organiza Beto, sale Ana.
        get("/rondas/" + deCaro, ana).andExpect(jsonPath("$.participantes.length()").value(2));
        esError(get("/rondas/" + deCaro, beto), 404, "NO_ENCONTRADO");
        esError(get("/rondas/" + deBeto, ana), 404, "NO_ENCONTRADO");
        assertThat(cupoOcupado(deCaro)).isEqualTo(2).isEqualTo(participacionesActivas(deCaro));
        assertThat(cupoOcupado(deBeto)).isEqualTo(1).isEqualTo(participacionesActivas(deBeto));
        // La pasada no se toca, pero ya no se ven entre sí.
        assertThat(participacionesActivas(pasada)).isEqualTo(3);
        get("/rondas/" + pasada, ana).andExpect(jsonPath("$.participantes.length()").value(2));
        get("/rondas/" + pasada + "/mensajes", ana).andExpect(jsonPath("$.length()").value(0));
        get("/rondas/" + pasada + "/mensajes", caro).andExpect(jsonPath("$.length()").value(1));
    }

    private ResultActions reportar(Cuenta quien, Cuenta aQuien, String extra) throws Exception {
        return post("/reportes", quien, """
                {"usuarioReportadoId":"%s","motivo":"ACOSO","detalle":"Insultos"%s}""".formatted(aQuien.id(), extra));
    }

    @Test
    void reportesConMensaje() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        Cuenta caro = registrar("caro");
        Cuenta mod = registrarConRol("mod", "MODERADOR");
        UUID id = crearRonda(ana, crearLugar(), 4);
        anotar(beto, id);
        String mensaje = leer(post("/rondas/" + id + "/mensajes", beto, "{\"contenido\":\"algo feo\"}"), "$.id");
        String conMensaje = ",\"mensajeId\":\"" + mensaje + "\"";

        reportar(ana, beto, conMensaje).andExpect(status().isCreated());
        // Caro no estuvo en el chat, y el mensaje no es de Caro.
        esError(reportar(caro, beto, conMensaje), 404, "NO_ENCONTRADO");
        esError(reportar(ana, caro, conMensaje), 404, "NO_ENCONTRADO");
        esError(reportar(ana, ana, ""), 400, "VALIDACION");
        esError(reportar(ana, beto, ",\"rondaId\":\"" + UUID.randomUUID() + "\""), 404, "NO_ENCONTRADO");

        String reporte = leer(get("/moderacion/reportes", mod).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].mensajeContenido").value("algo feo"))
                .andExpect(jsonPath("$[0].rondaId").value(id.toString()))
                .andExpect(jsonPath("$[0].reportado.nombreVisible").value("beto")), "$[0].id");
        patch("/moderacion/reportes/" + reporte, mod, "{\"estado\":\"RESUELTO\"}")
                .andExpect(jsonPath("$.estado").value("RESUELTO"));
        get("/moderacion/reportes", mod).andExpect(jsonPath("$.length()").value(0));
        get("/moderacion/reportes?estado=RESUELTO", mod).andExpect(jsonPath("$.length()").value(1));
        assertThat(jdbc.queryForObject("SELECT revisado_por FROM reporte", UUID.class)).isEqualTo(mod.id());
    }

    @Test
    void moderacionSoloParaModeradores() throws Exception {
        Cuenta ana = registrar("ana");
        esError(get("/moderacion/reportes", ana), 403, "SIN_PERMISO");
        esError(post("/moderacion/usuarios/" + ana.id() + "/suspender", ana, null), 403, "SIN_PERMISO");
        esError(get("/moderacion/reportes", null), 401, "NO_AUTENTICADO");
    }

    @Test
    void aprobarLugar() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta mod = registrarConRol("mod", "MODERADOR");
        UUID lugar = crearLugar("Plaza Nueva", "PENDIENTE", -34.6, -58.4);
        get("/moderacion/lugares", mod).andExpect(jsonPath("$[0].id").value(lugar.toString()));
        esError(patch("/moderacion/lugares/" + lugar, mod, "{\"estado\":\"PENDIENTE\"}"), 400, "VALIDACION");
        patch("/moderacion/lugares/" + lugar, mod, "{\"estado\":\"APROBADO\"}")
                .andExpect(jsonPath("$.estado").value("APROBADO"));
        crearRonda(ana, lugar, 4);
    }

    @Test
    void suspenderCierraSesionesYLaSacaDeLasRondasFuturas() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        Cuenta mod = registrarConRol("mod", "MODERADOR");
        Cuenta admin = registrarConRol("admin", "ADMIN");
        UUID lugar = crearLugar();
        UUID deBeto = crearRonda(beto, lugar, 4);
        UUID deAna = crearRonda(ana, lugar, 4);
        anotar(beto, deAna);

        post("/moderacion/usuarios/" + beto.id() + "/suspender", mod, null).andExpect(status().isNoContent());

        esError(login(beto.email(), PASSWORD), 403, "CUENTA_SUSPENDIDA");
        esError(login(beto.email(), "incorrecta"), 401, "CREDENCIALES_INVALIDAS");
        esError(post("/auth/refresh", null, "{\"refreshToken\":\"" + beto.refresh() + "\"}"), 401, "NO_AUTENTICADO");
        esError(get("/usuarios/" + beto.id(), ana), 404, "NO_ENCONTRADO");
        assertThat(cupoOcupado(deAna)).isEqualTo(1).isEqualTo(participacionesActivas(deAna));
        assertThat(jdbc.queryForObject("SELECT estado FROM ronda WHERE id = ?", String.class, deBeto))
                .isEqualTo("CANCELADA");

        post("/moderacion/usuarios/" + beto.id() + "/reactivar", mod, null).andExpect(status().isNoContent());
        login(beto.email(), PASSWORD).andExpect(status().isOk());

        esError(post("/moderacion/usuarios/" + admin.id() + "/suspender", mod, null), 403, "SIN_PERMISO");
        esError(post("/moderacion/usuarios/" + mod.id() + "/suspender", mod, null), 403, "SIN_PERMISO");
        post("/moderacion/usuarios/" + mod.id() + "/suspender", admin, null).andExpect(status().isNoContent());
    }
}
