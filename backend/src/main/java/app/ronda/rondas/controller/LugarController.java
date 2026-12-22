package app.ronda.rondas.controller;

import app.ronda.common.security.Sesion;
import app.ronda.rondas.dto.LugarResponse;
import app.ronda.rondas.dto.ProponerLugarRequest;
import app.ronda.rondas.service.LugarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/lugares")
public class LugarController {

    private final LugarService lugarService;

    public LugarController(LugarService lugarService) {
        this.lugarService = lugarService;
    }

    @GetMapping
    public List<LugarResponse> aprobados(@RequestParam(required = false) String ciudad) {
        return lugarService.aprobados(ciudad);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LugarResponse proponer(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ProponerLugarRequest pedido) {
        return lugarService.proponer(Sesion.usuarioId(jwt), pedido);
    }
}
