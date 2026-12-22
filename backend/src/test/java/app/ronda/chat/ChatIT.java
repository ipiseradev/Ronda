package app.ronda.chat;

import app.ronda.IntegracionBase;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.StringMessageConverter;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChatIT extends IntegracionBase {

    @LocalServerPort
    private int puerto;

    private String enviar(Cuenta cuenta, UUID rondaId, String texto) throws Exception {
        return leer(post("/rondas/" + rondaId + "/mensajes", cuenta, "{\"contenido\":\"" + texto + "\"}")
                .andExpect(status().isCreated()), "$.id");
    }

    @Test
    void soloParticipantesYPaginado() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        UUID id = crearRonda(ana, crearLugar(), 4);
        String ruta = "/rondas/" + id + "/mensajes";
        esError(get(ruta, beto), 403, "NO_PARTICIPANTE");
        esError(post(ruta, beto, "{\"contenido\":\"hola\"}"), 403, "NO_PARTICIPANTE");
        esError(get("/rondas/" + UUID.randomUUID() + "/mensajes", ana), 404, "NO_ENCONTRADO");
        esError(post(ruta, ana, "{\"contenido\":\"   \"}"), 400, "VALIDACION");

        for (int i = 1; i <= 5; i++) {
            enviar(ana, id, "m" + i);
        }
        // Todos con la misma fecha: el cursor no debe perder ni repetir ninguno.
        jdbc.update("UPDATE mensaje SET creado_en = now()");
        List<String> todos = leer(get(ruta, ana), "$[*].id");
        var pagina1 = get(ruta + "?limite=3", ana);
        List<String> ids = new java.util.ArrayList<>(ChatIT.<List<String>>leer(pagina1, "$[*].id"));
        ids.addAll(ChatIT.<List<String>>leer(get(ruta + "?limite=3&antesDe=" + ids.get(2), ana), "$[*].id"));
        assertThat(ids).hasSize(5).isEqualTo(todos);
        esError(get(ruta + "?limite=0", ana), 400, "VALIDACION");
        esError(get(ruta + "?antesDe=" + UUID.randomUUID(), ana), 400, "VALIDACION");

        anotar(beto, id);
        get(ruta, beto).andExpect(jsonPath("$.length()").value(5));
        delete("/rondas/" + id + "/participaciones/me", beto);
        esError(get(ruta, beto), 403, "NO_PARTICIPANTE");
    }

    @Test
    void alCerrarQuedaSoloLectura() throws Exception {
        Cuenta ana = registrar("ana");
        UUID id = crearRonda(ana, crearLugar(), 4);
        enviar(ana, id, "hola");
        empezoHace(id, 25);
        enviar(ana, id, "gracias por venir");
        empezoHace(id, 27);
        esError(post("/rondas/" + id + "/mensajes", ana, "{\"contenido\":\"tarde\"}"), 403, "CHAT_CERRADO");
        get("/rondas/" + id + "/mensajes", ana).andExpect(jsonPath("$.length()").value(2));
        get("/me/chats", ana).andExpect(jsonPath("$[0].abierto").value(false));
    }

    @Test
    void misChatsConUltimoMensaje() throws Exception {
        Cuenta ana = registrar("ana");
        get("/me/chats", ana).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        UUID lugar = crearLugar();
        UUID conMensajes = crearRonda(ana, lugar, 4);
        crearRonda(ana, lugar, 4);
        enviar(ana, conMensajes, "primero");
        enviar(ana, conMensajes, "ultimo");
        List<String> ultimos = leer(get("/me/chats", ana).andExpect(jsonPath("$.length()").value(2)),
                "$[?(@.rondaId == '" + conMensajes + "')].ultimoMensaje.contenido");
        assertThat(ultimos).containsExactly("ultimo");
    }

    @Test
    void limiteDeMensajesPorMinuto() throws Exception {
        Cuenta ana = registrar("ana");
        UUID id = crearRonda(ana, crearLugar(), 4);
        for (int i = 0; i < 30; i++) {
            enviar(ana, id, "m" + i);
        }
        esError(post("/rondas/" + id + "/mensajes", ana, "{\"contenido\":\"spam\"}"), 429, "DEMASIADAS_SOLICITUDES");
    }

    // ---------- Tiempo real ----------

    private static class Cliente extends StompSessionHandlerAdapter {
        final BlockingQueue<String> recibidos = new LinkedBlockingQueue<>();
        final CompletableFuture<String> error = new CompletableFuture<>();

        @Override
        public Type getPayloadType(StompHeaders headers) {
            return String.class;
        }

        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
            error.complete(String.valueOf(headers.getFirst("message")));
        }

        @Override
        public void handleException(StompSession s, StompCommand c, StompHeaders h, byte[] p, Throwable ex) {
            error.complete(String.valueOf(ex));
        }

        @Override
        public void handleTransportError(StompSession s, Throwable ex) {
            error.complete(String.valueOf(ex));
        }
    }

    private StompSession conectar(Cliente cliente, String token) throws Exception {
        var stomp = new WebSocketStompClient(new StandardWebSocketClient());
        // application/json también, para recibir el cuerpo tal cual.
        stomp.setMessageConverter(new StringMessageConverter() {
            @Override
            protected boolean supportsMimeType(org.springframework.messaging.MessageHeaders headers) {
                return true;
            }
        });
        var headers = new StompHeaders();
        if (token != null) {
            headers.add("Authorization", "Bearer " + token);
        }
        return stomp.connectAsync("ws://localhost:" + puerto + "/ws", new WebSocketHttpHeaders(), headers, cliente)
                .get(5, TimeUnit.SECONDS);
    }

    private Cliente escuchar(Cuenta cuenta) throws Exception {
        var cliente = new Cliente();
        conectar(cliente, cuenta.access()).subscribe("/user/queue/mensajes", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return String.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                cliente.recibidos.add((String) payload);
            }
        });
        return cliente;
    }

    @Test
    void entregaEnVivoSoloAParticipantes() throws Exception {
        Cuenta ana = registrar("ana");
        Cuenta beto = registrar("beto");
        Cuenta caro = registrar("caro");
        UUID id = crearRonda(ana, crearLugar(), 4);
        anotar(beto, id);
        Cliente deBeto = escuchar(beto);
        Cliente deCaro = escuchar(caro);

        // La suscripción no tiene acuse: se reintenta hasta que llega el primero.
        String recibido = null;
        for (int i = 0; i < 20 && recibido == null; i++) {
            enviar(ana, id, "hola en vivo");
            recibido = deBeto.recibidos.poll(500, TimeUnit.MILLISECONDS);
        }
        assertThat(recibido).contains("hola en vivo").contains(id.toString()).contains("\"nombreVisible\":\"ana\"");

        delete("/rondas/" + id + "/participaciones/me", beto).andExpect(status().isNoContent());
        Thread.sleep(300);
        deBeto.recibidos.clear();
        enviar(ana, id, "beto ya no está");
        assertThat(deBeto.recibidos.poll(700, TimeUnit.MILLISECONDS)).isNull();
        assertThat(deCaro.recibidos).isEmpty();
    }

    @Test
    void elSocketRechazaSinTokenYColasAjenas() throws Exception {
        assertThatThrownBy(() -> conectar(new Cliente(), null)).isInstanceOf(Exception.class);
        assertThatThrownBy(() -> conectar(new Cliente(), "a.b.c")).isInstanceOf(Exception.class);

        Cuenta ana = registrar("ana");
        for (String destino : List.of("/queue/**", "/queue/mensajes-user*", "/user/" + UUID.randomUUID() + "/queue/mensajes")) {
            var cliente = new Cliente();
            conectar(cliente, ana.access()).subscribe(destino, cliente);
            assertThat(cliente.error.get(5, TimeUnit.SECONDS)).isNotBlank();
        }
        var cliente = new Cliente();
        conectar(cliente, ana.access()).send("/user/" + ana.id() + "/queue/mensajes", "falso");
        assertThat(cliente.error.get(5, TimeUnit.SECONDS)).isNotBlank();
    }
}
