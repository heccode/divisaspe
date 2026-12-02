package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

// Condiciones monetarias congeladas de una cotizacion. Es lo unico que debe usar una orden de cambio.
public record CondicionesCotizacion(
        String cotizacionId,
        Long usuarioId,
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
        LocalDateTime fechaVencimiento) {
}
