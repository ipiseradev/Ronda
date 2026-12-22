package app.ronda.auth.dto;

public record TokensResponse(String accessToken, String refreshToken, String tipo, long expiraEnSegundos) {
}
