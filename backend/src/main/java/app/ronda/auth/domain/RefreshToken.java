package app.ronda.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Solo se guarda el hash: con la base no alcanza para usar una sesión ajena. */
@Entity
@Table(name = "refresh_token")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "token_hash")
    private String tokenHash;

    @Column(name = "expira_en")
    private OffsetDateTime expiraEn;

    private boolean revocado;

    @Column(name = "creado_en")
    private OffsetDateTime creadoEn;

    protected RefreshToken() {
    }

    public RefreshToken(UUID usuarioId, String tokenHash, OffsetDateTime creadoEn, OffsetDateTime expiraEn) {
        this.usuarioId = usuarioId;
        this.tokenHash = tokenHash;
        this.creadoEn = creadoEn;
        this.expiraEn = expiraEn;
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    public boolean isRevocado() {
        return revocado;
    }

    public OffsetDateTime getExpiraEn() {
        return expiraEn;
    }
}
