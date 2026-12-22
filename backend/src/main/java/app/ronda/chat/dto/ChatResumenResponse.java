package app.ronda.chat.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

/** {@code abierto}: todavía se puede escribir. {@code ultimoMensaje} es null si no hay. */
public record ChatResumenResponse(
        UUID rondaId,
        String titulo,
        OffsetDateTime inicio,
        String estadoRonda,
        OffsetDateTime chatCierraEn,
        boolean abierto,
        MensajeResponse ultimoMensaje) {
}
