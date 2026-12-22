package app.ronda.rondas.domain;

import app.ronda.perfil.domain.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "participacion")
public class Participacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ronda_id")
    private Ronda ronda;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    private RolParticipacion rol;

    @Enumerated(EnumType.STRING)
    private EstadoParticipacion estado;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Participacion() {
    }

    public Participacion(Ronda ronda, Usuario usuario, RolParticipacion rol, OffsetDateTime creadoEn) {
        this.ronda = ronda;
        this.usuario = usuario;
        this.rol = rol;
        this.creadoEn = creadoEn;
        this.estado = EstadoParticipacion.ACTIVA;
    }

    public void cancelar() {
        this.estado = EstadoParticipacion.CANCELADA;
    }

    public UUID getId() {
        return id;
    }

    public Ronda getRonda() {
        return ronda;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public RolParticipacion getRol() {
        return rol;
    }
}
