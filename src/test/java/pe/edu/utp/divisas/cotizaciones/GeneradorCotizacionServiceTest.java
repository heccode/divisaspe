package pe.edu.utp.divisas.cotizaciones;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.divisas.DivisaService;
import pe.edu.utp.divisas.divisas.InvalidConversionException;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.divisas.ValidacionService;
import pe.edu.utp.divisas.mercado.TipoCambio;
import pe.edu.utp.divisas.precios.LimiteOperacionException;
import pe.edu.utp.divisas.precios.LimitesOperativosService;
import pe.edu.utp.divisas.precios.PoliticaPreciosService;
import pe.edu.utp.divisas.transversales.AuditoriaService;

class GeneradorCotizacionServiceTest {

    private final PoliticaPreciosService politicaService = mock(PoliticaPreciosService.class);
    private final ReferenciaCambiariaService referenciaService = mock(ReferenciaCambiariaService.class);
    private final CotizacionRepository repositorio = mock(CotizacionRepository.class);
    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneId.of("America/Lima"));
    private final GeneradorCotizacionService generador = new GeneradorCotizacionService(
            new ValidacionService(new DivisaService()), politicaService, new LimitesOperativosService(),
            referenciaService, CotizacionTestSupport.calculo(),
            new VigenciaCotizacionService(new CotizacionesProperties(300, 60)), repositorio,
            mock(AuditoriaService.class), reloj);

    private void preparar(ReferenciaCambiaria referencia) {
        when(politicaService.vigente()).thenReturn(CotizacionTestSupport.politica("0.60"));
        when(referenciaService.obtener()).thenReturn(referencia);
        when(repositorio.save(any(Cotizacion.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static CotizacionRequest pedido(String monto) {
        return new CotizacionRequest(new BigDecimal(monto), Moneda.USD, Moneda.PEN);
    }

    @Test
    void emiteUnaCotizacionIdentificableConVigenciaYCondicionesFijas() {
        preparar(CotizacionTestSupport.referencia());

        CotizacionDetalleResponse r = generador.generar(7L, pedido("100"));

        assertThat(r.id()).hasSize(36);
        assertThat(r.usuarioId()).isEqualTo(7L);
        assertThat(r.estado()).isEqualTo(EstadoCotizacion.VIGENTE);
        assertThat(r.importeOrigen()).isEqualByComparingTo("100.00");
        assertThat(r.tasaOficial()).isEqualByComparingTo("3.468");
        assertThat(r.tasaOfrecida()).isEqualByComparingTo("3.447");
        assertThat(r.margenPct()).isEqualByComparingTo("0.60");
        assertThat(r.comision()).isEqualByComparingTo("1.00");
        assertThat(r.importeFinal()).isEqualByComparingTo("341.25");
        assertThat(r.fuente()).isEqualTo("BCRPData");
        assertThat(r.fechaVencimiento()).isEqualTo(r.fechaEmision().plusSeconds(300));
        assertThat(r.segundosRestantes()).isEqualTo(300);
        assertThat(r.utilizable()).isFalse();
        verify(repositorio).save(any(Cotizacion.class));
    }

    @Test
    void rechazaMontosFueraDeLimitesSinGuardar() {
        preparar(CotizacionTestSupport.referencia());

        assertThatThrownBy(() -> generador.generar(7L, pedido("5"))).isInstanceOf(LimiteOperacionException.class);
        verify(repositorio, never()).save(any());
    }

    @Test
    void rechazaMonedasIguales() {
        preparar(CotizacionTestSupport.referencia());

        assertThatThrownBy(() -> generador.generar(7L,
                new CotizacionRequest(new BigDecimal("100"), Moneda.USD, Moneda.USD)))
                .isInstanceOf(InvalidConversionException.class);
    }

    @Test
    void noEmiteConUnaTasaDesactualizada() {
        TipoCambio oficial = CotizacionTestSupport.oficial();
        preparar(new ReferenciaCambiaria(oficial, "ALMACENADA", true, "Dato desactualizado."));

        assertThatThrownBy(() -> generador.generar(7L, pedido("100"))).isInstanceOf(TasaDesactualizadaException.class);
        verify(repositorio, never()).save(any());
    }

    @Test
    void conUnaTasaDeRespaldoVigenteLaEmiteYConservaLaAdvertencia() {
        preparar(new ReferenciaCambiaria(CotizacionTestSupport.oficial(), "ALMACENADA", false, "Dato guardado."));

        CotizacionDetalleResponse r = generador.generar(7L, pedido("100"));

        assertThat(r.origenDato()).isEqualTo("ALMACENADA");
        assertThat(r.advertencia()).isEqualTo("Dato guardado.");
    }

    @Test
    void elImporteSeRedondeaADosDecimalesAntesDeCalcular() {
        preparar(CotizacionTestSupport.referencia());

        CotizacionDetalleResponse r = generador.generar(7L, pedido("100.005"));

        assertThat(r.importeOrigen()).isEqualByComparingTo("100.01");
    }
}
