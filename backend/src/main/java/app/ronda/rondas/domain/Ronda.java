package app.ronda.rondas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "ronda")
public class Ronda {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lugar_id")
    private Lugar lugar;

    private String titulo;

    private String descripcion;

    private OffsetDateTime inicio;

    @Column(name = "duracion_min")
    private Integer duracionMin;

    @Column(name = "cupo_maximo")
    private Short cupoMaximo;

    @Column(name = "cupo_ocupado")
    private Short cupoOcupado;

    @Enumerated(EnumType.STRING)
    private EstadoRonda estado;

    protected Ronda() {
    }

    public UUID getId() {
        return id;
    }

    public Lugar getLugar() {
        return lugar;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public OffsetDateTime getInicio() {
        return inicio;
    }

    public Integer getDuracionMin() {
        return duracionMin;
    }

    public Short getCupoMaximo() {
        return cupoMaximo;
    }

    public Short getCupoOcupado() {
        return cupoOcupado;
    }

    public EstadoRonda getEstado() {
        return estado;
    }
}
