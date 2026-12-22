package app.ronda.common.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

/** Lee al usuario autenticado del access token. */
public final class Sesion {

    private Sesion() {
    }

    public static UUID usuarioId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    /** Para endpoints públicos: {@code null} si la consulta es anónima. */
    public static UUID usuarioIdOpcional(Jwt jwt) {
        return jwt == null ? null : usuarioId(jwt);
    }
}
