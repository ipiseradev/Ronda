package app.ronda.rondas.controller;

import app.ronda.common.error.ApiException;
import app.ronda.common.security.Sesion;
import app.ronda.rondas.dto.CrearRondaRequest;
import app.ronda.rondas.dto.EditarRondaRequest;
import app.ronda.rondas.dto.RondaDetalleResponse;
import app.ronda.rondas.dto.RondaResumenResponse;
import app.ronda.rondas.dto.TipoMisRondas;
import app.ronda.rondas.service.RondaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class RondaController {

    private final RondaService rondaService;

    public RondaController(RondaService rondaService) {
        this.rondaService = rondaService;
    }

    @GetMapping("/rondas")
    public List<RondaResumenResponse> explorar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double radioKm,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta) {
        return rondaService.explorar(Sesion.usuarioIdOpcional(jwt), lat, lng, radioKm, desde, hasta);
    }

    @GetMapping("/rondas/{id}")
    public RondaDetalleResponse detalle(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return rondaService.detalle(id, Sesion.usuarioId(jwt));
    }

    @PostMapping("/rondas")
    @ResponseStatus(HttpStatus.CREATED)
    public RondaDetalleResponse crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CrearRondaRequest pedido) {
        return rondaService.crear(Sesion.usuarioId(jwt), pedido);
    }

    @PatchMapping("/rondas/{id}")
    public RondaDetalleResponse editar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                       @Valid @RequestBody EditarRondaRequest pedido) {
        return rondaService.editar(id, Sesion.usuarioId(jwt), pedido);
    }

    @PostMapping("/rondas/{id}/cancelar")
    public RondaDetalleResponse cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return rondaService.cancelar(id, Sesion.usuarioId(jwt));
    }

    @GetMapping("/me/rondas")
    public List<RondaResumenResponse> misRondas(@AuthenticationPrincipal Jwt jwt,
                                                @RequestParam(defaultValue = "proximas") String tipo) {
        TipoMisRondas tipoMisRondas;
        try {
            tipoMisRondas = TipoMisRondas.valueOf(tipo.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw ApiException.validacion("tipo debe ser proximas, pasadas u organizadas");
        }
        return rondaService.misRondas(Sesion.usuarioId(jwt), tipoMisRondas);
    }
}
