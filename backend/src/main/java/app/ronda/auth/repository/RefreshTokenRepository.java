package app.ronda.auth.repository;

import app.ronda.auth.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** Atómico: de dos usos simultáneos del mismo token, solo uno obtiene 1. */
    @Modifying
    @Query("UPDATE RefreshToken t SET t.revocado = true WHERE t.tokenHash = :hash AND t.revocado = false")
    int revocar(@Param("hash") String hash);

    @Modifying
    @Query("UPDATE RefreshToken t SET t.revocado = true WHERE t.usuarioId = :usuarioId AND t.revocado = false")
    int revocarTodos(@Param("usuarioId") UUID usuarioId);

    @Modifying
    @Query("DELETE FROM RefreshToken t WHERE t.expiraEn < :limite")
    int borrarVencidos(@Param("limite") OffsetDateTime limite);
}
