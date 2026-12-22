package app.ronda.rondas.dto;

import app.ronda.rondas.domain.Participacion;

import java.util.UUID;

public record ParticipanteResponse(UUID id, String nombreVisible, String fotoUrl, String rol) {

    public static ParticipanteResponse de(Participacion p) {
        var usuario = p.getUsuario();
        return new ParticipanteResponse(usuario.getId(), usuario.getNombreVisible(), usuario.getFotoUrl(),
                p.getRol().name());
    }
}
