package app.ronda.rondas.repository;

import app.ronda.rondas.domain.EstadoLugar;
import app.ronda.rondas.domain.Lugar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LugarRepository extends JpaRepository<Lugar, UUID> {

    List<Lugar> findByEstadoOrderByNombre(EstadoLugar estado);

    List<Lugar> findByEstadoAndCiudadIgnoreCaseOrderByNombre(EstadoLugar estado, String ciudad);
}
