package app.ronda.rondas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Los campos ausentes no se tocan. {@code descripcion} vacía se borra. */
public record EditarRondaRequest(
        UUID lugarId,
        @Size(max = 80) @Pattern(regexp = "(?s).*\\S.*", message = "no puede estar vacío") String titulo,
        @Size(max = 500) String descripcion,
        OffsetDateTime inicio,
        @Min(30) @Max(480) Integer duracionMin,
        @Min(4) @Max(10) Integer cupoMaximo) {
}
