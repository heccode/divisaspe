package pe.edu.utp.divisas.ordenes;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.bancos.CuentaBancariaResponse;
import pe.edu.utp.divisas.comprobantes.ComprobanteService;
import pe.edu.utp.divisas.comprobantes.DatosComprobante;
import pe.edu.utp.divisas.liquidacion.Desembolso;
import pe.edu.utp.divisas.liquidacion.EstadoDesembolso;
import pe.edu.utp.divisas.liquidacion.LiquidacionService;
import pe.edu.utp.divisas.pagos.EstadoPago;
import pe.edu.utp.divisas.pagos.InstruccionPagoResponse;
import pe.edu.utp.divisas.pagos.InstruccionesPagoService;
import pe.edu.utp.divisas.pagos.Pago;
import pe.edu.utp.divisas.pagos.PagosService;
import pe.edu.utp.divisas.pagos.ResultadoSimulado;
import pe.edu.utp.divisas.pagos.SolicitudPago;

// Orquesta el pago y la liquidacion simulados de una orden: instrucciones -> pago -> desembolso -> comprobante e
// historial. Los cambios de estado pasan siempre por CicloVidaOrdenService.
@Service
public class PagoOrdenService {

    private final ConsultaOrdenesService consulta;
    private final CicloVidaOrdenService cicloVida;
    private final InstruccionesPagoService instrucciones;
    private final PagosService pagos;
    private final LiquidacionService liquidacion;
    private final ComprobanteService comprobantes;
    private final HistorialService historial;
    private final Clock reloj;

    public PagoOrdenService(ConsultaOrdenesService consulta, CicloVidaOrdenService cicloVida,
                            InstruccionesPagoService instrucciones, PagosService pagos,
                            LiquidacionService liquidacion, ComprobanteService comprobantes,
                            HistorialService historial, Clock reloj) {
        this.consulta = consulta;
        this.cicloVida = cicloVida;
        this.instrucciones = instrucciones;
        this.pagos = pagos;
        this.liquidacion = liquidacion;
        this.comprobantes = comprobantes;
        this.historial = historial;
        this.reloj = reloj;
    }

    public LiquidacionOrdenResponse estado(String ordenId, Long usuarioId) {
        return vista(consulta.obtenerPropia(ordenId, usuarioId));
    }

    // Idempotente: pedir las instrucciones de nuevo devuelve las mismas.
    @Transactional
    public LiquidacionOrdenResponse generarInstrucciones(String ordenId, Long usuarioId) {
        OrdenCambio orden = consulta.bloquearPropia(ordenId, usuarioId);
        if (instrucciones.consultar(ordenId).isEmpty()) {
            exigirPagoPendiente(orden);
            instrucciones.obtenerOGenerar(ordenId, usuarioId, orden.getImporteOrigen(), orden.getMonedaOrigen(),
                    orden.getFechaVencimientoPago());
        }
        return vista(orden);
    }

    // Un pago rechazado no cambia la orden: sigue pendiente y puede reintentarse mientras no venza.
    @Transactional
    public LiquidacionOrdenResponse pagar(String ordenId, Long usuarioId, PagoSimuladoRequest solicitud) {
        OrdenCambio orden = consulta.bloquearPropia(ordenId, usuarioId);
        exigirPagoPendiente(orden);
        String referenciaInstruccion = instrucciones.referencia(ordenId)
                .orElseThrow(InstruccionesNoGeneradasException::new);
        Pago pago = pagos.registrar(new SolicitudPago(ordenId, usuarioId, orden.getImporteOrigen(),
                orden.getMonedaOrigen(), solicitud.importe(), solicitud.moneda(), referenciaInstruccion,
                resultado(solicitud.resultadoSimulado())));
        if (pago.getEstado() == EstadoPago.CONFIRMADO) {
            orden = cicloVida.transicionar(ordenId, usuarioId, EstadoOrden.PAGO_CONFIRMADO, "pagar");
        }
        return vista(orden);
    }

    // Un desembolso rechazado deja la orden con el pago confirmado, lista para reintentar.
    @Transactional
    public LiquidacionOrdenResponse liquidar(String ordenId, Long usuarioId, DesembolsoSimuladoRequest solicitud) {
        OrdenCambio orden = consulta.bloquearPropia(ordenId, usuarioId);
        exigirEstado(orden, EstadoOrden.PAGO_CONFIRMADO, "liquidar");
        Pago pagoConfirmado = pagos.confirmadoDe(ordenId)
                .orElseThrow(() -> new OrdenEstadoInvalidoException(EstadoOrden.PENDIENTE_PAGO, "liquidar"));
        OrdenResponse vistaOrden = consulta.respuesta(orden);
        CuentaBancariaResponse destino = vistaOrden.cuentaDestino();
        CuentaBancariaResponse origen = vistaOrden.cuentaOrigen();
        Desembolso desembolso = liquidacion.desembolsar(ordenId, usuarioId, orden.getImporteFinal(),
                orden.getMonedaDestino(), descripcion(destino), resultado(solicitud == null ? null
                        : solicitud.resultadoSimulado()));
        if (desembolso.getEstado() == EstadoDesembolso.EXITOSO) {
            orden = cicloVida.transicionar(ordenId, usuarioId, EstadoOrden.COMPLETADA, "liquidar");
            comprobantes.emitir(new DatosComprobante(ordenId, usuarioId, orden.getMonedaOrigen(),
                    orden.getImporteOrigen(), orden.getComision(), orden.getImporteNeto(), orden.getTasaOfrecida(),
                    orden.getMonedaDestino(), orden.getImporteFinal(), descripcion(origen), descripcion(destino),
                    pagoConfirmado.getReferencia(), desembolso.getReferencia()));
            historial.registrarOrdenCompletada(orden);
        }
        return vista(orden);
    }

    private LiquidacionOrdenResponse vista(OrdenCambio orden) {
        String id = orden.getId();
        return new LiquidacionOrdenResponse(consulta.respuesta(orden), instrucciones.consultar(id).orElse(null),
                pagos.historial(id), liquidacion.ultimo(id).orElse(null), comprobantes.idDeLaOrden(id).orElse(null),
                LiquidacionOrdenResponse.AVISO);
    }

    private void exigirPagoPendiente(OrdenCambio orden) {
        exigirEstado(orden, EstadoOrden.PENDIENTE_PAGO, "pagar");
        if (orden.pagoVencidoEn(LocalDateTime.now(reloj))) {
            throw new OrdenEstadoInvalidoException(EstadoOrden.VENCIDA, "pagar");
        }
    }

    private static void exigirEstado(OrdenCambio orden, EstadoOrden esperado, String accion) {
        if (orden.getEstado() != esperado) {
            throw new OrdenEstadoInvalidoException(orden.getEstado(), accion);
        }
    }

    private static ResultadoSimulado resultado(ResultadoSimulado r) {
        return r == null ? ResultadoSimulado.APROBAR : r;
    }

    private static String descripcion(CuentaBancariaResponse c) {
        String numero = c.numeroCuenta();
        String visible = numero.length() > 4 ? numero.substring(numero.length() - 4) : numero;
        return c.banco().nombre() + " " + c.moneda() + " ****" + visible + " - " + c.titular();
    }
}
