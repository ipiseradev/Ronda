package app.ronda.moderacion.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BloquearRequest(@NotNull UUID usuarioId) {
}
