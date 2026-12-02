package pe.edu.utp.divisas.mercado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.integration.bcrp.BcrpUnavailableException;
import pe.edu.utp.divisas.mercado.TasaVigente.Origen;

class TasaOficialServiceTest {

    private final TipoCambioProvider provider = mock(TipoCambioProvider.class);
    private final SincronizacionTasasService sincronizacion = mock(SincronizacionTasasService.class);
    private final HistorialTasasService historial = mock(HistorialTasasService.class);
    private final TasaOficialService service =
            new TasaOficialService(provider, sincronizacion, historial, MercadoTestSupport.frescura(),
                    MercadoTestSupport.RELOJ);

    private static TasaOficial bcrp(LocalDate fecha) {
        return new TasaOficial(FuenteTasa.BCRP, fecha, new BigDecimal("3.468"), new BigDecimal("3.476"), null);
    }

    @Test
    void usaElProveedorCuandoResponde() {
        when(provider.obtenerTipoCambio()).thenReturn(
                new TipoCambio(LocalDate.of(2026, 12, 1), new BigDecimal("3.468"), new BigDecimal("3.476"), "BCRPData"));

        TasaVigente vigente = service.vigente(FuenteTasa.BCRP);

        assertThat(vigente.origen()).isEqualTo(Origen.PROVEEDOR);
        assertThat(vigente.desactualizada()).isFalse();
        assertThat(vigente.antiguedadDias()).isEqualTo(1);
        assertThat(vigente.aviso()).isNull();
    }

    @Test
    void conElProveedorCaidoUsaLaUltimaTasaAlmacenadaYLoAvisa() {
        when(provider.obtenerTipoCambio()).thenThrow(new BcrpUnavailableException("sin respuesta"));
        when(historial.ultima(FuenteTasa.BCRP)).thenReturn(Optional.of(bcrp(LocalDate.of(2026, 11, 30))));

        TasaVigente vigente = service.vigente(FuenteTasa.BCRP);

        assertThat(vigente.origen()).isEqualTo(Origen.ALMACENADA);
        assertThat(vigente.disponible()).isTrue();
        assertThat(vigente.aviso()).contains("ultima tasa almacenada").contains("2026-11-30");
    }

    @Test
    void marcaComoDesactualizadaUnaTasaAlmacenadaAntigua() {
        when(provider.obtenerTipoCambio()).thenThrow(new BcrpUnavailableException("sin respuesta"));
        when(historial.ultima(FuenteTasa.BCRP)).thenReturn(Optional.of(bcrp(LocalDate.of(2026, 11, 26))));

        TasaVigente vigente = service.vigente(FuenteTasa.BCRP);

        assertThat(vigente.origen()).isEqualTo(Origen.ALMACENADA);
        assertThat(vigente.desactualizada()).isTrue();
        assertThat(vigente.aviso()).contains("Dato desactualizado");
    }

    @Test
    void sinTasaAlmacenadaRecienteQuedaNoDisponible() {
        when(provider.obtenerTipoCambio()).thenThrow(new BcrpUnavailableException("sin respuesta"));
        when(historial.ultima(FuenteTasa.BCRP)).thenReturn(Optional.of(bcrp(LocalDate.of(2026, 11, 1))));

        TasaVigente vigente = service.vigente(FuenteTasa.BCRP);

        assertThat(vigente.origen()).isEqualTo(Origen.NO_DISPONIBLE);
        assertThat(vigente.disponible()).isFalse();
    }

    @Test
    void elTesoroSeLeeDelHistorialTrasAsegurarLaCobertura() {
        when(sincronizacion.ventanaInicial(FuenteTasa.TESORO_EEUU)).thenReturn(
                new RangoFechas(LocalDate.of(2021, 11, 28), LocalDate.of(2026, 12, 2)));
        when(sincronizacion.asegurarCobertura(any(), any())).thenReturn(true);
        when(historial.ultima(FuenteTasa.TESORO_EEUU)).thenReturn(Optional.of(new TasaOficial(
                FuenteTasa.TESORO_EEUU, LocalDate.of(2026, 9, 30), null, null, new BigDecimal("3.44"))));

        TasaVigente vigente = service.vigente(FuenteTasa.TESORO_EEUU);

        assertThat(vigente.origen()).isEqualTo(Origen.PROVEEDOR);
        assertThat(vigente.tasa().tasaUnica()).isEqualByComparingTo("3.44");
        assertThat(vigente.desactualizada()).isFalse();
    }

    @Test
    void elTesoroCaidoSinHistorialQuedaNoDisponible() {
        when(sincronizacion.ventanaInicial(FuenteTasa.TESORO_EEUU)).thenReturn(
                new RangoFechas(LocalDate.of(2021, 11, 28), LocalDate.of(2026, 12, 2)));
        when(sincronizacion.asegurarCobertura(any(), any())).thenReturn(false);
        when(historial.ultima(FuenteTasa.TESORO_EEUU)).thenReturn(Optional.empty());

        assertThat(service.vigente(FuenteTasa.TESORO_EEUU).origen()).isEqualTo(Origen.NO_DISPONIBLE);
    }

    @Test
    void trasUnFalloNoVuelveAConsultarAlProveedorDeInmediato() {
        when(provider.obtenerTipoCambio()).thenThrow(new BcrpUnavailableException("sin respuesta"));
        when(historial.ultima(FuenteTasa.BCRP)).thenReturn(Optional.of(bcrp(LocalDate.of(2026, 11, 30))));

        service.vigente(FuenteTasa.BCRP);
        TasaVigente segunda = service.vigente(FuenteTasa.BCRP);

        assertThat(segunda.origen()).isEqualTo(Origen.ALMACENADA);
        verify(provider, times(1)).obtenerTipoCambio();
    }
}
