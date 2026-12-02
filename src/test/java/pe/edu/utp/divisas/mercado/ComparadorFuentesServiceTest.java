package pe.edu.utp.divisas.mercado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ComparadorFuentesServiceTest {

    private final SincronizacionTasasService sincronizacion = mock(SincronizacionTasasService.class);
    private final HistorialTasasService historial = mock(HistorialTasasService.class);
    private final ComparadorFuentesService comparador =
            new ComparadorFuentesService(sincronizacion, historial, MercadoTestSupport.frescura());

    private static TasaOficial tesoro(LocalDate fecha, String valor) {
        return new TasaOficial(FuenteTasa.TESORO_EEUU, fecha, null, null, new BigDecimal(valor));
    }

    private static TasaOficial bcrp(LocalDate fecha, String compra, String venta) {
        return new TasaOficial(FuenteTasa.BCRP, fecha, new BigDecimal(compra), new BigDecimal(venta), null);
    }

    private void preparar() {
        when(sincronizacion.ventanaInicial(any())).thenReturn(
                new RangoFechas(LocalDate.of(2021, 11, 28), LocalDate.of(2026, 12, 2)));
        when(sincronizacion.asegurarCobertura(any(), any())).thenReturn(true);
    }

    @Test
    void comparaLaTasaDelTesoroConElPuntoMedioDeBcrpEnLaMismaFecha() {
        preparar();
        LocalDate fecha = LocalDate.of(2026, 9, 30);
        when(historial.consultar(any(), any())).thenReturn(List.of(tesoro(fecha, "3.44")));
        when(historial.ultimaHasta(FuenteTasa.BCRP, fecha)).thenReturn(Optional.of(bcrp(fecha, "3.429", "3.437")));

        ComparacionResponse r = comparador.comparar(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 2));

        assertThat(r.filas()).hasSize(1);
        ComparacionResponse.Fila fila = r.filas().get(0);
        assertThat(fila.bcrpPuntoMedio()).isEqualByComparingTo("3.433");
        assertThat(fila.diferencia()).isEqualByComparingTo("0.007");
        assertThat(fila.diferenciaPorcentual()).isEqualByComparingTo("0.20");
        assertThat(fila.mismaFecha()).isTrue();
        assertThat(r.actualizado()).isTrue();
    }

    @Test
    void siBcrpNoPublicoEseDiaUsaElDiaHabilAnterior() {
        preparar();
        LocalDate fecha = LocalDate.of(2026, 12, 31);
        LocalDate anterior = LocalDate.of(2026, 12, 30);
        when(historial.consultar(any(), any())).thenReturn(List.of(tesoro(fecha, "3.40")));
        when(historial.ultimaHasta(FuenteTasa.BCRP, fecha)).thenReturn(Optional.of(bcrp(anterior, "3.39", "3.41")));

        ComparacionResponse.Fila fila = comparador.comparar(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 2))
                .filas().stream().findFirst().orElseThrow();

        assertThat(fila.fechaBcrp()).isEqualTo(anterior);
        assertThat(fila.mismaFecha()).isFalse();
    }

    @Test
    void omiteLasFechasSinDatoComparableDeBcrp() {
        preparar();
        LocalDate fecha = LocalDate.of(2022, 3, 31);
        when(historial.consultar(any(), any())).thenReturn(List.of(tesoro(fecha, "3.70")));
        when(historial.ultimaHasta(FuenteTasa.BCRP, fecha))
                .thenReturn(Optional.of(bcrp(LocalDate.of(2022, 3, 1), "3.70", "3.72")));

        assertThat(comparador.comparar(LocalDate.of(2022, 1, 1), LocalDate.of(2022, 12, 31)).filas()).isEmpty();
    }

    @Test
    void indicaCuandoUnaFuenteNoSePudoActualizar() {
        when(sincronizacion.ventanaInicial(any())).thenReturn(
                new RangoFechas(LocalDate.of(2021, 11, 28), LocalDate.of(2026, 12, 2)));
        when(sincronizacion.asegurarCobertura(FuenteTasa.TESORO_EEUU, sincronizacion.ventanaInicial(FuenteTasa.TESORO_EEUU)))
                .thenReturn(false);
        when(sincronizacion.asegurarCobertura(FuenteTasa.BCRP, sincronizacion.ventanaInicial(FuenteTasa.BCRP)))
                .thenReturn(true);
        when(historial.consultar(any(), any())).thenReturn(List.of());

        assertThat(comparador.comparar(null, null).actualizado()).isFalse();
    }
}
