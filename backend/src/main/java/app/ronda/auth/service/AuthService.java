package app.ronda.auth.service;

import app.ronda.auth.dto.LoginRequest;
import app.ronda.auth.dto.RegistroRequest;
import app.ronda.auth.dto.TokensResponse;
import app.ronda.common.error.ApiException;
import app.ronda.perfil.domain.Usuario;
import app.ronda.perfil.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.ZoneId;

@Service
public class AuthService {

    private static final int EDAD_MINIMA = 18;
    private static final int MAX_BYTES_BCRYPT = 72;
    private static final LocalDate NACIMIENTO_MINIMO = LocalDate.of(1900, 1, 1);
    private static final ZoneId BUENOS_AIRES = ZoneId.of("America/Argentina/Buenos_Aires");

    private final UsuarioService usuarioService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String hashSenuelo;

    public AuthService(UsuarioService usuarioService, TokenService tokenService,
                       PasswordEncoder passwordEncoder, Clock clock) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.hashSenuelo = passwordEncoder.encode("senuelo");
    }

    @Transactional
    public TokensResponse registrar(RegistroRequest pedido) {
        validarEdad(pedido.fechaNacimiento());
        if (pedido.password().getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_BCRYPT) {
            throw ApiException.validacion("La contraseña es demasiado larga.");
        }
        Usuario usuario = usuarioService.crear(new Usuario(
                UsuarioService.normalizarEmail(pedido.email()),
                passwordEncoder.encode(pedido.password()),
                pedido.nombreVisible().trim(),
                pedido.fechaNacimiento(),
                OffsetDateTime.now(clock)));
        return tokenService.emitir(usuario);
    }

    public TokensResponse login(LoginRequest pedido) {
        Usuario usuario = usuarioService.buscarPorEmail(pedido.email()).orElse(null);
        // Se compara siempre contra un hash: el tiempo de respuesta no revela si el email existe.
        String hash = usuario != null ? usuario.getPasswordHash() : hashSenuelo;
        boolean coincide = passwordEncoder.matches(pedido.password(), hash);
        if (usuario == null || !coincide) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS",
                    "Email o contraseña incorrectos.");
        }
        if (!usuario.estaActivo()) {
            throw ApiException.prohibido("CUENTA_SUSPENDIDA", "Tu cuenta está suspendida.");
        }
        return tokenService.emitir(usuario);
    }

    private void validarEdad(LocalDate nacimiento) {
        LocalDate hoy = LocalDate.now(clock.withZone(BUENOS_AIRES));
        if (nacimiento.isBefore(NACIMIENTO_MINIMO) || nacimiento.isAfter(hoy)) {
            throw ApiException.validacion("La fecha de nacimiento no es válida.");
        }
        if (Period.between(nacimiento, hoy).getYears() < EDAD_MINIMA) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MENOR_DE_EDAD", "Tenés que ser mayor de 18 años.");
        }
    }
}
