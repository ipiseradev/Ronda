package app.ronda.perfil.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Sin ningún dato de ubicación, a propósito (ADR 0004). */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "nombre_visible")
    private String nombreVisible;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    private String bio;

    @Column(name = "foto_url")
    private String fotoUrl;

    @Enumerated(EnumType.STRING)
    private RolUsuario rol;

    @Enumerated(EnumType.STRING)
    private EstadoUsuario estado;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected Usuario() {
    }

    public Usuario(String email, String passwordHash, String nombreVisible,
                   LocalDate fechaNacimiento, OffsetDateTime creadoEn) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.nombreVisible = nombreVisible;
        this.fechaNacimiento = fechaNacimiento;
        this.creadoEn = creadoEn;
        this.rol = RolUsuario.USUARIO;
        this.estado = EstadoUsuario.ACTIVO;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public void setNombreVisible(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getFotoUrl() {
        return fotoUrl;
    }

    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }

    public boolean estaActivo() {
        return estado == EstadoUsuario.ACTIVO;
    }

    public OffsetDateTime getCreadoEn() {
        return creadoEn;
    }
}
