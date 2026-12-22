package app.ronda.moderacion.dto;

import app.ronda.moderacion.domain.MotivoReporte;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CrearReporteRequest(
        @NotNull UUID usuarioReportadoId,
        UUID rondaId,
        UUID mensajeId,
        @NotNull MotivoReporte motivo,
        @Size(max = 1000) String detalle) {
}
