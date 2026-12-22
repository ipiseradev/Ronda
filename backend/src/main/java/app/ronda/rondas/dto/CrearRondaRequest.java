package app.ronda.rondas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CrearRondaRequest(
        @NotNull UUID lugarId,
        @NotBlank @Size(max = 80) String titulo,
        @Size(max = 500) String descripcion,
        @NotNull OffsetDateTime inicio,
        @NotNull @Min(30) @Max(480) Integer duracionMin,
        @NotNull @Min(4) @Max(10) Integer cupoMaximo) {
}
