package app.ronda.moderacion.repository;

import app.ronda.moderacion.domain.EstadoReporte;
import app.ronda.moderacion.domain.Reporte;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReporteRepository extends JpaRepository<Reporte, UUID> {

    @EntityGraph(attributePaths = {"reportante", "reportado", "mensaje"})
    List<Reporte> findByEstadoOrderByCreadoEnAsc(EstadoReporte estado, Limit limite);
}
