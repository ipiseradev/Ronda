package app.ronda.rondas.dto;

import java.util.UUID;

public record LugarResumenResponse(
        UUID id,
        String nombre,
        String barrio,
        String ciudad) {
}
