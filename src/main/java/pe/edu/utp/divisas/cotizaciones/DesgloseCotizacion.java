package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import pe.edu.utp.divisas.divisas.Moneda;

// Resultado del calculo monetario de una oferta: no depende de HTTP, de la base de datos ni de la vigencia.
public record DesgloseCotizacion(
        Moneda monedaOrigen,
        Moneda monedaDestino,
        BigDecimal importeOrigen,
        BigDecimal tasaOficial,
        BigDecimal tasaOfrecida,
        BigDecimal margenPct,
        BigDecimal comision,
        BigDecimal importeNeto,
        BigDecimal importeFinal,
        BigDecimal importeReferencial) {

    public BigDecimal diferenciaVsReferencial() {
        return importeReferencial.subtract(importeFinal);
    }
}
