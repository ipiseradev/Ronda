package app.ronda.common.limite;

import app.ronda.common.error.ApiException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LimitadorDeSolicitudesTest {

    private Instant ahora = Instant.parse("2026-01-01T00:00:00Z");

    private final LimitadorDeSolicitudes limitador = new LimitadorDeSolicitudes(new Clock() {
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    });

    @Test
    void cortaAlSuperarElMaximoYSeRenuevaAlMinuto() {
        limitador.consumir("a", 2);
        limitador.consumir("a", 2);
        assertThatThrownBy(() -> limitador.consumir("a", 2)).isInstanceOf(ApiException.class);
        assertThatCode(() -> limitador.consumir("b", 2)).doesNotThrowAnyException();

        ahora = ahora.plusSeconds(60);
        assertThatCode(() -> limitador.consumir("a", 2)).doesNotThrowAnyException();
    }
}
