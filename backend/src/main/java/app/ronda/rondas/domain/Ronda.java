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

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * El cupo se ocupa con un update atómico (ver RondaRepository.ocuparLugar). Cualquier otro
 * cambio exige haber cargado la fila con lock (RondaRepository.buscarParaModificar).
 */
@Entity
@Table(name = "ronda")
public class Ronda {

    /** Mínimo de personas para considerarla confirmada. */
    public static final int MINIMO_CONFIRMADA = 4;

    private static final Duration CHAT_ABIERTO_DESPUES = Duration.ofHours(24);

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizador_id")
    private Usuario organizador;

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

    @Column(name = "chat_cierra_en")
    private OffsetDateTime chatCierraEn;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Ronda() {
    }

    /** Nace con un lugar ocupado: el de quien la organiza. */
    public Ronda(Usuario organizador, Lugar lugar, String titulo, String descripcion, OffsetDateTime inicio,
                 int duracionMin, int cupoMaximo, OffsetDateTime creadoEn) {
        this.organizador = organizador;
        this.lugar = lugar;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.cupoMaximo = (short) cupoMaximo;
        this.cupoOcupado = 1;
        this.estado = EstadoRonda.ABIERTA;
        this.creadoEn = creadoEn;
        reprogramar(inicio, duracionMin);
    }

    /** Mueve también el cierre del chat, que depende del horario. */
    public void reprogramar(OffsetDateTime nuevoInicio, int nuevaDuracionMin) {
        this.inicio = nuevoInicio;
        this.duracionMin = nuevaDuracionMin;
        this.chatCierraEn = getFin().plus(CHAT_ABIERTO_DESPUES);
    }

    public void liberarLugar() {
        if (cupoOcupado > 0) {
            cupoOcupado--;
        }
    }

    public void cancelar() {
        this.estado = EstadoRonda.CANCELADA;
    }

    public OffsetDateTime getFin() {
        return inicio.plusMinutes(duracionMin);
    }

    /** Todavía se puede editar, cancelar o cambiar quién va. */
    public boolean estaVigente(OffsetDateTime ahora) {
        return estado == EstadoRonda.ABIERTA && inicio.isAfter(ahora);
    }

    public boolean esOrganizador(UUID usuarioId) {
        return organizador.getId().equals(usuarioId);
    }

    public UUID getId() {
        return id;
    }

    public Usuario getOrganizador() {
        return organizador;
    }

    public Lugar getLugar() {
        return lugar;
    }

    public void setLugar(Lugar lugar) {
        this.lugar = lugar;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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

    public void setCupoMaximo(int cupoMaximo) {
        this.cupoMaximo = (short) cupoMaximo;
    }

    public Short getCupoOcupado() {
        return cupoOcupado;
    }

    public EstadoRonda getEstado() {
        return estado;
    }

    public OffsetDateTime getChatCierraEn() {
        return chatCierraEn;
    }
}
