package pe.edu.utp.divisas.mercado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.integration.treasury.TreasuryNoDisponibleException;

class SincronizacionTasasServiceTest {

    private final ProveedorTasasExternas proveedor = mock(ProveedorTasasExternas.class);
    private final HistorialTasasService historial = mock(HistorialTasasService.class);

    private SincronizacionTasasService servicio(int ttlMinutos) {
        return new SincronizacionTasasService(proveedor, historial, MercadoTestSupport.frescura(),
                MercadoTestSupport.propiedades(ttlMinutos), MercadoTestSupport.RELOJ);
    }

    private static List<TasaOficial> tasas() {
        return List.of(new TasaOficial(FuenteTasa.BCRP, LocalDate.of(2026, 12, 1), new BigDecimal("3.468"),
                new BigDecimal("3.476"), null));
    }

    @Test
    void guardaLoQueDevuelveElProveedor() {
        RangoFechas rango = new RangoFechas(LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 2));
        when(proveedor.consultarSerie(FuenteTasa.BCRP, rango)).thenReturn(tasas());
        when(historial.guardar(any())).thenReturn(1);

        SincronizacionTasasService.ResultadoSincronizacion r = servicio(360).sincronizar(FuenteTasa.BCRP, rango);

        assertThat(r.obtenidas()).isEqualTo(1);
        assertThat(r.cambios()).isEqualTo(1);
        verify(historial).guardar(tasas());
    }

    @Test
    void noRepiteLaConsultaDentroDelTtl() {
        RangoFechas rango = new RangoFechas(LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 2));
        when(proveedor.consultarSerie(eq(FuenteTasa.BCRP), any())).thenReturn(tasas());
        SincronizacionTasasService servicio = servicio(360);

        assertThat(servicio.asegurarCobertura(FuenteTasa.BCRP, rango)).isTrue();
        assertThat(servicio.asegurarCobertura(FuenteTasa.BCRP, new RangoFechas(LocalDate.of(2026, 11, 28),
                LocalDate.of(2026, 12, 1)))).isTrue();

        verify(proveedor, times(1)).consultarSerie(eq(FuenteTasa.BCRP), any());
    }

    @Test
    void consultaDeNuevoUnRangoRecienteCuandoVencioElTtl() {
        RangoFechas rango = new RangoFechas(LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 2));
        when(proveedor.consultarSerie(eq(FuenteTasa.BCRP), any())).thenReturn(tasas());
        SincronizacionTasasService servicio = servicio(0);

        servicio.asegurarCobertura(FuenteTasa.BCRP, rango);
        servicio.asegurarCobertura(FuenteTasa.BCRP, rango);

        verify(proveedor, times(2)).consultarSerie(eq(FuenteTasa.BCRP), any());
    }

    @Test
    void unRangoHistoricoYaSincronizadoNoSeVuelveAConsultar() {
        RangoFechas historico = new RangoFechas(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31));
        when(proveedor.consultarSerie(eq(FuenteTasa.BCRP), any())).thenReturn(tasas());
        SincronizacionTasasService servicio = servicio(0);

        servicio.asegurarCobertura(FuenteTasa.BCRP, historico);
        servicio.asegurarCobertura(FuenteTasa.BCRP, historico);

        verify(proveedor, times(1)).consultarSerie(eq(FuenteTasa.BCRP), any());
    }

    @Test
    void siElProveedorFallaDevuelveFalseYNoPropagaElError() {
        when(proveedor.consultarSerie(eq(FuenteTasa.TESORO_EEUU), any()))
                .thenThrow(new TreasuryNoDisponibleException("sin respuesta"));

        boolean ok = servicio(360).asegurarCobertura(FuenteTasa.TESORO_EEUU,
                new RangoFechas(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 2)));

        assertThat(ok).isFalse();
    }

    @Test
    void trasUnFalloNoReintentaDeInmediato() {
        when(proveedor.consultarSerie(eq(FuenteTasa.TESORO_EEUU), any()))
                .thenThrow(new TreasuryNoDisponibleException("sin respuesta"));
        SincronizacionTasasService servicio = servicio(360);
        RangoFechas rango = new RangoFechas(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 2));

        assertThat(servicio.asegurarCobertura(FuenteTasa.TESORO_EEUU, rango)).isFalse();
        assertThat(servicio.asegurarCobertura(FuenteTasa.TESORO_EEUU, rango)).isFalse();

        verify(proveedor, times(1)).consultarSerie(eq(FuenteTasa.TESORO_EEUU), any());
    }
}
