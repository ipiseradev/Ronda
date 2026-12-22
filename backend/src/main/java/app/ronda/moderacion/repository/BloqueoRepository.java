package app.ronda.moderacion.repository;

import app.ronda.moderacion.domain.Bloqueo;
import app.ronda.moderacion.domain.BloqueoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface BloqueoRepository extends JpaRepository<Bloqueo, BloqueoId> {

    /** Idempotente: bloquear dos veces no es un error. */
    @Modifying
    @Query(value = """
            INSERT INTO bloqueo (bloqueador_id, bloqueado_id, creado_en)
            VALUES (:bloqueador, :bloqueado, :ahora)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    void insertar(@Param("bloqueador") UUID bloqueador, @Param("bloqueado") UUID bloqueado,
                  @Param("ahora") OffsetDateTime ahora);

    @Modifying
    @Query("DELETE FROM Bloqueo b WHERE b.id.bloqueadorId = :bloqueador AND b.id.bloqueadoId = :bloqueado")
    void borrar(@Param("bloqueador") UUID bloqueador, @Param("bloqueado") UUID bloqueado);

    @Query("SELECT b.id.bloqueadoId FROM Bloqueo b WHERE b.id.bloqueadorId = :usuario")
    List<UUID> bloqueadosPor(@Param("usuario") UUID usuario);

    @Query("SELECT b.id.bloqueadorId FROM Bloqueo b WHERE b.id.bloqueadoId = :usuario")
    List<UUID> bloquearonA(@Param("usuario") UUID usuario);

    @Query("""
            SELECT b FROM Bloqueo b JOIN FETCH b.bloqueado
            WHERE b.id.bloqueadorId = :usuario
            ORDER BY b.creadoEn DESC
            """)
    List<Bloqueo> listar(@Param("usuario") UUID usuario);
}
