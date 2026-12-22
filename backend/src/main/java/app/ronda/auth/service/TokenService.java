package app.ronda.auth.service;

import app.ronda.auth.domain.RefreshToken;
import app.ronda.auth.dto.TokensResponse;
import app.ronda.auth.repository.RefreshTokenRepository;
import app.ronda.common.error.ApiException;
import app.ronda.common.security.SecurityConfig;
import app.ronda.perfil.domain.Usuario;
import app.ronda.perfil.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/** Emite, rota y revoca tokens (ADR 0002). */
@Service
@Transactional
public class TokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioService usuarioService;
    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final Duration duracionAccess;
    private final Duration duracionRefresh;
    private final SecureRandom random = new SecureRandom();

    public TokenService(RefreshTokenRepository refreshTokenRepository, UsuarioService usuarioService,
                        JwtEncoder jwtEncoder, Clock clock,
                        @Value("${ronda.jwt.duracion-access}") Duration duracionAccess,
                        @Value("${ronda.jwt.duracion-refresh}") Duration duracionRefresh) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.usuarioService = usuarioService;
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.duracionAccess = duracionAccess;
        this.duracionRefresh = duracionRefresh;
    }

    public TokensResponse emitir(Usuario usuario) {
        Instant ahora = clock.instant();
        var claims = JwtClaimsSet.builder()
                .issuer(SecurityConfig.EMISOR)
                .subject(usuario.getId().toString())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracionAccess))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String access = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        OffsetDateTime creado = OffsetDateTime.now(clock);
        refreshTokenRepository.save(
                new RefreshToken(usuario.getId(), hash(refresh), creado, creado.plus(duracionRefresh)));

        return new TokensResponse(access, refresh, "Bearer", duracionAccess.toSeconds());
    }

    /**
     * Cambia un refresh token por un par nuevo. Si llega uno ya usado, puede ser robado:
     * se cierran todas las sesiones de la cuenta. Eso debe persistir aunque responda 401,
     * por eso {@code noRollbackFor}.
     */
    @Transactional(noRollbackFor = ApiException.class)
    public TokensResponse rotar(String refresh) {
        String hash = hash(refresh);
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash).orElseThrow(TokenService::invalido);
        if (token.getExpiraEn().isBefore(OffsetDateTime.now(clock))) {
            throw invalido();
        }
        if (refreshTokenRepository.revocar(hash) == 0) {
            refreshTokenRepository.revocarTodos(token.getUsuarioId());
            throw invalido();
        }
        Usuario usuario = usuarioService.obtener(token.getUsuarioId());
        if (!usuario.estaActivo()) {
            throw invalido();
        }
        return emitir(usuario);
    }

    public void revocar(String refresh) {
        refreshTokenRepository.revocar(hash(refresh));
    }

    public void revocarTodos(UUID usuarioId) {
        refreshTokenRepository.revocarTodos(usuarioId);
    }

    @Scheduled(cron = "0 30 4 * * *")
    public void borrarVencidos() {
        refreshTokenRepository.borrarVencidos(OffsetDateTime.now(clock));
    }

    private static ApiException invalido() {
        return ApiException.noAutenticado("La sesión venció. Iniciá sesión de nuevo.");
    }

    /** SHA-256 alcanza: el token tiene 256 bits aleatorios, no es una contraseña. */
    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
