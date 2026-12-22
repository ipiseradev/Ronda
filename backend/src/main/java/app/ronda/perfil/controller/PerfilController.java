package app.ronda.perfil.controller;

import app.ronda.common.security.Sesion;
import app.ronda.perfil.dto.EditarPerfilRequest;
import app.ronda.perfil.dto.MiPerfilResponse;
import app.ronda.perfil.dto.PerfilPublicoResponse;
import app.ronda.perfil.service.PerfilService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping("/me")
    public MiPerfilResponse miPerfil(@AuthenticationPrincipal Jwt jwt) {
        return perfilService.miPerfil(Sesion.usuarioId(jwt));
    }

    @PatchMapping("/me")
    public MiPerfilResponse editar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EditarPerfilRequest pedido) {
        return perfilService.editar(Sesion.usuarioId(jwt), pedido);
    }

    @GetMapping("/usuarios/{id}")
    public PerfilPublicoResponse perfilPublico(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return perfilService.perfilPublico(Sesion.usuarioId(jwt), id);
    }
}
