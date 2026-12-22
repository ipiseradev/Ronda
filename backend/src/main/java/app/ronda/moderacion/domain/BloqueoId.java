package app.ronda.moderacion.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record BloqueoId(
        @Column(name = "bloqueador_id") UUID bloqueadorId,
        @Column(name = "bloqueado_id") UUID bloqueadoId) implements Serializable {
}
