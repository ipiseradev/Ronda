package app.ronda.moderacion.dto;

import app.ronda.moderacion.domain.Reporte;
import app.ronda.perfil.dto.UsuarioResumenResponse;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Para moderación. Incluye el texto del mensaje reportado: es lo único del chat que ven. */
public record ReporteResponse(
        UUID id,
        UsuarioResumenResponse reportante,
        UsuarioResumenResponse reportado,
        UUID rondaId,
        UUID mensajeId,
        String mensajeContenido,
        String motivo,
        String detalle,
        String estado,
        OffsetDateTime creadoEn) {

    public static ReporteResponse de(Reporte r) {
        var mensaje = r.getMensaje();
        return new ReporteResponse(r.getId(), UsuarioResumenResponse.de(r.getReportante()),
                UsuarioResumenResponse.de(r.getReportado()), r.getRondaId(),
                mensaje == null ? null : mensaje.getId(), mensaje == null ? null : mensaje.getContenido(),
                r.getMotivo().name(), r.getDetalle(), r.getEstado().name(), r.getCreadoEn());
    }
}
