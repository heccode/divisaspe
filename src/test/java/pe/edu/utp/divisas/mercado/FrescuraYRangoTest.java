package pe.edu.utp.divisas.mercado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FrescuraYRangoTest {

    private final FrescuraTasasService frescura = MercadoTestSupport.frescura();

    @Test
    void hoyUsaLaZonaHorariaDeLima() {
        assertThat(frescura.hoy()).isEqualTo(LocalDate.of(2026, 12, 2));
    }

    @Test
    void bcrpSeConsideraActualizadoHastaElUmbral() {
        assertThat(frescura.desactualizada(FuenteTasa.BCRP, LocalDate.of(2026, 11, 28))).isFalse();
        assertThat(frescura.desactualizada(FuenteTasa.BCRP, LocalDate.of(2026, 11, 27))).isTrue();
    }

    @Test
    void elTesoroTrimestralTieneUmbralPropio() {
        assertThat(frescura.desactualizada(FuenteTasa.TESORO_EEUU, LocalDate.of(2026, 9, 30))).isFalse();
        assertThat(frescura.desactualizada(FuenteTasa.TESORO_EEUU, LocalDate.of(2026, 6, 30))).isTrue();
    }

    @Test
    void elRespaldoTieneUnaAntiguedadMaxima() {
        assertThat(frescura.sirveComoRespaldo(FuenteTasa.BCRP, LocalDate.of(2026, 11, 25))).isTrue();
        assertThat(frescura.sirveComoRespaldo(FuenteTasa.BCRP, LocalDate.of(2026, 11, 24))).isFalse();
    }

    @Test
    void elRangoPorDefectoSonLosUltimos30DiasYSeLimitaAHoy() {
        LocalDate hoy = LocalDate.of(2026, 12, 2);
        RangoFechas rango = RangoFechas.normalizar(null, LocalDate.of(2027, 1, 15), hoy);
        assertThat(rango.hasta()).isEqualTo(hoy);
        assertThat(rango.desde()).isEqualTo(hoy.minusDays(30));
    }

    @Test
    void rechazaRangosInvertidosOMuyLargos() {
        LocalDate hoy = LocalDate.of(2026, 12, 2);
        assertThatThrownBy(() -> RangoFechas.normalizar(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1), hoy))
                .isInstanceOf(RangoFechasInvalidoException.class);
        assertThatThrownBy(() -> RangoFechas.normalizar(LocalDate.of(2015, 1, 1), hoy, hoy))
                .isInstanceOf(RangoFechasInvalidoException.class);
    }

    @Test
    void laFuenteSeIdentificaPorNombreOCodigo() {
        assertThat(FuenteTasa.desdeTexto(null)).isEqualTo(FuenteTasa.BCRP);
        assertThat(FuenteTasa.desdeTexto("bcrpdata")).isEqualTo(FuenteTasa.BCRP);
        assertThat(FuenteTasa.desdeTexto("US_TREASURY")).isEqualTo(FuenteTasa.TESORO_EEUU);
        assertThatThrownBy(() -> FuenteTasa.desdeTexto("SUNAT")).isInstanceOf(FuenteDesconocidaException.class);
    }
}
