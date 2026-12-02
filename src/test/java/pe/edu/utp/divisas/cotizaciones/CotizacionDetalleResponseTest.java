package pe.edu.utp.divisas.cotizaciones;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CotizacionDetalleResponseTest {

    private static final LocalDateTime VENCE = CotizacionTestSupport.EMISION.plusMinutes(5);

    private static CotizacionDetalleResponse en(LocalDateTime ahora) {
        return CotizacionDetalleResponse.desde(CotizacionTestSupport.cotizacion("id", 7L, VENCE), ahora);
    }

    @Test
    void losSegundosRestantesSeRedondeanHaciaArribaYNuncaSonCeroMientrasVigente() {
        assertThat(en(VENCE.minusNanos(400_000_000)).segundosRestantes()).isEqualTo(1);
        assertThat(en(VENCE.minusSeconds(30)).segundosRestantes()).isEqualTo(30);
    }

    @Test
    void alVencerNoQuedaTiempoNiSePuedeUsar() {
        CotizacionDetalleResponse r = en(VENCE);

        assertThat(r.segundosRestantes()).isZero();
        assertThat(r.utilizable()).isFalse();
    }
}
