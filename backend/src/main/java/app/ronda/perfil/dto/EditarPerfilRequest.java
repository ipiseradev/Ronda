package app.ronda.perfil.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Los campos ausentes no se tocan. {@code bio} y {@code fotoUrl} vacíos se borran. */
public record EditarPerfilRequest(
        @Size(max = 60) @Pattern(regexp = "(?s).*\\S.*", message = "no puede estar vacío") String nombreVisible,
        @Size(max = 300) String bio,
        @Size(max = 500) @Pattern(regexp = "^$|^https://\\S+$", message = "debe ser una URL https") String fotoUrl) {
}
