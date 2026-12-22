package app.ronda.rondas.service;

import app.ronda.common.error.ApiException;
import app.ronda.moderacion.service.BloqueoConsultas;
import app.ronda.perfil.service.UsuarioService;
import app.ronda.rondas.domain.Participacion;
import app.ronda.rondas.domain.RolParticipacion;
import app.ronda.rondas.domain.Ronda;
import app.ronda.rondas.repository.ParticipacionRepository;
import app.ronda.rondas.repository.RondaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Quién va a cada ronda. Siempre toma primero la fila de la ronda, así no hay deadlocks. */
@Service
@Transactional
public class ParticipacionService {

    private final ParticipacionRepository participacionRepository;
    private final RondaRepository rondaRepository;
    private final UsuarioService usuarioService;
    private final BloqueoConsultas bloqueos;
    private final Clock clock;

    public ParticipacionService(ParticipacionRepository participacionRepository, RondaRepository rondaRepository,
                                UsuarioService usuarioService, BloqueoConsultas bloqueos, Clock clock) {
        this.participacionRepository = participacionRepository;
        this.rondaRepository = rondaRepository;
        this.usuarioService = usuarioService;
        this.bloqueos = bloqueos;
        this.clock = clock;
    }

    /**
     * Primero ocupa el lugar, lo que deja la fila tomada; después valida. Si algo falla,
     * el rollback devuelve el lugar (ADR 0003).
     */
    public void anotarse(UUID rondaId, UUID usuarioId) {
        OffsetDateTime ahora = OffsetDateTime.now(clock);
        boolean ocupado = rondaRepository.ocuparLugar(rondaId, ahora) == 1;
        Ronda ronda = rondaRepository.findById(rondaId).orElseThrow(ParticipacionService::rondaInexistente);

        List<Participacion> activas = participacionRepository.activasDeRonda(rondaId);
        if (activas.stream().anyMatch(p -> p.getUsuario().getId().equals(usuarioId))) {
            throw ApiException.conflicto("YA_ANOTADO", "Ya estás en esta ronda.");
        }
        if (!ocupado) {
            throw ronda.estaVigente(ahora)
                    ? ApiException.conflicto("RONDA_LLENA", "La ronda ya está completa.")
                    : noDisponible();
        }
        Set<UUID> bloqueados = bloqueos.idsConBloqueo(usuarioId);
        if (bloqueados.contains(ronda.getOrganizador().getId())
                || activas.stream().anyMatch(p -> bloqueados.contains(p.getUsuario().getId()))) {
            throw ApiException.conflicto("CONFLICTO_DE_BLOQUEO", "No podés anotarte a esta ronda.");
        }
        participacionRepository.save(new Participacion(
                ronda, usuarioService.obtener(usuarioId), RolParticipacion.PARTICIPANTE, ahora));
    }

    public void bajarse(UUID rondaId, UUID usuarioId) {
        Ronda ronda = bloquearFila(rondaId);
        Participacion participacion = participacionRepository.activa(rondaId, usuarioId)
                .orElseThrow(ParticipacionService::noParticipante);
        if (ronda.esOrganizador(usuarioId)) {
            throw ApiException.conflicto("ORGANIZADOR_NO_PUEDE_BAJARSE",
                    "Organizás esta ronda: para no ir, cancelala.");
        }
        participacion.cancelar();
        ronda.liberarLugar();
    }

    /**
     * Tras un bloqueo, separa a las dos personas en las rondas futuras que comparten: sale la
     * bloqueada, salvo que organice la ronda; en ese caso sale quien bloqueó (ADR 0005).
     */
    public void separar(UUID bloqueadorId, UUID bloqueadoId) {
        OffsetDateTime ahora = OffsetDateTime.now(clock);
        Set<UUID> delBloqueado = new HashSet<>(participacionRepository.rondasFuturasDe(bloqueadoId, ahora));
        for (UUID rondaId : participacionRepository.rondasFuturasDe(bloqueadorId, ahora)) {
            if (delBloqueado.contains(rondaId)) {
                Ronda ronda = bloquearFila(rondaId);
                sacar(ronda, ronda.esOrganizador(bloqueadoId) ? bloqueadorId : bloqueadoId);
            }
        }
    }

    /** Al suspender una cuenta: cancela las rondas futuras que organiza y la saca del resto. */
    public void retirarDeRondasFuturas(UUID usuarioId) {
        for (UUID rondaId : participacionRepository.rondasFuturasDe(usuarioId, OffsetDateTime.now(clock))) {
            Ronda ronda = bloquearFila(rondaId);
            if (ronda.esOrganizador(usuarioId)) {
                ronda.cancelar();
            } else {
                sacar(ronda, usuarioId);
            }
        }
    }

    private void sacar(Ronda ronda, UUID usuarioId) {
        // Pudo bajarse mientras se esperaba el lock.
        participacionRepository.activa(ronda.getId(), usuarioId).ifPresent(p -> {
            p.cancelar();
            ronda.liberarLugar();
        });
    }

    /** Devuelve la participación activa o falla: es el control de acceso de aportes y chat. */
    @Transactional(readOnly = true)
    public Participacion exigirParticipante(UUID rondaId, UUID usuarioId) {
        return participacionRepository.activa(rondaId, usuarioId).orElseThrow(() ->
                rondaRepository.existsById(rondaId) ? noParticipante() : rondaInexistente());
    }

    @Transactional(readOnly = true)
    public List<Participacion> activasDeRonda(UUID rondaId) {
        return participacionRepository.activasDeRonda(rondaId);
    }

    @Transactional(readOnly = true)
    public List<Participacion> activasDeUsuario(UUID usuarioId) {
        return participacionRepository.activasDeUsuario(usuarioId);
    }

    /** Incluye a quien ya se bajó: puede reportar lo que pasó mientras estaba. */
    @Transactional(readOnly = true)
    public boolean participoAlgunaVez(UUID rondaId, UUID usuarioId) {
        return participacionRepository.existsByRondaIdAndUsuarioId(rondaId, usuarioId);
    }

    private Ronda bloquearFila(UUID rondaId) {
        return rondaRepository.buscarParaModificar(rondaId).orElseThrow(ParticipacionService::rondaInexistente);
    }

    static ApiException rondaInexistente() {
        return ApiException.noEncontrado("No existe esa ronda.");
    }

    static ApiException noDisponible() {
        return ApiException.conflicto("RONDA_NO_DISPONIBLE", "La ronda ya empezó o fue cancelada.");
    }

    private static ApiException noParticipante() {
        return ApiException.prohibido("NO_PARTICIPANTE", "Solo para quienes están anotados en la ronda.");
    }
}
