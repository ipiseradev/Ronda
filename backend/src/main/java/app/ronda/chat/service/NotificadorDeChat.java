package app.ronda.chat.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Entrega cada mensaje en la cola personal de cada participante, recién cuando quedó guardado.
 * No hay un canal por ronda: quien se baja o es bloqueado deja de recibir en el acto.
 */
@Component
public class NotificadorDeChat {

    private final SimpMessagingTemplate mensajeria;

    public NotificadorDeChat(SimpMessagingTemplate mensajeria) {
        this.mensajeria = mensajeria;
    }

    @TransactionalEventListener
    public void entregar(MensajeEnviado evento) {
        evento.destinatarios().forEach(id ->
                mensajeria.convertAndSendToUser(id.toString(), "/queue/mensajes", evento.mensaje()));
    }
}
