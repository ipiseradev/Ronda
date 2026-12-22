package app.ronda.rondas.dto;

import app.ronda.perfil.dto.UsuarioResumenResponse;
import app.ronda.rondas.domain.Aporte;

import java.util.UUID;

public record AporteResponse(UUID id, String categoria, String descripcion, UsuarioResumenResponse usuario) {

    public static AporteResponse de(Aporte a) {
        return new AporteResponse(a.getId(), a.getCategoria().name(), a.getDescripcion(),
                UsuarioResumenResponse.de(a.getParticipacion().getUsuario()));
    }
}
