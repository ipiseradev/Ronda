package app.ronda.rondas.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RondaResumenResponse(
        UUID id,
        String titulo,
        String descripcion,
        OffsetDateTime inicio,
        Integer duracionMin,
        Short cupoMaximo,
        Short cupoOcupado,
        String estado,
        LugarResumenResponse lugar,
        Double distanciaKm) {
}
