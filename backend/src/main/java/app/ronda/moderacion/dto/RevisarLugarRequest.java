package app.ronda.moderacion.dto;

import app.ronda.rondas.domain.EstadoLugar;
import jakarta.validation.constraints.NotNull;

public record RevisarLugarRequest(@NotNull EstadoLugar estado) {
}
