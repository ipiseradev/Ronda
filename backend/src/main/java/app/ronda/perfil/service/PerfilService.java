package app.ronda.perfil.service;

import app.ronda.common.error.ApiException;
import app.ronda.moderacion.service.BloqueoConsultas;
import app.ronda.perfil.domain.Usuario;
import app.ronda.perfil.dto.EditarPerfilRequest;
import app.ronda.perfil.dto.MiPerfilResponse;
import app.ronda.perfil.dto.PerfilPublicoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PerfilService {

    private final UsuarioService usuarioService;
    private final BloqueoConsultas bloqueos;

    public PerfilService(UsuarioService usuarioService, BloqueoConsultas bloqueos) {
        this.usuarioService = usuarioService;
        this.bloqueos = bloqueos;
    }

    @Transactional(readOnly = true)
    public MiPerfilResponse miPerfil(UUID usuarioId) {
        return MiPerfilResponse.de(usuarioService.obtener(usuarioId));
    }

    public MiPerfilResponse editar(UUID usuarioId, EditarPerfilRequest pedido) {
        Usuario usuario = usuarioService.obtener(usuarioId);
        if (pedido.nombreVisible() != null) {
            usuario.setNombreVisible(pedido.nombreVisible().trim());
        }
        if (pedido.bio() != null) {
            usuario.setBio(vacioANulo(pedido.bio()));
        }
        if (pedido.fotoUrl() != null) {
            usuario.setFotoUrl(vacioANulo(pedido.fotoUrl()));
        }
        return MiPerfilResponse.de(usuario);
    }

    @Transactional(readOnly = true)
    public PerfilPublicoResponse perfilPublico(UUID visorId, UUID usuarioId) {
        Usuario usuario = usuarioService.obtener(usuarioId);
        if (!usuario.estaActivo() || bloqueos.existeBloqueoEntre(visorId, usuarioId)) {
            throw ApiException.noEncontrado("No existe ese usuario.");
        }
        return PerfilPublicoResponse.de(usuario);
    }

    private static String vacioANulo(String texto) {
        return texto.isBlank() ? null : texto.trim();
    }
}
