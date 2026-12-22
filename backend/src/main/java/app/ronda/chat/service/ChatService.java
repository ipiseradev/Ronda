package app.ronda.chat.service;

import app.ronda.chat.domain.Mensaje;
import app.ronda.chat.dto.ChatResumenResponse;
import app.ronda.chat.dto.MensajeResponse;
import app.ronda.chat.repository.MensajeRepository;
import app.ronda.common.error.ApiException;
import app.ronda.common.limite.LimitadorDeSolicitudes;
import app.ronda.moderacion.service.BloqueoConsultas;
import app.ronda.perfil.domain.Usuario;
import app.ronda.rondas.domain.Participacion;
import app.ronda.rondas.domain.Ronda;
import app.ronda.rondas.service.ParticipacionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatService {

    private static final int LIMITE_MAXIMO = 100;

    private final MensajeRepository mensajeRepository;
    private final ParticipacionService participacionService;
    private final BloqueoConsultas bloqueos;
    private final LimitadorDeSolicitudes limitador;
    private final ApplicationEventPublisher eventos;
    private final Clock clock;
    private final int mensajesPorMinuto;

    public ChatService(MensajeRepository mensajeRepository, ParticipacionService participacionService,
                       BloqueoConsultas bloqueos, LimitadorDeSolicitudes limitador,
                       ApplicationEventPublisher eventos, Clock clock,
                       @Value("${ronda.limites.mensajes-por-minuto}") int mensajesPorMinuto) {
        this.mensajeRepository = mensajeRepository;
        this.participacionService = participacionService;
        this.bloqueos = bloqueos;
        this.limitador = limitador;
        this.eventos = eventos;
        this.clock = clock;
        this.mensajesPorMinuto = mensajesPorMinuto;
    }

    /** Del más nuevo al más viejo. {@code antesDe} es el id del mensaje más viejo ya recibido. */
    @Transactional(readOnly = true)
    public List<MensajeResponse> historial(UUID rondaId, UUID usuarioId, UUID antesDe, int limite) {
        if (limite < 1 || limite > LIMITE_MAXIMO) {
            throw ApiException.validacion("limite debe estar entre 1 y " + LIMITE_MAXIMO);
        }
        participacionService.exigirParticipante(rondaId, usuarioId);
        Set<UUID> ocultos = bloqueos.idsConBloqueo(usuarioId);
        List<Mensaje> mensajes;
        if (antesDe == null) {
            mensajes = mensajeRepository.ultimos(rondaId, ocultos, Limit.of(limite));
        } else {
            Mensaje cursor = mensajeRepository.findByIdAndRondaId(antesDe, rondaId)
                    .orElseThrow(() -> ApiException.validacion("antesDe no es un mensaje de esta ronda"));
            mensajes = mensajeRepository.anteriores(
                    rondaId, ocultos, cursor.getCreadoEn(), cursor.getId(), Limit.of(limite));
        }
        return mensajes.stream().map(MensajeResponse::de).toList();
    }

    public MensajeResponse enviar(UUID rondaId, UUID usuarioId, String contenido) {
        limitador.consumir("mensajes:" + usuarioId, mensajesPorMinuto);
        Participacion participacion = participacionService.exigirParticipante(rondaId, usuarioId);
        // Postgres guarda microsegundos: se trunca para devolver lo mismo que queda guardado.
        OffsetDateTime ahora = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        if (!estaAbierto(participacion.getRonda(), ahora)) {
            throw ApiException.prohibido("CHAT_CERRADO", "El chat de esta ronda ya cerró.");
        }
        MensajeResponse mensaje = MensajeResponse.de(mensajeRepository.save(
                new Mensaje(rondaId, participacion.getUsuario(), contenido.trim(), ahora)));

        Set<UUID> bloqueados = bloqueos.idsConBloqueo(usuarioId);
        List<UUID> destinatarios = participacionService.activasDeRonda(rondaId).stream()
                .map(Participacion::getUsuario)
                .filter(Usuario::estaActivo)
                .map(Usuario::getId)
                .filter(id -> !bloqueados.contains(id))
                .toList();
        eventos.publishEvent(new MensajeEnviado(mensaje, destinatarios));
        return mensaje;
    }

    /** Primero los de actividad más reciente; sin mensajes, cuenta el inicio de la ronda. */
    @Transactional(readOnly = true)
    public List<ChatResumenResponse> misChats(UUID usuarioId) {
        List<Ronda> rondas = participacionService.activasDeUsuario(usuarioId).stream()
                .map(Participacion::getRonda).toList();
        Map<UUID, MensajeResponse> ultimos = mensajeRepository
                .ultimoDeCada(rondas.stream().map(Ronda::getId).toList(), bloqueos.idsConBloqueo(usuarioId))
                .stream().map(MensajeResponse::de)
                .collect(Collectors.toMap(MensajeResponse::rondaId, Function.identity()));
        OffsetDateTime ahora = OffsetDateTime.now(clock);
        return rondas.stream()
                .map(r -> new ChatResumenResponse(r.getId(), r.getTitulo(), r.getInicio(), r.getEstado().name(),
                        r.getChatCierraEn(), estaAbierto(r, ahora), ultimos.get(r.getId())))
                .sorted(Comparator.comparing(ChatService::ultimaActividad).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<Mensaje> buscar(UUID mensajeId) {
        return mensajeRepository.findById(mensajeId);
    }

    private static OffsetDateTime ultimaActividad(ChatResumenResponse chat) {
        return chat.ultimoMensaje() != null ? chat.ultimoMensaje().creadoEn() : chat.inicio();
    }

    private static boolean estaAbierto(Ronda ronda, OffsetDateTime ahora) {
        return ahora.isBefore(ronda.getChatCierraEn());
    }
}
