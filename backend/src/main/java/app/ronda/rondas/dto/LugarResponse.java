package app.ronda.rondas.dto;

import app.ronda.rondas.domain.Lugar;

import java.math.BigDecimal;
import java.util.UUID;

public record LugarResponse(
        UUID id,
        String nombre,
        String direccion,
        String barrio,
        String ciudad,
        BigDecimal lat,
        BigDecimal lng,
        String tipo,
        String estado) {

    public static LugarResponse de(Lugar l) {
        return new LugarResponse(l.getId(), l.getNombre(), l.getDireccion(), l.getBarrio(), l.getCiudad(),
                l.getLat(), l.getLng(), l.getTipo().name(), l.getEstado().name());
    }
}
