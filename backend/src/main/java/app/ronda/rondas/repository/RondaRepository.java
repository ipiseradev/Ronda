package app.ronda.rondas.repository;

import app.ronda.rondas.domain.EstadoLugar;
import app.ronda.rondas.domain.EstadoRonda;
import app.ronda.rondas.domain.Ronda;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RondaRepository extends JpaRepository<Ronda, UUID> {

    /** Deja afuera las rondas donde esté alguien con quien hay un bloqueo (ADR 0005). */
    @Query("""
            SELECT r FROM Ronda r
            JOIN FETCH r.lugar l
            WHERE r.estado = :estado
              AND l.estado = :estadoLugar
              AND r.inicio >= :desde
              AND r.inicio <= :hasta
              AND l.lat BETWEEN :latMin AND :latMax
              AND l.lng BETWEEN :lngMin AND :lngMax
              AND r.organizador.id NOT IN :bloqueados
              AND NOT EXISTS (
                  SELECT 1 FROM Participacion p
                  WHERE p.ronda = r
                    AND p.estado = app.ronda.rondas.domain.EstadoParticipacion.ACTIVA
                    AND p.usuario.id IN :bloqueados)
            ORDER BY r.inicio ASC, r.id ASC
            """)
    List<Ronda> buscarExplorables(
            @Param("estado") EstadoRonda estado,
            @Param("estadoLugar") EstadoLugar estadoLugar,
            @Param("desde") OffsetDateTime desde,
            @Param("hasta") OffsetDateTime hasta,
            @Param("latMin") BigDecimal latMin,
            @Param("latMax") BigDecimal latMax,
            @Param("lngMin") BigDecimal lngMin,
            @Param("lngMax") BigDecimal lngMax,
            @Param("bloqueados") Collection<UUID> bloqueados,
            Limit limite);

    /**
     * Toma la fila con lock hasta el fin de la transacción. Tiene que ser la primera carga
     * de la ronda en la transacción: si ya estaba en memoria, devolvería datos viejos.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Ronda r WHERE r.id = :id")
    Optional<Ronda> buscarParaModificar(@Param("id") UUID id);

    /** Ocupa un lugar solo si hay (ADR 0003). Devuelve 0 si no se pudo. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Ronda r SET r.cupoOcupado = r.cupoOcupado + 1
            WHERE r.id = :id
              AND r.estado = app.ronda.rondas.domain.EstadoRonda.ABIERTA
              AND r.inicio > :ahora
              AND r.cupoOcupado < r.cupoMaximo
            """)
    int ocuparLugar(@Param("id") UUID id, @Param("ahora") OffsetDateTime ahora);

    @Modifying
    @Query(value = """
            UPDATE ronda SET estado = 'FINALIZADA'
            WHERE estado = 'ABIERTA'
              AND inicio + make_interval(mins => duracion_min) <= :ahora
            """, nativeQuery = true)
    int finalizarTerminadas(@Param("ahora") OffsetDateTime ahora);
}
