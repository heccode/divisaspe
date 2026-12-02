package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;

// Porcentajes expresados en puntos porcentuales (0.60 = 0.60 %); importes en la moneda indicada.
public record ValoresPolitica(
        BigDecimal margenCompraPct,
        BigDecimal margenVentaPct,
        BigDecimal comisionPct,
        BigDecimal comisionMinimaUsd,
        BigDecimal comisionMinimaPen,
        BigDecimal limiteMinimoUsd,
        BigDecimal limiteMaximoUsd,
        BigDecimal limiteMinimoPen,
        BigDecimal limiteMaximoPen) {
}
