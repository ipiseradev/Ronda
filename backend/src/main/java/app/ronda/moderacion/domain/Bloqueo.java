package app.ronda.moderacion.domain;

import app.ronda.perfil.domain.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/** Se inserta con BloqueoRepository.insertar; acá solo se lee. */
@Entity
@Table(name = "bloqueo")
public class Bloqueo {

    @EmbeddedId
    private BloqueoId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bloqueado_id", insertable = false, updatable = false)
    private Usuario bloqueado;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Bloqueo() {
    }

    public Usuario getBloqueado() {
        return bloqueado;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
