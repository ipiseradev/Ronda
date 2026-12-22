package app.ronda.moderacion.dto;

import app.ronda.moderacion.domain.Bloqueo;
import app.ronda.perfil.dto.UsuarioResumenResponse;

import java.time.OffsetDateTime;

public record BloqueoResponse(UsuarioResumenResponse usuario, OffsetDateTime creadoEn) {

    public static BloqueoResponse de(Bloqueo b) {
        return new BloqueoResponse(UsuarioResumenResponse.de(b.getBloqueado()), b.getCreadoEn());
    }
}
