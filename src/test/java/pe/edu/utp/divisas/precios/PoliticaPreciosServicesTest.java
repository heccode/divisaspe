package pe.edu.utp.divisas.precios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.mercado.TipoCambio;

class PoliticaPreciosServicesTest {

    private final PoliticaPrecios politica = PoliticaPreciosTestSupport.politica();
    private final TipoCambio oficial =
            new TipoCambio(LocalDate.of(2026, 12, 1), new BigDecimal("3.468"), new BigDecimal("3.476"), "BCRPData");

    @Test
    void elMargenBajaLaCompraYSubeLaVentaConTresDecimales() {
        TasaOfrecida ofrecida = new MargenService().aplicar(oficial, politica);

        assertThat(ofrecida.compra()).isEqualByComparingTo("3.447");
        assertThat(ofrecida.venta()).isEqualByComparingTo("3.497");
        assertThat(ofrecida.compra()).isLessThan(oficial.compra());
        assertThat(ofrecida.venta()).isGreaterThan(oficial.venta());
    }

    @Test
    void conMargenCeroLaTasaOfrecidaIgualaALaOficial() {
        ValoresPolitica v = PoliticaPreciosTestSupport.valores();
        PoliticaPrecios sinMargen = new PoliticaPrecios(new ValoresPolitica(BigDecimal.ZERO, BigDecimal.ZERO,
                v.comisionPct(), v.comisionMinimaUsd(), v.comisionMinimaPen(), v.limiteMinimoUsd(),
                v.limiteMaximoUsd(), v.limiteMinimoPen(), v.limiteMaximoPen()), null);

        TasaOfrecida ofrecida = new MargenService().aplicar(oficial, sinMargen);

        assertThat(ofrecida.compra()).isEqualByComparingTo("3.468");
        assertThat(ofrecida.venta()).isEqualByComparingTo("3.476");
    }

    @Test
    void laComisionEsElMayorEntreElPorcentajeYElMinimoDeLaMonedaDeOrigen() {
        ComisionService comision = new ComisionService();

        assertThat(comision.calcular(Moneda.USD, new BigDecimal("100"), politica)).isEqualByComparingTo("1.00");
        assertThat(comision.calcular(Moneda.USD, new BigDecimal("2000"), politica)).isEqualByComparingTo("5.00");
        assertThat(comision.calcular(Moneda.PEN, new BigDecimal("1000"), politica)).isEqualByComparingTo("3.00");
        assertThat(comision.calcular(Moneda.PEN, new BigDecimal("20000"), politica)).isEqualByComparingTo("50.00");
    }

    @Test
    void sinPorcentajeNiMinimoNoHayComision() {
        ValoresPolitica v = PoliticaPreciosTestSupport.valores();
        PoliticaPrecios exenta = new PoliticaPrecios(new ValoresPolitica(v.margenCompraPct(), v.margenVentaPct(),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, v.limiteMinimoUsd(), v.limiteMaximoUsd(),
                v.limiteMinimoPen(), v.limiteMaximoPen()), null);

        assertThat(new ComisionService().calcular(Moneda.USD, new BigDecimal("500"), exenta)).isEqualByComparingTo("0");
    }

    @Test
    void losLimitesSeValidanEnLaMonedaDeOrigen() {
        LimitesOperativosService limites = new LimitesOperativosService();

        limites.validar(Moneda.USD, new BigDecimal("10"), politica);
        limites.validar(Moneda.USD, new BigDecimal("10000"), politica);
        limites.validar(Moneda.PEN, new BigDecimal("35"), politica);
        assertThatThrownBy(() -> limites.validar(Moneda.USD, new BigDecimal("9.99"), politica))
                .isInstanceOf(LimiteOperacionException.class).hasMessageContaining("minimo").hasMessageContaining("USD");
        assertThatThrownBy(() -> limites.validar(Moneda.PEN, new BigDecimal("35000.01"), politica))
                .isInstanceOf(LimiteOperacionException.class).hasMessageContaining("maximo").hasMessageContaining("PEN");
    }

    @Test
    void laPoliticaValidaMargenesLimitesYComisionMinima() {
        ValoresPolitica v = PoliticaPreciosTestSupport.valores();
        PoliticaPreciosService.validar(v);

        assertThatThrownBy(() -> PoliticaPreciosService.validar(new ValoresPolitica(new BigDecimal("10.5"),
                v.margenVentaPct(), v.comisionPct(), v.comisionMinimaUsd(), v.comisionMinimaPen(),
                v.limiteMinimoUsd(), v.limiteMaximoUsd(), v.limiteMinimoPen(), v.limiteMaximoPen())))
                .isInstanceOf(PoliticaPreciosInvalidaException.class).hasMessageContaining("margenCompraPct");
        assertThatThrownBy(() -> PoliticaPreciosService.validar(new ValoresPolitica(v.margenCompraPct(),
                v.margenVentaPct(), v.comisionPct(), v.comisionMinimaUsd(), v.comisionMinimaPen(),
                v.limiteMinimoUsd(), new BigDecimal("5"), v.limiteMinimoPen(), v.limiteMaximoPen())))
                .isInstanceOf(PoliticaPreciosInvalidaException.class).hasMessageContaining("USD");
        assertThatThrownBy(() -> PoliticaPreciosService.validar(new ValoresPolitica(v.margenCompraPct(),
                v.margenVentaPct(), v.comisionPct(), v.comisionMinimaUsd(), new BigDecimal("40"),
                v.limiteMinimoUsd(), v.limiteMaximoUsd(), v.limiteMinimoPen(), v.limiteMaximoPen())))
                .isInstanceOf(PoliticaPreciosInvalidaException.class).hasMessageContaining("comision minima");
    }
}
