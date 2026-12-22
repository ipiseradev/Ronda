package app.ronda.moderacion.dto;

import app.ronda.moderacion.domain.EstadoReporte;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoReporteRequest(@NotNull EstadoReporte estado) {
}
