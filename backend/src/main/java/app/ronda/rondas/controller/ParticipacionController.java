package app.ronda.rondas.controller;

import app.ronda.common.security.Sesion;
import app.ronda.rondas.dto.AporteResponse;
import app.ronda.rondas.dto.CrearAporteRequest;
import app.ronda.rondas.dto.RondaDetalleResponse;
import app.ronda.rondas.service.AporteService;
import app.ronda.rondas.service.ParticipacionService;
import app.ronda.rondas.service.RondaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rondas/{rondaId}")
public class ParticipacionController {

    private final ParticipacionService participacionService;
    private final AporteService aporteService;
    private final RondaService rondaService;

    public ParticipacionController(ParticipacionService participacionService, AporteService aporteService,
                                   RondaService rondaService) {
        this.participacionService = participacionService;
        this.aporteService = aporteService;
        this.rondaService = rondaService;
    }

    @PostMapping("/participaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public RondaDetalleResponse anotarse(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID rondaId) {
        UUID usuarioId = Sesion.usuarioId(jwt);
        participacionService.anotarse(rondaId, usuarioId);
        return rondaService.detalle(rondaId, usuarioId);
    }

    @DeleteMapping("/participaciones/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void bajarse(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID rondaId) {
        participacionService.bajarse(rondaId, Sesion.usuarioId(jwt));
    }

    @GetMapping("/aportes")
    public List<AporteResponse> aportes(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID rondaId) {
        return rondaService.aportes(rondaId, Sesion.usuarioId(jwt));
    }

    @PostMapping("/aportes")
    @ResponseStatus(HttpStatus.CREATED)
    public AporteResponse agregarAporte(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID rondaId,
                                        @Valid @RequestBody CrearAporteRequest pedido) {
        return aporteService.agregar(rondaId, Sesion.usuarioId(jwt), pedido);
    }

    @DeleteMapping("/aportes/{aporteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarAporte(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID rondaId,
                             @PathVariable UUID aporteId) {
        aporteService.quitar(rondaId, Sesion.usuarioId(jwt), aporteId);
    }
}
