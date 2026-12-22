package app.ronda.common.limite;

import app.ronda.common.error.ApiException;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Límite de solicitudes por clave en ventanas fijas de un minuto.
 * Vive en memoria: con varias instancias, el límite se aplica en cada una.
 */
@Component
public class LimitadorDeSolicitudes {

    private static final long VENTANA_MS = 60_000;

    private record Ventana(long inicio, int cantidad) {
    }

    private final Clock clock;
    private final ConcurrentMap<String, Ventana> ventanas = new ConcurrentHashMap<>();
    private final AtomicLong ultimaLimpieza = new AtomicLong();

    public LimitadorDeSolicitudes(Clock clock) {
        this.clock = clock;
    }

    /** Cuenta una solicitud; lanza 429 si la clave ya usó su cupo del minuto. */
    public void consumir(String clave, int maximoPorMinuto) {
        long ahora = clock.millis();
        limpiarVencidas(ahora);
        Ventana ventana = ventanas.compute(clave, (k, actual) ->
                actual == null || ahora - actual.inicio() >= VENTANA_MS
                        ? new Ventana(ahora, 1)
                        : new Ventana(actual.inicio(), actual.cantidad() + 1));
        if (ventana.cantidad() > maximoPorMinuto) {
            throw ApiException.demasiadasSolicitudes();
        }
    }

    private void limpiarVencidas(long ahora) {
        long anterior = ultimaLimpieza.get();
        if (ahora - anterior >= VENTANA_MS && ultimaLimpieza.compareAndSet(anterior, ahora)) {
            ventanas.values().removeIf(v -> ahora - v.inicio() >= VENTANA_MS);
        }
    }
}
