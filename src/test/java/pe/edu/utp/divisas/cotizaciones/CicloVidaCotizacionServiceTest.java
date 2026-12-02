package pe.edu.utp.divisas.cotizaciones;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import pe.edu.utp.divisas.seguridad.AccesoDenegadoException;
import pe.edu.utp.divisas.transversales.AuditoriaService;

class CicloVidaCotizacionServiceTest {

    private static final String ID = "c0ffee00-0000-4000-8000-000000000001";
    // 10:00 hora de Lima: la emision de las cotizaciones de prueba es 10:00:00 y vencen a las 10:05:00.
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 2, 10, 1, 0);

    private final CotizacionRepository repositorio = mock(CotizacionRepository.class);
    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-02T15:01:00Z"), ZoneId.of("America/Lima"));
    private final ConsultaCotizacionesService consulta = new ConsultaCotizacionesService(repositorio, reloj);
    private final CicloVidaCotizacionService cicloVida = new CicloVidaCotizacionService(repositorio, consulta,
            mock(AuditoriaService.class), reloj);

    private static Cotizacion con(EstadoCotizacion estado, LocalDateTime vencimiento) {
        Cotizacion c = CotizacionTestSupport.cotizacion(ID, 7L, vencimiento);
        org.springframework.test.util.ReflectionTestUtils.setField(c, "estado", estado);
        return c;
    }

    private void existe(Cotizacion c) {
        when(repositorio.findById(ID)).thenReturn(Optional.of(c));
    }

    @Test
    void aceptaUnaCotizacionVigenteDelPropietario() {
        Cotizacion vigente = con(EstadoCotizacion.VIGENTE, AHORA.plusMinutes(4));
        existe(vigente);
        when(repositorio.transicionar(eq(ID), eq(7L), any(), eq(EstadoCotizacion.ACEPTADA), eq(AHORA))).thenReturn(1);
        when(repositorio.findById(ID)).thenReturn(Optional.of(vigente), Optional.of(con(EstadoCotizacion.ACEPTADA,
                AHORA.plusMinutes(4))));

        CotizacionDetalleResponse r = cicloVida.aceptar(ID, 7L);

        assertThat(r.estado()).isEqualTo(EstadoCotizacion.ACEPTADA);
        assertThat(r.utilizable()).isTrue();
        verify(repositorio).transicionar(ID, 7L, Set.of(EstadoCotizacion.VIGENTE), EstadoCotizacion.ACEPTADA, AHORA);
    }

    @Test
    void noAceptaCotizacionesDeOtroUsuario() {
        existe(con(EstadoCotizacion.VIGENTE, AHORA.plusMinutes(4)));

        assertThatThrownBy(() -> cicloVida.aceptar(ID, 8L)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void unaCotizacionInexistenteDa404() {
        when(repositorio.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cicloVida.aceptar(ID, 7L)).isInstanceOf(CotizacionNoEncontradaException.class);
    }

    @Test
    void unaCotizacionVencidaSeMarcaExpiradaYNoSePuedeAceptar() {
        Cotizacion vencida = con(EstadoCotizacion.VIGENTE, AHORA.minusSeconds(1));
        when(repositorio.findById(ID)).thenReturn(Optional.of(vencida),
                Optional.of(con(EstadoCotizacion.EXPIRADA, AHORA.minusSeconds(1))));

        assertThatThrownBy(() -> cicloVida.aceptar(ID, 7L))
                .isInstanceOfSatisfying(CotizacionNoUtilizableException.class,
                        e -> assertThat(e.codigo()).isEqualTo("COTIZACION_VENCIDA"));
        verify(repositorio, atLeastOnce()).expirarVencidas(AHORA);
    }

    @Test
    void unaCotizacionConsumidaNoSePuedeConsumirDeNuevo() {
        existe(con(EstadoCotizacion.CONSUMIDA, AHORA.plusMinutes(4)));
        when(repositorio.transicionar(eq(ID), eq(7L), any(), eq(EstadoCotizacion.CONSUMIDA), eq(AHORA))).thenReturn(0);

        assertThatThrownBy(() -> cicloVida.consumir(ID, 7L))
                .isInstanceOfSatisfying(CotizacionNoUtilizableException.class,
                        e -> assertThat(e.codigo()).isEqualTo("COTIZACION_CONSUMIDA"));
    }

    @Test
    void soloUnaCotizacionAceptadaSePuedeConsumir() {
        existe(con(EstadoCotizacion.VIGENTE, AHORA.plusMinutes(4)));
        when(repositorio.transicionar(eq(ID), eq(7L), any(), eq(EstadoCotizacion.CONSUMIDA), eq(AHORA))).thenReturn(0);

        assertThatThrownBy(() -> cicloVida.consumir(ID, 7L))
                .isInstanceOfSatisfying(CotizacionNoUtilizableException.class,
                        e -> assertThat(e.codigo()).isEqualTo("COTIZACION_ESTADO_INVALIDO"));
        verify(repositorio).transicionar(ID, 7L, Set.of(EstadoCotizacion.ACEPTADA), EstadoCotizacion.CONSUMIDA, AHORA);
    }

    @Test
    void consumirEntregaLasCondicionesGuardadasSinRecalcular() {
        Cotizacion aceptada = con(EstadoCotizacion.ACEPTADA, AHORA.plusMinutes(4));
        existe(aceptada);
        when(repositorio.transicionar(eq(ID), eq(7L), any(), eq(EstadoCotizacion.CONSUMIDA), eq(AHORA))).thenReturn(1);

        CondicionesCotizacion condiciones = cicloVida.consumir(ID, 7L);

        assertThat(condiciones.cotizacionId()).isEqualTo(ID);
        assertThat(condiciones.tasaOfrecida()).isEqualByComparingTo("3.447");
        assertThat(condiciones.comision()).isEqualByComparingTo("1.00");
        assertThat(condiciones.importeFinal()).isEqualByComparingTo("341.25");
        assertThat(condiciones.importeOrigen()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void cancelaUnaCotizacionVigenteOAceptada() {
        Cotizacion aceptada = con(EstadoCotizacion.ACEPTADA, AHORA.plusMinutes(4));
        when(repositorio.findById(ID)).thenReturn(Optional.of(aceptada),
                Optional.of(con(EstadoCotizacion.CANCELADA, AHORA.plusMinutes(4))));
        when(repositorio.transicionar(eq(ID), eq(7L), any(), eq(EstadoCotizacion.CANCELADA), eq(AHORA))).thenReturn(1);

        assertThat(cicloVida.cancelar(ID, 7L).estado()).isEqualTo(EstadoCotizacion.CANCELADA);
        verify(repositorio).transicionar(ID, 7L, Set.of(EstadoCotizacion.VIGENTE, EstadoCotizacion.ACEPTADA),
                EstadoCotizacion.CANCELADA, AHORA);
    }

    @Test
    void elBarridoExpiraLasVencidas() {
        when(repositorio.expirarVencidas(AHORA)).thenReturn(3);

        assertThat(cicloVida.expirarVencidas()).isEqualTo(3);
    }

    @Test
    void laConsultaMuestraExpiradaUnaCotizacionAbiertaYaVencida() {
        Cotizacion vencida = con(EstadoCotizacion.ACEPTADA, AHORA.minusSeconds(5));
        when(repositorio.findById(ID)).thenReturn(Optional.of(vencida),
                Optional.of(con(EstadoCotizacion.EXPIRADA, AHORA.minusSeconds(5))));

        CotizacionDetalleResponse r = consulta.detalle(ID, 7L);

        assertThat(r.estado()).isEqualTo(EstadoCotizacion.EXPIRADA);
        assertThat(r.segundosRestantes()).isZero();
        assertThat(r.utilizable()).isFalse();
    }
}
