package app.ronda.common.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.TreeMap;

/** Todos los errores salen como {@code application/problem+json} con un {@code codigo}. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemDetail> manejarApi(ApiException ex) {
        var respuesta = ResponseEntity.status(ex.getStatus());
        if (ex.getStatus() == HttpStatus.UNAUTHORIZED) {
            respuesta.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        if (ex.getStatus() == HttpStatus.TOO_MANY_REQUESTS) {
            respuesta.header(HttpHeaders.RETRY_AFTER, "60");
        }
        return respuesta.body(problema(ex.getStatus(), ex.getCodigo(), ex.getMessage()));
    }

    /** Última barrera: una constraint de la base rechazó algo que el servicio dejó pasar. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> manejarIntegridad(DataIntegrityViolationException ex) {
        log.warn("La base rechazó la operación", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problema(HttpStatus.CONFLICT,
                "CONFLICTO", "La operación entra en conflicto con el estado actual."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> manejarInesperado(Exception ex) {
        log.error("Error inesperado", ex);
        return ResponseEntity.internalServerError().body(problema(HttpStatus.INTERNAL_SERVER_ERROR,
                "ERROR_INTERNO", "Ocurrió un error inesperado."));
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errores = new TreeMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errores.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ProblemDetail problema = problema(status, "VALIDACION", "Hay datos inválidos.");
        problema.setProperty("errores", errores);
        return handleExceptionInternal(ex, problema, headers, status, request);
    }

    /** No repite el valor recibido: podría ser la ubicación de quien consulta (ADR 0004). */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String nombre = ex instanceof MethodArgumentTypeMismatchException m ? m.getName() : ex.getPropertyName();
        return handleExceptionInternal(ex, problema(status, "VALIDACION", "Parámetro inválido: " + nombre),
                headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var respuesta = super.handleExceptionInternal(ex, body, headers, status, request);
        if (respuesta != null && respuesta.getBody() instanceof ProblemDetail problema
                && (problema.getProperties() == null || !problema.getProperties().containsKey("codigo"))) {
            problema.setProperty("codigo", codigoPorDefecto(status));
        }
        return respuesta;
    }

    private static String codigoPorDefecto(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "VALIDACION";
            case 404 -> "NO_ENCONTRADO";
            default -> status.is5xxServerError() ? "ERROR_INTERNO" : "SOLICITUD_INVALIDA";
        };
    }

    private static ProblemDetail problema(HttpStatusCode status, String codigo, String mensaje) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, mensaje);
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
