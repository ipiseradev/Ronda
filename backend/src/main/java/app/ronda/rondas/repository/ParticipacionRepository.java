package app.ronda.rondas.repository;

import app.ronda.rondas.domain.Participacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ParticipacionRepository extends JpaRepository<Participacion, UUID> {

    @Query("""
            SELECT p FROM Participacion p JOIN FETCH p.usuario
            WHERE p.ronda.id = :rondaId
              AND p.estado = app.ronda.rondas.domain.EstadoParticipacion.ACTIVA
            ORDER BY p.creadoEn, p.id
            """)
    List<Participacion> activasDeRonda(@Param("rondaId") UUID rondaId);

    @Query("""
            SELECT p FROM Participacion p
            WHERE p.ronda.id = :rondaId AND p.usuario.id = :usuarioId
              AND p.estado = app.ronda.rondas.domain.EstadoParticipacion.ACTIVA
            """)
    Optional<Participacion> activa(@Param("rondaId") UUID rondaId, @Param("usuarioId") UUID usuarioId);

    @Query("""
            SELECT p FROM Participacion p JOIN FETCH p.ronda r JOIN FETCH r.lugar
            WHERE p.usuario.id = :usuarioId
              AND p.estado = app.ronda.rondas.domain.EstadoParticipacion.ACTIVA
            ORDER BY r.inicio, r.id
            """)
    List<Participacion> activasDeUsuario(@Param("usuarioId") UUID usuarioId);

    @Query("""
            SELECT p.ronda.id FROM Participacion p
            WHERE p.usuario.id = :usuarioId
              AND p.estado = app.ronda.rondas.domain.EstadoParticipacion.ACTIVA
              AND p.ronda.estado = app.ronda.rondas.domain.EstadoRonda.ABIERTA
              AND p.ronda.inicio > :ahora
            ORDER BY p.ronda.id
            """)
    List<UUID> rondasFuturasDe(@Param("usuarioId") UUID usuarioId, @Param("ahora") OffsetDateTime ahora);

    boolean existsByRondaIdAndUsuarioId(UUID rondaId, UUID usuarioId);
}
