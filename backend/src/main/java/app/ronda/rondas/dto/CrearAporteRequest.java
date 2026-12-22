package app.ronda.rondas.dto;

import app.ronda.rondas.domain.CategoriaAporte;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearAporteRequest(
        @NotNull CategoriaAporte categoria,
        @NotBlank @Size(max = 120) String descripcion) {
}
