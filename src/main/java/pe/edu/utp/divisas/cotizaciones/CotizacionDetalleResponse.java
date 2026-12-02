package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record CotizacionDetalleResponse(
        String id,
        Long usuarioId,
        EstadoCotizacion estado,
        Moneda monedaOrigen,
        Moneda monedaDestino,
        BigDecimal importeOrigen,
        BigDecimal tasaOficial,
        BigDecimal tasaOfrecida,
        BigDecimal margenPct,
        BigDecimal comision,
        BigDecimal importeNeto,
        BigDecimal importeFinal,
        BigDecimal importeReferencial,
        BigDecimal diferenciaVsReferencial,
        String fuente,
        LocalDate fechaReferencia,
        String origenDato,
        String advertencia,
        LocalDateTime fechaEmision,
        LocalDateTime fechaVencimiento,
        LocalDateTime fechaCambioEstado,
        long segundosRestantes,
        boolean utilizable,
        String mensaje) {

    public static final String MENSAJE =
            "Cotizacion de una casa de cambio simulada. No representa una operacion financiera real.";

    public static CotizacionDetalleResponse desde(Cotizacion c, LocalDateTime ahora) {
        // Se redondea hacia arriba: mientras no haya vencido, nunca se informa 0 segundos restantes.
        long restantes = c.getEstado().abierta() && !c.vencidaEn(ahora)
                ? (Duration.between(ahora, c.getFechaVencimiento()).toMillis() + 999) / 1000 : 0;
        return new CotizacionDetalleResponse(c.getId(), c.getUsuarioId(), c.getEstado(), c.getMonedaOrigen(),
                c.getMonedaDestino(), c.getImporteOrigen(), c.getTasaOficial(), c.getTasaOfrecida(), c.getMargenPct(),
                c.getComision(), c.getImporteNeto(), c.getImporteFinal(), c.getImporteReferencial(),
                c.getImporteReferencial().subtract(c.getImporteFinal()), c.getFuente(), c.getFechaReferencia(),
                c.getOrigenDato(), c.getAdvertencia(), c.getFechaEmision(), c.getFechaVencimiento(),
                c.getFechaCambioEstado(), restantes, c.getEstado() == EstadoCotizacion.ACEPTADA && restantes > 0,
                MENSAJE);
    }
}
