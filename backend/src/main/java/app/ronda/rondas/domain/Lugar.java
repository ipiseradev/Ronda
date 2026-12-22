package app.ronda.rondas.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "lugar")
public class Lugar {

    @Id
    private UUID id;

    private String nombre;

    private String barrio;

    private String ciudad;

    private BigDecimal lat;

    private BigDecimal lng;

    @Enumerated(EnumType.STRING)
    private TipoLugar tipo;

    @Enumerated(EnumType.STRING)
    private EstadoLugar estado;

    protected Lugar() {
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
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
