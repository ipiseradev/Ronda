package app.ronda.rondas.dto;

import app.ronda.rondas.domain.TipoLugar;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProponerLugarRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 200) String direccion,
        @Size(max = 80) String barrio,
        @NotBlank @Size(max = 80) String ciudad,
        @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal lat,
        @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal lng,
        @NotNull TipoLugar tipo) {
}
