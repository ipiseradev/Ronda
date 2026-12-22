package app.ronda.rondas.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** {@code confirmada}: ya hay al menos 4 personas. */
public record RondaDetalleResponse(
        UUID id,
        String titulo,
        String descripcion,
        OffsetDateTime inicio,
        Integer duracionMin,
        Short cupoMaximo,
        Short cupoOcupado,
        String estado,
        boolean confirmada,
        OffsetDateTime chatCierraEn,
        LugarResponse lugar,
        List<ParticipanteResponse> participantes,
        List<AporteResponse> aportes,
        boolean soyParticipante,
        boolean soyOrganizador) {
}
