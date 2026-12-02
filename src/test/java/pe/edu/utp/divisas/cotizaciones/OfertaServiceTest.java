package pe.edu.utp.divisas.cotizaciones;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.divisas.ConversionService;
import pe.edu.utp.divisas.divisas.DivisaService;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.divisas.ValidacionService;
import pe.edu.utp.divisas.integration.bcrp.BcrpUnavailableException;
import pe.edu.utp.divisas.mercado.FuenteTasa;
import pe.edu.utp.divisas.mercado.TasaOficial;
import pe.edu.utp.divisas.mercado.TasaOficialService;
import pe.edu.utp.divisas.mercado.TasaVigente;
import pe.edu.utp.divisas.mercado.TasaVigente.Origen;
import pe.edu.utp.divisas.precios.ComisionService;
import pe.edu.utp.divisas.precios.LimiteOperacionException;
import pe.edu.utp.divisas.precios.LimitesOperativosService;
import pe.edu.utp.divisas.precios.MargenService;
import pe.edu.utp.divisas.precios.PoliticaPrecios;
import pe.edu.utp.divisas.precios.PoliticaPreciosService;
import pe.edu.utp.divisas.precios.ValoresPolitica;

class OfertaServiceTest {

    private final TasaOficialService tasaOficial = mock(TasaOficialService.class);
    private final PoliticaPreciosService politicaService = mock(PoliticaPreciosService.class);
    private final OfertaService service = new OfertaService(new ValidacionService(new DivisaService()),
            politicaService, new LimitesOperativosService(), new ReferenciaCambiariaService(tasaOficial),
            new CalculoCotizacionService(new MargenService(), new ComisionService(), new ConversionService()),
            new MargenService(), Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneId.of("America/Lima")));

    private static TasaVigente vigente(Origen origen, boolean desactualizada, String aviso) {
        return new TasaVigente(FuenteTasa.BCRP, new TasaOficial(FuenteTasa.BCRP, LocalDate.of(2026, 12, 1),
                new BigDecimal("3.468"), new BigDecimal("3.476"), null), origen, 1, desactualizada, aviso);
    }

    private void preparar(TasaVigente vigente) {
        PoliticaPrecios politica = new PoliticaPrecios(new ValoresPolitica(new BigDecimal("0.60"), new BigDecimal("0.60"),
                new BigDecimal("0.25"), new BigDecimal("1.00"), new BigDecimal("3.00"), new BigDecimal("10"),
                new BigDecimal("10000"), new BigDecimal("35"), new BigDecimal("35000")), null);
        when(politicaService.vigente()).thenReturn(politica);
        when(tasaOficial.vigente(FuenteTasa.BCRP)).thenReturn(vigente);
    }

    @Test
    void usdAPenAplicaMargenDeCompraYComisionEnDolares() {
        preparar(vigente(Origen.PROVEEDOR, false, null));

        OfertaResponse r = service.cotizar(new CotizacionRequest(new BigDecimal("100"), Moneda.USD, Moneda.PEN));

        assertThat(r.tasaOficial()).isEqualByComparingTo("3.468");
        assertThat(r.tasaOfrecida()).isEqualByComparingTo("3.447");
        assertThat(r.comision()).isEqualByComparingTo("1.00");
        assertThat(r.montoEstimado()).isEqualByComparingTo("341.25");
        assertThat(r.montoReferencial()).isEqualByComparingTo("346.80");
        assertThat(r.diferenciaVsReferencial()).isEqualByComparingTo("5.55");
        assertThat(r.fuenteOficial()).isEqualTo("BCRPData");
        assertThat(r.origenDato()).isEqualTo("PROVEEDOR");
    }

    @Test
    void penAUsdAplicaMargenDeVentaYComisionEnSoles() {
        preparar(vigente(Origen.PROVEEDOR, false, null));

        OfertaResponse r = service.cotizar(new CotizacionRequest(new BigDecimal("1000"), Moneda.PEN, Moneda.USD));

        assertThat(r.tasaOficial()).isEqualByComparingTo("3.476");
        assertThat(r.tasaOfrecida()).isEqualByComparingTo("3.497");
        assertThat(r.comision()).isEqualByComparingTo("3.00");
        assertThat(r.montoEstimado()).isEqualByComparingTo("285.10");
        assertThat(r.montoReferencial()).isEqualByComparingTo("287.69");
    }

    @Test
    void conRespaldoAlmacenadoPropagaLaAdvertencia() {
        preparar(vigente(Origen.ALMACENADA, true, "Dato desactualizado: tiene 5 dias de antiguedad (limite 4)."));

        OfertaResponse r = service.cotizar(new CotizacionRequest(new BigDecimal("100"), Moneda.USD, Moneda.PEN));

        assertThat(r.origenDato()).isEqualTo("ALMACENADA");
        assertThat(r.desactualizada()).isTrue();
        assertThat(r.advertencia()).contains("desactualizado");
    }

    @Test
    void rechazaMontosFueraDeLimitesSinConsultarElMercado() {
        preparar(vigente(Origen.PROVEEDOR, false, null));

        assertThatThrownBy(() -> service.cotizar(new CotizacionRequest(new BigDecimal("5"), Moneda.USD, Moneda.PEN)))
                .isInstanceOf(LimiteOperacionException.class);
    }

    @Test
    void sinTasaOficialDisponibleFallaComoProveedorNoDisponible() {
        preparar(new TasaVigente(FuenteTasa.BCRP, null, Origen.NO_DISPONIBLE, 0, false, "BCRPData no responde."));

        assertThatThrownBy(() -> service.cotizar(new CotizacionRequest(new BigDecimal("100"), Moneda.USD, Moneda.PEN)))
                .isInstanceOf(BcrpUnavailableException.class);
    }

    @Test
    void tasasOfrecidasMuestraOficialOfrecidaYLimites() {
        preparar(vigente(Origen.PROVEEDOR, false, null));

        TasasOfrecidasResponse r = service.tasasOfrecidas();

        assertThat(r.oficialCompra()).isEqualByComparingTo("3.468");
        assertThat(r.ofrecidaCompra()).isEqualByComparingTo("3.447");
        assertThat(r.ofrecidaVenta()).isEqualByComparingTo("3.497");
        assertThat(r.limites()).hasSize(2);
    }
}
