package app.ronda.moderacion.controller;

import app.ronda.common.security.Sesion;
import app.ronda.moderacion.dto.CrearReporteRequest;
import app.ronda.moderacion.dto.ReporteCreadoResponse;
import app.ronda.moderacion.service.ReporteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReporteCreadoResponse crear(@AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody CrearReporteRequest pedido) {
        return reporteService.crear(Sesion.usuarioId(jwt), pedido);
    }
}
