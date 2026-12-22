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

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "lugar")
public class Lugar {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String nombre;

    private String direccion;

    private String barrio;

    private String ciudad;

    private BigDecimal lat;

    private BigDecimal lng;

    @Enumerated(EnumType.STRING)
    private TipoLugar tipo;

    @Enumerated(EnumType.STRING)
    private EstadoLugar estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "propuesto_por")
    private Usuario propuestoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "revisado_por")
    private Usuario revisadoPor;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Lugar() {
    }

    /** Un lugar propuesto por alguien queda pendiente hasta que lo revise moderación. */
    public Lugar(String nombre, String direccion, String barrio, String ciudad, BigDecimal lat, BigDecimal lng,
                 TipoLugar tipo, Usuario propuestoPor, OffsetDateTime creadoEn) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.barrio = barrio;
        this.ciudad = ciudad;
        this.lat = lat;
        this.lng = lng;
        this.tipo = tipo;
        this.propuestoPor = propuestoPor;
        this.creadoEn = creadoEn;
        this.estado = EstadoLugar.PENDIENTE;
    }

    public void revisar(EstadoLugar resultado, Usuario moderador) {
        this.estado = resultado;
        this.revisadoPor = moderador;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getBarrio() {
        return barrio;
    }

    public String getCiudad() {
        return ciudad;
    }

    public BigDecimal getLat() {
        return lat;
    }

    public BigDecimal getLng() {
        return lng;
    }

    public TipoLugar getTipo() {
        return tipo;
    }

    public EstadoLugar getEstado() {
        return estado;
    }
}
