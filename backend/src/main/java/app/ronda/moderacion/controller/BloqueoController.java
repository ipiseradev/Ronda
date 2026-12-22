package app.ronda.moderacion.controller;

import app.ronda.common.security.Sesion;
import app.ronda.moderacion.dto.BloquearRequest;
import app.ronda.moderacion.dto.BloqueoResponse;
import app.ronda.moderacion.service.BloqueoService;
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
@RequestMapping("/api/v1")
public class BloqueoController {

    private final BloqueoService bloqueoService;

    public BloqueoController(BloqueoService bloqueoService) {
        this.bloqueoService = bloqueoService;
    }

    @PostMapping("/bloqueos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void bloquear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BloquearRequest pedido) {
        bloqueoService.bloquear(Sesion.usuarioId(jwt), pedido.usuarioId());
    }

    @DeleteMapping("/bloqueos/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desbloquear(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID usuarioId) {
        bloqueoService.desbloquear(Sesion.usuarioId(jwt), usuarioId);
    }

    @GetMapping("/me/bloqueos")
    public List<BloqueoResponse> misBloqueos(@AuthenticationPrincipal Jwt jwt) {
        return bloqueoService.misBloqueos(Sesion.usuarioId(jwt));
    }
}
