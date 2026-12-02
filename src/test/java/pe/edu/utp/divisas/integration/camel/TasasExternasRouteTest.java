package pe.edu.utp.divisas.integration.camel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.apache.camel.CamelContext;
import org.apache.camel.impl.DefaultCamelContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.integration.bcrp.BcrpTipoCambioAdapter;
import pe.edu.utp.divisas.integration.treasury.TreasuryNoDisponibleException;
import pe.edu.utp.divisas.integration.treasury.TreasuryTasasAdapter;
import pe.edu.utp.divisas.mercado.FuenteTasa;
import pe.edu.utp.divisas.mercado.RangoFechas;
import pe.edu.utp.divisas.mercado.TasaOficial;

class TasasExternasRouteTest {

    private static final RangoFechas RANGO = new RangoFechas(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 2));

    private final BcrpTipoCambioAdapter bcrp = mock(BcrpTipoCambioAdapter.class);
    private final TreasuryTasasAdapter tesoro = mock(TreasuryTasasAdapter.class);
    private CamelContext contexto;
    private CamelProveedorTasas proveedor;

    @BeforeEach
    void iniciar() throws Exception {
        contexto = new DefaultCamelContext();
        contexto.addRoutes(new TasasExternasRoute(bcrp, tesoro));
        contexto.start();
        proveedor = new CamelProveedorTasas(contexto.createProducerTemplate());
    }

    @AfterEach
    void detener() {
        contexto.stop();
    }

    private static List<TasaOficial> unaTasa(FuenteTasa fuente) {
        return List.of(new TasaOficial(fuente, LocalDate.of(2026, 9, 30), null, null, new BigDecimal("3.44")));
    }

    @Test
    void enrutaCadaFuenteAlAdaptadorQueLeCorresponde() {
        when(bcrp.obtenerSerie(RANGO)).thenReturn(unaTasa(FuenteTasa.BCRP));
        when(tesoro.obtenerSerie(RANGO)).thenReturn(unaTasa(FuenteTasa.TESORO_EEUU));

        assertThat(proveedor.consultarSerie(FuenteTasa.BCRP, RANGO).get(0).fuente()).isEqualTo(FuenteTasa.BCRP);
        verify(tesoro, never()).obtenerSerie(any());

        assertThat(proveedor.consultarSerie(FuenteTasa.TESORO_EEUU, RANGO).get(0).fuente())
                .isEqualTo(FuenteTasa.TESORO_EEUU);
    }

    @Test
    void reintentaAlTesoroAntesDeRendirse() {
        when(tesoro.obtenerSerie(RANGO))
                .thenThrow(new TreasuryNoDisponibleException("sin respuesta"))
                .thenReturn(unaTasa(FuenteTasa.TESORO_EEUU));

        assertThat(proveedor.consultarSerie(FuenteTasa.TESORO_EEUU, RANGO)).hasSize(1);
        verify(tesoro, times(2)).obtenerSerie(RANGO);
    }

    @Test
    void siElTesoroSigueCaidoPropagaLaExcepcionOriginal() {
        when(tesoro.obtenerSerie(RANGO)).thenThrow(new TreasuryNoDisponibleException("sin respuesta"));

        assertThatThrownBy(() -> proveedor.consultarSerie(FuenteTasa.TESORO_EEUU, RANGO))
                .isInstanceOf(TreasuryNoDisponibleException.class);
        verify(tesoro, times(3)).obtenerSerie(RANGO);
    }
}
