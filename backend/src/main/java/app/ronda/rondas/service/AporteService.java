package app.ronda.rondas.service;

import app.ronda.common.error.ApiException;
import app.ronda.rondas.domain.Aporte;
import app.ronda.rondas.domain.EstadoRonda;
import app.ronda.rondas.domain.Participacion;
import app.ronda.rondas.dto.AporteResponse;
import app.ronda.rondas.dto.CrearAporteRequest;
import app.ronda.rondas.repository.AporteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Transactional
public class AporteService {

    private final AporteRepository aporteRepository;
    private final ParticipacionService participacionService;
    private final Clock clock;

    public AporteService(AporteRepository aporteRepository, ParticipacionService participacionService, Clock clock) {
        this.aporteRepository = aporteRepository;
        this.participacionService = participacionService;
        this.clock = clock;
    }

    public AporteResponse agregar(UUID rondaId, UUID usuarioId, CrearAporteRequest pedido) {
        Participacion participacion = participacionService.exigirParticipante(rondaId, usuarioId);
        if (participacion.getRonda().getEstado() != EstadoRonda.ABIERTA) {
            throw ParticipacionService.noDisponible();
        }
        return AporteResponse.de(aporteRepository.save(new Aporte(
                participacion, pedido.categoria(), pedido.descripcion().trim(), OffsetDateTime.now(clock))));
    }

    public void quitar(UUID rondaId, UUID usuarioId, UUID aporteId) {
        Participacion participacion = participacionService.exigirParticipante(rondaId, usuarioId);
        Aporte aporte = aporteRepository.findById(aporteId)
                .filter(a -> a.getParticipacion().getId().equals(participacion.getId()))
                .orElseThrow(() -> ApiException.noEncontrado("No existe ese aporte tuyo."));
        aporteRepository.delete(aporte);
    }
}
