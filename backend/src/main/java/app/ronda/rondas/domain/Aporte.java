package app.ronda.rondas.domain;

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
@Table(name = "aporte")
public class Aporte {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participacion_id")
    private Participacion participacion;

    @Enumerated(EnumType.STRING)
    private CategoriaAporte categoria;

    private String descripcion;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Aporte() {
    }

    public Aporte(Participacion participacion, CategoriaAporte categoria, String descripcion,
                  OffsetDateTime creadoEn) {
        this.participacion = participacion;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.creadoEn = creadoEn;
    }

    public UUID getId() {
        return id;
    }

    public Participacion getParticipacion() {
        return participacion;
    }

    public CategoriaAporte getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
