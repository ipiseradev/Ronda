package app.ronda.perfil.dto;

import app.ronda.perfil.domain.Usuario;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record MiPerfilResponse(
        UUID id,
        String email,
        String nombreVisible,
        LocalDate fechaNacimiento,
        String bio,
        String fotoUrl,
        String rol,
        OffsetDateTime creadoEn) {

    public static MiPerfilResponse de(Usuario u) {
        return new MiPerfilResponse(u.getId(), u.getEmail(), u.getNombreVisible(), u.getFechaNacimiento(),
                u.getBio(), u.getFotoUrl(), u.getRol().name(), u.getCreadoEn());
    }
}
