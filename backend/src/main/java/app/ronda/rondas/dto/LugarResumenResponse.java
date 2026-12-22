package app.ronda.rondas.dto;

import app.ronda.rondas.domain.Lugar;

import java.math.BigDecimal;
import java.util.UUID;

public record LugarResumenResponse(
        UUID id,
        String nombre,
        String barrio,
        String ciudad,
        BigDecimal lat,
        BigDecimal lng) {

    public static LugarResumenResponse de(Lugar l) {
        return new LugarResumenResponse(l.getId(), l.getNombre(), l.getBarrio(), l.getCiudad(),
                l.getLat(), l.getLng());
    }
}
