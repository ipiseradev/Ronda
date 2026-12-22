package app.ronda.auth.controller;

import app.ronda.auth.dto.LoginRequest;
import app.ronda.auth.dto.RefreshRequest;
import app.ronda.auth.dto.RegistroRequest;
import app.ronda.auth.dto.TokensResponse;
import app.ronda.auth.service.AuthService;
import app.ronda.auth.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public TokensResponse registrar(@Valid @RequestBody RegistroRequest pedido) {
        return authService.registrar(pedido);
    }

    @PostMapping("/login")
    public TokensResponse login(@Valid @RequestBody LoginRequest pedido) {
        return authService.login(pedido);
    }

    @PostMapping("/refresh")
    public TokensResponse refresh(@Valid @RequestBody RefreshRequest pedido) {
        return tokenService.rotar(pedido.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest pedido) {
        tokenService.revocar(pedido.refreshToken());
    }
}
