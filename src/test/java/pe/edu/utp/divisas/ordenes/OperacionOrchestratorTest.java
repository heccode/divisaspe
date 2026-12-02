package pe.edu.utp.divisas.ordenes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.divisas.ConversionService;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.mercado.TipoCambio;
import pe.edu.utp.divisas.mercado.TipoCambioProvider;

class OperacionOrchestratorTest {

    @Test
    void obtieneTipoCambioInvocaConversionYConsolidaRespuesta() {
        TipoCambioProvider provider = mock(TipoCambioProvider.class);
        TipoCambio tc = new TipoCambio(LocalDate.of(2026, 8, 12),
                new BigDecimal("3.350"), new BigDecimal("3.360"), "BCRPData");
        when(provider.obtenerTipoCambio()).thenReturn(tc);
        ConversionService conversion = new ConversionService();
        pe.edu.utp.divisas.divisas.DivisaService divisaService = new pe.edu.utp.divisas.divisas.DivisaService();
        OperacionOrchestrator orchestrator = new OperacionOrchestrator(provider, conversion,
                new pe.edu.utp.divisas.divisas.ValidacionService(divisaService),
                new pe.edu.utp.divisas.transversales.ValidadorRuc(),
                mock(pe.edu.utp.divisas.usuarios.UsuarioService.class),
                mock(pe.edu.utp.divisas.ordenes.HistorialService.class),
                new pe.edu.utp.divisas.transversales.AuditoriaService(),
                new pe.edu.utp.divisas.integration.sunat.ConsultaRucAdapter());

        ConversionResponse r = orchestrator.convertirReferencial(
                new ConversionRequest(new BigDecimal("100"), Moneda.USD, Moneda.PEN));

        verify(provider).obtenerTipoCambio();
        assertThat(r.resultado()).isEqualByComparingTo("335.00");
        assertThat(r.tipoCambioAplicado()).isEqualByComparingTo("3.350");
        assertThat(r.fechaReferencia()).isEqualTo(LocalDate.of(2026, 8, 12));
        assertThat(r.fuente()).isEqualTo("BCRPData");
        assertThat(r.mensaje()).isEqualTo(ConversionResponse.MENSAJE_REFERENCIAL);
    }
}
