package app.ronda.rondas.repository;

import app.ronda.rondas.domain.Aporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AporteRepository extends JpaRepository<Aporte, UUID> {

    @Query("""
            SELECT a FROM Aporte a JOIN FETCH a.participacion p JOIN FETCH p.usuario
            WHERE p.ronda.id = :rondaId
              AND p.estado = app.ronda.rondas.domain.EstadoParticipacion.ACTIVA
            ORDER BY a.creadoEn, a.id
            """)
    List<Aporte> deRonda(@Param("rondaId") UUID rondaId);
}
