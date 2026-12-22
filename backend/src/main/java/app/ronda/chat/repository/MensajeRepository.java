package app.ronda.chat.repository;

import app.ronda.chat.domain.Mensaje;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** {@code ocultos}: autores con los que hay un bloqueo. El id desempata mensajes simultáneos. */
public interface MensajeRepository extends JpaRepository<Mensaje, UUID> {

    @Query("""
            SELECT m FROM Mensaje m JOIN FETCH m.autor
            WHERE m.rondaId = :rondaId AND m.autor.id NOT IN :ocultos
            ORDER BY m.creadoEn DESC, m.id DESC
            """)
    List<Mensaje> ultimos(@Param("rondaId") UUID rondaId, @Param("ocultos") Collection<UUID> ocultos, Limit limite);

    @Query("""
            SELECT m FROM Mensaje m JOIN FETCH m.autor
            WHERE m.rondaId = :rondaId AND m.autor.id NOT IN :ocultos
              AND (m.creadoEn < :fecha OR (m.creadoEn = :fecha AND m.id < :id))
            ORDER BY m.creadoEn DESC, m.id DESC
            """)
    List<Mensaje> anteriores(@Param("rondaId") UUID rondaId, @Param("ocultos") Collection<UUID> ocultos,
                             @Param("fecha") OffsetDateTime fecha, @Param("id") UUID id, Limit limite);

    @Query("""
            SELECT m FROM Mensaje m JOIN FETCH m.autor
            WHERE m.rondaId IN :rondaIds AND m.autor.id NOT IN :ocultos
              AND NOT EXISTS (
                  SELECT 1 FROM Mensaje n
                  WHERE n.rondaId = m.rondaId AND n.autor.id NOT IN :ocultos
                    AND (n.creadoEn > m.creadoEn OR (n.creadoEn = m.creadoEn AND n.id > m.id)))
            """)
    List<Mensaje> ultimoDeCada(@Param("rondaIds") Collection<UUID> rondaIds,
                               @Param("ocultos") Collection<UUID> ocultos);

    Optional<Mensaje> findByIdAndRondaId(UUID id, UUID rondaId);
}
