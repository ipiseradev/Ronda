package app.ronda.moderacion.service;

import app.ronda.auth.service.TokenService;
import app.ronda.common.error.ApiException;
import app.ronda.perfil.domain.EstadoUsuario;
import app.ronda.perfil.domain.RolUsuario;
import app.ronda.perfil.domain.Usuario;
import app.ronda.perfil.service.UsuarioService;
import app.ronda.rondas.service.ParticipacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class SuspensionService {

    private final UsuarioService usuarioService;
    private final TokenService tokenService;
    private final ParticipacionService participacionService;

    public SuspensionService(UsuarioService usuarioService, TokenService tokenService,
                             ParticipacionService participacionService) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
        this.participacionService = participacionService;
    }

    /** El access token vigente vence solo en minutos (ADR 0002). */
    public void suspender(UUID moderadorId, UUID usuarioId) {
        Usuario usuario = conAutoridadSobre(moderadorId, usuarioId);
        usuario.setEstado(EstadoUsuario.SUSPENDIDO);
        tokenService.revocarTodos(usuarioId);
        participacionService.retirarDeRondasFuturas(usuarioId);
    }

    /** No restaura las rondas de las que salió. */
    public void reactivar(UUID moderadorId, UUID usuarioId) {
        conAutoridadSobre(moderadorId, usuarioId).setEstado(EstadoUsuario.ACTIVO);
    }

    /** Al equipo de moderación solo lo suspende un ADMIN, y nadie se suspende a sí mismo. */
    private Usuario conAutoridadSobre(UUID moderadorId, UUID usuarioId) {
        Usuario moderador = usuarioService.obtener(moderadorId);
        Usuario usuario = usuarioService.obtener(usuarioId);
        if (moderadorId.equals(usuarioId)
                || (usuario.getRol() != RolUsuario.USUARIO && moderador.getRol() != RolUsuario.ADMIN)) {
            throw ApiException.prohibido("SIN_PERMISO", "No tenés permiso sobre esa cuenta.");
        }
        return usuario;
    }
}
