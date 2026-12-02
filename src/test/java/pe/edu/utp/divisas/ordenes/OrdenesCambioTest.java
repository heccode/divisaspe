package pe.edu.utp.divisas.ordenes;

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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.utp.divisas.bancos.CuentaBancariaService;
import pe.edu.utp.divisas.bancos.FlujoCuenta;
import pe.edu.utp.divisas.cotizaciones.CicloVidaCotizacionService;
import pe.edu.utp.divisas.cotizaciones.CondicionesCotizacion;
import pe.edu.utp.divisas.cotizaciones.ConsultaCotizacionesService;
import pe.edu.utp.divisas.cotizaciones.Cotizacion;
import pe.edu.utp.divisas.cotizaciones.CotizacionNoUtilizableException;
import pe.edu.utp.divisas.cotizaciones.EstadoCotizacion;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.seguridad.AccesoDenegadoException;
import pe.edu.utp.divisas.transversales.AuditoriaService;
import pe.edu.utp.divisas.usuarios.EstadoCuenta;
import pe.edu.utp.divisas.usuarios.UsuarioResponse;
import pe.edu.utp.divisas.usuarios.UsuarioService;

class OrdenesCambioTest {

    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 2, 10, 0, 0);
    private static final CondicionesCotizacion CONDICIONES = new CondicionesCotizacion("cot-1", 7L, Moneda.USD,
            Moneda.PEN, new BigDecimal("100.00"), new BigDecimal("3.468"), new BigDecimal("3.447"),
            new BigDecimal("0.60"), new BigDecimal("1.00"), new BigDecimal("99.00"), new BigDecimal("341.25"),
            "BCRPData", LocalDate.of(2026, 12, 1), AHORA.plusMinutes(3));

    private final UsuarioService usuarios = mock(UsuarioService.class);
    private final ConsultaCotizacionesService cotizaciones = mock(ConsultaCotizacionesService.class);
    private final CicloVidaCotizacionService cicloCotizacion = mock(CicloVidaCotizacionService.class);
    private final CuentaBancariaService cuentas = mock(CuentaBancariaService.class);
    private final OrdenCambioRepository repositorio = mock(OrdenCambioRepository.class);
    private final ConsultaOrdenesService consulta = mock(ConsultaOrdenesService.class);
    private final Clock reloj = Clock.fixed(AHORA.atZone(ZoneId.of("America/Lima")).toInstant(), ZoneId.of("America/Lima"));
    private final CrearOrdenService servicio = new CrearOrdenService(usuarios, cotizaciones, cicloCotizacion, cuentas,
            repositorio, consulta, new OrdenesProperties(30, 60), mock(AuditoriaService.class), reloj);

    private static final CrearOrdenRequest PEDIDO = new CrearOrdenRequest("cot-1", 1L, 2L, true);

    private void usuario(EstadoCuenta estado) {
        UsuarioResponse u = mock(UsuarioResponse.class);
        when(u.estado()).thenReturn(estado);
        when(usuarios.obtenerUsuario(7L)).thenReturn(u);
        Cotizacion c = mock(Cotizacion.class);
        when(c.getMonedaOrigen()).thenReturn(Moneda.USD);
        when(c.getMonedaDestino()).thenReturn(Moneda.PEN);
        when(cotizaciones.obtenerPropia("cot-1", 7L)).thenReturn(c);
    }

    @Test
    void laMaquinaSoloPermiteLasTransicionesDefinidas() {
        assertThat(EstadoOrden.PENDIENTE_PAGO.admite(EstadoOrden.CANCELADA)).isTrue();
        assertThat(EstadoOrden.PENDIENTE_PAGO.admite(EstadoOrden.VENCIDA)).isTrue();
        assertThat(EstadoOrden.PENDIENTE_PAGO.admite(EstadoOrden.COMPLETADA)).isFalse();
        assertThat(EstadoOrden.PAGO_CONFIRMADO.siguientes()).containsExactly(EstadoOrden.COMPLETADA);
        assertThat(EstadoOrden.CANCELADA.siguientes()).isEmpty();
        assertThat(EstadoOrden.VENCIDA.siguientes()).isEmpty();
        assertThat(EstadoOrden.CANCELADA.origenes()).containsExactly(EstadoOrden.PENDIENTE_PAGO);
    }

    @Test
    void creaLaOrdenConLasCondicionesDeLaCotizacionAceptada() {
        usuario(EstadoCuenta.ACTIVA);
        when(cicloCotizacion.consumir("cot-1", 7L)).thenReturn(CONDICIONES);
        when(repositorio.saveAndFlush(any(OrdenCambio.class))).thenAnswer(i -> i.getArgument(0));
        when(consulta.respuesta(any())).thenReturn(null);

        servicio.crear(7L, PEDIDO);

        org.mockito.ArgumentCaptor<OrdenCambio> guardada = org.mockito.ArgumentCaptor.forClass(OrdenCambio.class);
        verify(repositorio).saveAndFlush(guardada.capture());
        OrdenCambio o = guardada.getValue();
        assertThat(o.getEstado()).isEqualTo(EstadoOrden.PENDIENTE_PAGO);
        assertThat(o.getTasaOfrecida()).isEqualByComparingTo("3.447");
        assertThat(o.getImporteFinal()).isEqualByComparingTo("341.25");
        assertThat(o.getCuentaOrigenId()).isEqualTo(1L);
        assertThat(o.getFechaVencimientoPago()).isEqualTo(AHORA.plusMinutes(30));
        verify(cuentas).obtenerPropia(7L, 1L, FlujoCuenta.ENVIO, Moneda.USD);
        verify(cuentas).obtenerPropia(7L, 2L, FlujoCuenta.RECEPCION, Moneda.PEN);
    }

    @Test
    void exigeUnaCuentaVerificada() {
        usuario(EstadoCuenta.PENDIENTE_VERIFICACION);

        assertThatThrownBy(() -> servicio.crear(7L, PEDIDO)).isInstanceOf(CuentaNoVerificadaException.class);
        verify(cicloCotizacion, never()).consumir(any(), any());
    }

    @Test
    void unaCotizacionVencidaOYaUsadaNoCreaOrden() {
        usuario(EstadoCuenta.ACTIVA);
        when(cicloCotizacion.consumir("cot-1", 7L))
                .thenThrow(new CotizacionNoUtilizableException(EstadoCotizacion.CONSUMIDA, "usar en una orden"));

        assertThatThrownBy(() -> servicio.crear(7L, PEDIDO)).isInstanceOf(CotizacionNoUtilizableException.class);
        verify(repositorio, never()).saveAndFlush(any());
    }

    @Test
    void laCotizacionDeOtroUsuarioSeNiega() {
        usuario(EstadoCuenta.ACTIVA);
        when(cotizaciones.obtenerPropia("cot-1", 7L)).thenThrow(new AccesoDenegadoException());

        assertThatThrownBy(() -> servicio.crear(7L, PEDIDO)).isInstanceOf(AccesoDenegadoException.class);
        verify(cicloCotizacion, never()).consumir(any(), any());
    }

    @Test
    void unaOrdenDuplicadaPorLaRestriccionUnicaSeInforma() {
        usuario(EstadoCuenta.ACTIVA);
        when(cicloCotizacion.consumir("cot-1", 7L)).thenReturn(CONDICIONES);
        when(repositorio.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uk_orden_cotizacion"));

        assertThatThrownBy(() -> servicio.crear(7L, PEDIDO)).isInstanceOf(OrdenDuplicadaException.class);
    }

    @Test
    void cancelarSoloDesdePendienteDePago() {
        ConsultaOrdenesService consultaReal = mock(ConsultaOrdenesService.class);
        CicloVidaOrdenService ciclo = new CicloVidaOrdenService(repositorio, consultaReal, mock(AuditoriaService.class),
                reloj);
        OrdenCambio vencida = mock(OrdenCambio.class);
        when(vencida.getEstado()).thenReturn(EstadoOrden.VENCIDA);
        when(repositorio.findById("o-1")).thenReturn(Optional.of(vencida));
        when(repositorio.transicionar("o-1", 7L, EstadoOrden.CANCELADA.origenes(),
                EstadoOrden.CANCELADA, AHORA)).thenReturn(0);

        assertThatThrownBy(() -> ciclo.cancelar("o-1", 7L)).isInstanceOfSatisfying(OrdenEstadoInvalidoException.class,
                e -> assertThat(e.codigo()).isEqualTo("ORDEN_VENCIDA"));
    }
}
