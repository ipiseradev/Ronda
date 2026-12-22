package app.ronda.rondas.dto;

import app.ronda.rondas.domain.Ronda;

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

    public static RondaResumenResponse de(Ronda r, Double distanciaKm) {
        return new RondaResumenResponse(r.getId(), r.getTitulo(), r.getDescripcion(), r.getInicio(),
                r.getDuracionMin(), r.getCupoMaximo(), r.getCupoOcupado(), r.getEstado().name(),
                LugarResumenResponse.de(r.getLugar()), distanciaKm);
    }
}
