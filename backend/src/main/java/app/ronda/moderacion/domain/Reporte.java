package app.ronda.moderacion.domain;

import app.ronda.chat.domain.Mensaje;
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
@Table(name = "reporte")
public class Reporte {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reportante_id")
    private Usuario reportante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_reportado_id")
    private Usuario reportado;

    @Column(name = "ronda_id")
    private UUID rondaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mensaje_id")
    private Mensaje mensaje;

    @Enumerated(EnumType.STRING)
    private MotivoReporte motivo;

    private String detalle;

    @Enumerated(EnumType.STRING)
    private EstadoReporte estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisado_por")
    private Usuario revisadoPor;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Reporte() {
    }

    public Reporte(Usuario reportante, Usuario reportado, UUID rondaId, Mensaje mensaje,
                   MotivoReporte motivo, String detalle, OffsetDateTime creadoEn) {
        this.reportante = reportante;
        this.reportado = reportado;
        this.rondaId = rondaId;
        this.mensaje = mensaje;
        this.motivo = motivo;
        this.detalle = detalle;
        this.creadoEn = creadoEn;
        this.estado = EstadoReporte.ABIERTO;
    }

    public void revisar(EstadoReporte nuevoEstado, Usuario moderador) {
        this.estado = nuevoEstado;
        this.revisadoPor = moderador;
    }

    public UUID getId() {
        return id;
    }

    public Usuario getReportante() {
        return reportante;
    }

    public Usuario getReportado() {
        return reportado;
    }

    public UUID getRondaId() {
        return rondaId;
    }

    public Mensaje getMensaje() {
        return mensaje;
    }

    public MotivoReporte getMotivo() {
        return motivo;
    }

    public String getDetalle() {
        return detalle;
    }

    public EstadoReporte getEstado() {
        return estado;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
