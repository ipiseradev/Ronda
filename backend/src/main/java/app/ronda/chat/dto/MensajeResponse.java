package app.ronda.chat.dto;

import app.ronda.chat.domain.Mensaje;
import app.ronda.perfil.dto.UsuarioResumenResponse;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MensajeResponse(
        UUID id,
        UUID rondaId,
        UsuarioResumenResponse autor,
        String contenido,
        OffsetDateTime creadoEn) {

    public static MensajeResponse de(Mensaje m) {
        return new MensajeResponse(m.getId(), m.getRondaId(), UsuarioResumenResponse.de(m.getAutor()),
                m.getContenido(), m.getCreadoEn());
    }
}
