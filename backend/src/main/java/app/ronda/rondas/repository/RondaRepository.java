package app.ronda.rondas.repository;

import app.ronda.rondas.domain.EstadoLugar;
import app.ronda.rondas.domain.EstadoRonda;
import app.ronda.rondas.domain.Ronda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface RondaRepository extends JpaRepository<Ronda, UUID> {

    @Query("""
            SELECT r FROM Ronda r
            JOIN FETCH r.lugar l
            WHERE r.estado = :estado
              AND l.estado = :estadoLugar
              AND r.inicio >= :desde
              AND r.inicio <= :hasta
            ORDER BY r.inicio ASC
            """)
    List<Ronda> buscarExplorables(
            @Param("estado") EstadoRonda estado,
            @Param("estadoLugar") EstadoLugar estadoLugar,
            @Param("desde") OffsetDateTime desde,
            @Param("hasta") OffsetDateTime hasta);
}
