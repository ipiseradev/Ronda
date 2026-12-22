package app.ronda.moderacion.service;

import app.ronda.chat.domain.Mensaje;
import app.ronda.chat.service.ChatService;
import app.ronda.common.error.ApiException;
import app.ronda.moderacion.domain.EstadoReporte;
import app.ronda.moderacion.domain.Reporte;
import app.ronda.moderacion.dto.CrearReporteRequest;
import app.ronda.moderacion.dto.ReporteCreadoResponse;
import app.ronda.moderacion.dto.ReporteResponse;
import app.ronda.moderacion.repository.ReporteRepository;
import app.ronda.perfil.domain.Usuario;
import app.ronda.perfil.service.UsuarioService;
import app.ronda.rondas.service.ParticipacionService;
import app.ronda.rondas.service.RondaService;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReporteService {

    private static final int MAX_RESULTADOS = 100;

    private final ReporteRepository reporteRepository;
    private final UsuarioService usuarioService;
    private final RondaService rondaService;
    private final ParticipacionService participacionService;
    private final ChatService chatService;
    private final Clock clock;

    public ReporteService(ReporteRepository reporteRepository, UsuarioService usuarioService,
                          RondaService rondaService, ParticipacionService participacionService,
                          ChatService chatService, Clock clock) {
        this.reporteRepository = reporteRepository;
        this.usuarioService = usuarioService;
        this.rondaService = rondaService;
        this.participacionService = participacionService;
        this.chatService = chatService;
        this.clock = clock;
    }

    public ReporteCreadoResponse crear(UUID reportanteId, CrearReporteRequest pedido) {
        if (reportanteId.equals(pedido.usuarioReportadoId())) {
            throw ApiException.validacion("No podés reportarte.");
        }
        Usuario reportado = usuarioService.obtener(pedido.usuarioReportadoId());

        UUID rondaId = pedido.rondaId();
        Mensaje mensaje = null;
        if (pedido.mensajeId() != null) {
            mensaje = mensajeReportable(reportanteId, reportado.getId(), pedido.mensajeId());
            if (rondaId != null && !rondaId.equals(mensaje.getRondaId())) {
                throw ApiException.validacion("El mensaje no es de esa ronda.");
            }
            rondaId = mensaje.getRondaId();
        } else if (rondaId != null) {
            rondaService.exigirExistente(rondaId);
        }

        String detalle = pedido.detalle() == null || pedido.detalle().isBlank() ? null : pedido.detalle().trim();
        Reporte reporte = reporteRepository.save(new Reporte(usuarioService.obtener(reportanteId), reportado,
                rondaId, mensaje, pedido.motivo(), detalle, OffsetDateTime.now(clock)));
        return new ReporteCreadoResponse(reporte.getId(), reporte.getEstado().name());
    }

    /** Solo se reporta un mensaje de la persona indicada y de un chat en el que se estuvo. */
    private Mensaje mensajeReportable(UUID reportanteId, UUID reportadoId, UUID mensajeId) {
        return chatService.buscar(mensajeId)
                .filter(m -> m.getAutor().getId().equals(reportadoId))
                .filter(m -> participacionService.participoAlgunaVez(m.getRondaId(), reportanteId))
                .orElseThrow(() -> ApiException.noEncontrado("No existe ese mensaje."));
    }

    @Transactional(readOnly = true)
    public List<ReporteResponse> listar(EstadoReporte estado) {
        return reporteRepository.findByEstadoOrderByCreadoEnAsc(estado, Limit.of(MAX_RESULTADOS)).stream()
                .map(ReporteResponse::de).toList();
    }

    public ReporteResponse cambiarEstado(UUID moderadorId, UUID reporteId, EstadoReporte estado) {
        Reporte reporte = reporteRepository.findById(reporteId)
                .orElseThrow(() -> ApiException.noEncontrado("No existe ese reporte."));
        reporte.revisar(estado, usuarioService.obtener(moderadorId));
        return ReporteResponse.de(reporte);
    }
}
