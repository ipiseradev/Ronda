package app.ronda.perfil.dto;

import app.ronda.perfil.domain.Usuario;

import java.util.UUID;

/** Lo mínimo para mostrar a una persona dentro de una ronda o un chat. */
public record UsuarioResumenResponse(UUID id, String nombreVisible, String fotoUrl) {

    public static UsuarioResumenResponse de(Usuario u) {
        return new UsuarioResumenResponse(u.getId(), u.getNombreVisible(), u.getFotoUrl());
    }
}
