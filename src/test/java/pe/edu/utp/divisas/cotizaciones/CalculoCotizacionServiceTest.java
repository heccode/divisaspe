package pe.edu.utp.divisas.cotizaciones;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.divisas.Moneda;

class CalculoCotizacionServiceTest {

    private final CalculoCotizacionService calculo = CotizacionTestSupport.calculo();

    @Test
    void usdAPenDescuentaLaComisionYUsaLaTasaDeCompraOfrecida() {
        DesgloseCotizacion d = calculo.calcular(new BigDecimal("100.00"), Moneda.USD, Moneda.PEN,
                CotizacionTestSupport.oficial(), CotizacionTestSupport.politica("0.60"));

        assertThat(d.tasaOficial()).isEqualByComparingTo("3.468");
        assertThat(d.tasaOfrecida()).isEqualByComparingTo("3.447");
        assertThat(d.margenPct()).isEqualByComparingTo("0.60");
        assertThat(d.comision()).isEqualByComparingTo("1.00");
        assertThat(d.importeNeto()).isEqualByComparingTo("99.00");
        assertThat(d.importeFinal()).isEqualByComparingTo("341.25");
        assertThat(d.importeReferencial()).isEqualByComparingTo("346.80");
        assertThat(d.diferenciaVsReferencial()).isEqualByComparingTo("5.55");
    }

    @Test
    void penAUsdUsaLaTasaDeVentaOfrecidaYLaComisionEnSoles() {
        DesgloseCotizacion d = calculo.calcular(new BigDecimal("1000.00"), Moneda.PEN, Moneda.USD,
                CotizacionTestSupport.oficial(), CotizacionTestSupport.politica("0.60"));

        assertThat(d.tasaOfrecida()).isEqualByComparingTo("3.497");
        assertThat(d.comision()).isEqualByComparingTo("3.00");
        assertThat(d.importeFinal()).isEqualByComparingTo("285.10");
    }

    @Test
    void sinMargenLaTasaOfrecidaEsLaOficial() {
        DesgloseCotizacion d = calculo.calcular(new BigDecimal("100.00"), Moneda.USD, Moneda.PEN,
                CotizacionTestSupport.oficial(), CotizacionTestSupport.politica("0"));

        assertThat(d.tasaOfrecida()).isEqualByComparingTo(d.tasaOficial());
    }
}
