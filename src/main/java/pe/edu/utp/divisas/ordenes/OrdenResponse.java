package pe.edu.utp.divisas.ordenes;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.bancos.CuentaBancariaResponse;
import pe.edu.utp.divisas.divisas.Moneda;

public record OrdenResponse(
        String id,
        String cotizacionId,
        Long usuarioId,
        EstadoOrden estado,
        Moneda monedaOrigen,
        Moneda monedaDestino,
        BigDecimal importeOrigen,
        BigDecimal tasaOficial,
        BigDecimal tasaOfrecida,
        BigDecimal margenPct,
        BigDecimal comision,
        BigDecimal importeNeto,
        BigDecimal importeFinal,
        String fuente,
        LocalDate fechaReferencia,
        CuentaBancariaResponse cuentaOrigen,
        CuentaBancariaResponse cuentaDestino,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaVencimientoPago,
        LocalDateTime fechaCambioEstado,
        long segundosParaPagar,
        boolean cancelable,
        String mensaje) {

    public static final String MENSAJE =
            "Orden de una casa de cambio simulada. No se mueve dinero real.";

    public static OrdenResponse desde(OrdenCambio o, CuentaBancariaResponse origen, CuentaBancariaResponse destino,
                                      LocalDateTime ahora) {
        boolean esperaPago = o.getEstado() == EstadoOrden.PENDIENTE_PAGO && !o.pagoVencidoEn(ahora);
        // Se redondea hacia arriba: mientras la orden espera el pago, nunca se informa 0 segundos.
        long restantes = esperaPago
                ? (Duration.between(ahora, o.getFechaVencimientoPago()).toMillis() + 999) / 1000 : 0;
        return new OrdenResponse(o.getId(), o.getCotizacionId(), o.getUsuarioId(), o.getEstado(), o.getMonedaOrigen(),
                o.getMonedaDestino(), o.getImporteOrigen(), o.getTasaOficial(), o.getTasaOfrecida(), o.getMargenPct(),
                o.getComision(), o.getImporteNeto(), o.getImporteFinal(), o.getFuente(), o.getFechaReferencia(),
                origen, destino, o.getFechaCreacion(), o.getFechaVencimientoPago(), o.getFechaCambioEstado(),
                restantes, esperaPago, MENSAJE);
    }
}
