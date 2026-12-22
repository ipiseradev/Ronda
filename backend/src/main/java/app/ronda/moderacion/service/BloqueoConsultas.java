package app.ronda.moderacion.service;

import app.ronda.moderacion.domain.BloqueoId;
import app.ronda.moderacion.repository.BloqueoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Consultas de bloqueo para el resto de los módulos, siempre en ambas direcciones (ADR 0005).
 * Separado de BloqueoService para que los módulos que lo usan no dependan en círculo.
 */
@Service
@Transactional(readOnly = true)
public class BloqueoConsultas {

    private final BloqueoRepository bloqueoRepository;

    public BloqueoConsultas(BloqueoRepository bloqueoRepository) {
        this.bloqueoRepository = bloqueoRepository;
    }

    public boolean existeBloqueoEntre(UUID a, UUID b) {
        return bloqueoRepository.existsById(new BloqueoId(a, b))
                || bloqueoRepository.existsById(new BloqueoId(b, a));
    }

    /** Todas las personas que bloqueó o que la bloquearon. */
    public Set<UUID> idsConBloqueo(UUID usuarioId) {
        Set<UUID> ids = new HashSet<>(bloqueoRepository.bloqueadosPor(usuarioId));
        ids.addAll(bloqueoRepository.bloquearonA(usuarioId));
        return ids;
    }
}
