package app.ronda.perfil.dto;

import app.ronda.perfil.domain.Usuario;

import java.util.UUID;

public record PerfilPublicoResponse(UUID id, String nombreVisible, String fotoUrl, String bio) {

    public static PerfilPublicoResponse de(Usuario u) {
        return new PerfilPublicoResponse(u.getId(), u.getNombreVisible(), u.getFotoUrl(), u.getBio());
    }
}
