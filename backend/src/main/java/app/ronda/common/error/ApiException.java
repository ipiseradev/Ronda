package app.ronda.common.error;

import org.springframework.http.HttpStatus;

/** Error de negocio con el {@code codigo} que ve el cliente (ver docs/api.md). */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    public ApiException(HttpStatus status, String codigo, String mensaje) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCodigo() {
        return codigo;
    }

    public static ApiException validacion(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDACION", mensaje);
    }

    public static ApiException noAutenticado(String mensaje) {
        return new ApiException(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO", mensaje);
    }

    public static ApiException prohibido(String codigo, String mensaje) {
        return new ApiException(HttpStatus.FORBIDDEN, codigo, mensaje);
    }

    public static ApiException noEncontrado(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }

    public static ApiException conflicto(String codigo, String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, codigo, mensaje);
    }

    public static ApiException demasiadasSolicitudes() {
        return new ApiException(HttpStatus.TOO_MANY_REQUESTS, "DEMASIADAS_SOLICITUDES",
                "Demasiadas solicitudes. Probá de nuevo en un minuto.");
    }
}
