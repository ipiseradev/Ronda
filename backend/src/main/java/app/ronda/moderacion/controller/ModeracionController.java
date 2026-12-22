package app.ronda.moderacion.controller;

import app.ronda.common.security.Sesion;
import app.ronda.moderacion.domain.EstadoReporte;
import app.ronda.moderacion.dto.CambiarEstadoReporteRequest;
import app.ronda.moderacion.dto.ReporteResponse;
import app.ronda.moderacion.dto.RevisarLugarRequest;
import app.ronda.moderacion.service.ReporteService;
import app.ronda.moderacion.service.SuspensionService;
import app.ronda.rondas.domain.EstadoLugar;
import app.ronda.rondas.dto.LugarResponse;
import app.ronda.rondas.service.LugarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** SecurityConfig restringe toda la ruta a MODERADOR y ADMIN. */
@RestController
@RequestMapping("/api/v1/moderacion")
public class ModeracionController {

    private final ReporteService reporteService;
    private final LugarService lugarService;
    private final SuspensionService suspensionService;

    public ModeracionController(ReporteService reporteService, LugarService lugarService,
                                SuspensionService suspensionService) {
        this.reporteService = reporteService;
        this.lugarService = lugarService;
        this.suspensionService = suspensionService;
    }

    @GetMapping("/reportes")
    public List<ReporteResponse> reportes(@RequestParam(defaultValue = "ABIERTO") EstadoReporte estado) {
        return reporteService.listar(estado);
    }

    @PatchMapping("/reportes/{id}")
    public ReporteResponse cambiarEstado(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                         @Valid @RequestBody CambiarEstadoReporteRequest pedido) {
        return reporteService.cambiarEstado(Sesion.usuarioId(jwt), id, pedido.estado());
    }

    @GetMapping("/lugares")
    public List<LugarResponse> lugares(@RequestParam(defaultValue = "PENDIENTE") EstadoLugar estado) {
        return lugarService.porEstado(estado);
    }

    @PatchMapping("/lugares/{id}")
    public LugarResponse revisarLugar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                      @Valid @RequestBody RevisarLugarRequest pedido) {
        return lugarService.revisar(Sesion.usuarioId(jwt), id, pedido.estado());
    }

    @PostMapping("/usuarios/{id}/suspender")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void suspender(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        suspensionService.suspender(Sesion.usuarioId(jwt), id);
    }

    @PostMapping("/usuarios/{id}/reactivar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reactivar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        suspensionService.reactivar(Sesion.usuarioId(jwt), id);
    }
}
