package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record OfertaResponse(
        BigDecimal montoOriginal,
        Moneda monedaOrigen,
        Moneda monedaDestino,
        BigDecimal tasaOficial,
        BigDecimal tasaOfrecida,
        BigDecimal margenPct,
        BigDecimal comision,
        BigDecimal montoEstimado,
        BigDecimal montoReferencial,
        BigDecimal diferenciaVsReferencial,
        String fuenteOficial,
        LocalDate fechaReferencia,
        String origenDato,
        boolean desactualizada,
        String advertencia,
        LocalDateTime generadaEn,
        String mensaje) {

    public static final String MENSAJE =
            "Oferta de una casa de cambio simulada. No se guarda ni representa una operacion financiera real.";
}
