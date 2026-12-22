package app.ronda.moderacion.service;

import app.ronda.common.error.ApiException;
import app.ronda.moderacion.dto.BloqueoResponse;
import app.ronda.moderacion.repository.BloqueoRepository;
import app.ronda.perfil.service.UsuarioService;
import app.ronda.rondas.service.ParticipacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BloqueoService {

    private final BloqueoRepository bloqueoRepository;
    private final UsuarioService usuarioService;
    private final ParticipacionService participacionService;
    private final Clock clock;

    public BloqueoService(BloqueoRepository bloqueoRepository, UsuarioService usuarioService,
                          ParticipacionService participacionService, Clock clock) {
        this.bloqueoRepository = bloqueoRepository;
        this.usuarioService = usuarioService;
        this.participacionService = participacionService;
        this.clock = clock;
    }

    public void bloquear(UUID usuarioId, UUID bloqueadoId) {
        if (usuarioId.equals(bloqueadoId)) {
            throw ApiException.validacion("No podés bloquearte.");
        }
        usuarioService.obtener(bloqueadoId);
        bloqueoRepository.insertar(usuarioId, bloqueadoId, OffsetDateTime.now(clock));
        participacionService.separar(usuarioId, bloqueadoId);
    }

    public void desbloquear(UUID usuarioId, UUID bloqueadoId) {
        bloqueoRepository.borrar(usuarioId, bloqueadoId);
    }

    @Transactional(readOnly = true)
    public List<BloqueoResponse> misBloqueos(UUID usuarioId) {
        return bloqueoRepository.listar(usuarioId).stream().map(BloqueoResponse::de).toList();
    }
}
