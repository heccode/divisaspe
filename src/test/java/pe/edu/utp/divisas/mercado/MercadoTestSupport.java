package pe.edu.utp.divisas.mercado;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

final class MercadoTestSupport {

    static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneId.of("America/Lima"));

    static MercadoProperties propiedades(int ttlMinutos) {
        return new MercadoProperties(new MercadoProperties.Frescura(4, 140), new MercadoProperties.Respaldo(7, 200),
                new MercadoProperties.Sincronizacion(ttlMinutos, 400, 1830, false));
    }

    static FrescuraTasasService frescura() {
        return new FrescuraTasasService(propiedades(360), RELOJ);
    }

    private MercadoTestSupport() {
    }
}
