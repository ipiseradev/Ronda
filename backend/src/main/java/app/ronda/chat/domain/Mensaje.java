package app.ronda.chat.domain;

import app.ronda.perfil.domain.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "mensaje")
public class Mensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "ronda_id")
    private UUID rondaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id")
    private Usuario autor;

    private String contenido;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Mensaje() {
    }

    public Mensaje(UUID rondaId, Usuario autor, String contenido, OffsetDateTime creadoEn) {
        this.rondaId = rondaId;
        this.autor = autor;
        this.contenido = contenido;
        this.creadoEn = creadoEn;
    }

    public UUID getId() {
        return id;
    }

    public UUID getRondaId() {
        return rondaId;
    }

    public Usuario getAutor() {
        return autor;
    }

    public String getContenido() {
        return contenido;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
