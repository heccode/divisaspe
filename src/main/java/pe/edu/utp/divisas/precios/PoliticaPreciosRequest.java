package pe.edu.utp.divisas.precios;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PoliticaPreciosRequest(
        @NotNull(message = "margenCompraPct es obligatorio")
        @DecimalMin(value = "0", message = "margenCompraPct no puede ser negativo") BigDecimal margenCompraPct,
        @NotNull(message = "margenVentaPct es obligatorio")
        @DecimalMin(value = "0", message = "margenVentaPct no puede ser negativo") BigDecimal margenVentaPct,
        @NotNull(message = "comisionPct es obligatorio")
        @DecimalMin(value = "0", message = "comisionPct no puede ser negativo") BigDecimal comisionPct,
        @NotNull(message = "comisionMinimaUsd es obligatorio")
        @DecimalMin(value = "0", message = "comisionMinimaUsd no puede ser negativo") BigDecimal comisionMinimaUsd,
        @NotNull(message = "comisionMinimaPen es obligatorio")
        @DecimalMin(value = "0", message = "comisionMinimaPen no puede ser negativo") BigDecimal comisionMinimaPen,
        @NotNull(message = "limiteMinimoUsd es obligatorio")
        @DecimalMin(value = "0", inclusive = false, message = "limiteMinimoUsd debe ser mayor que cero") BigDecimal limiteMinimoUsd,
        @NotNull(message = "limiteMaximoUsd es obligatorio") BigDecimal limiteMaximoUsd,
        @NotNull(message = "limiteMinimoPen es obligatorio")
        @DecimalMin(value = "0", inclusive = false, message = "limiteMinimoPen debe ser mayor que cero") BigDecimal limiteMinimoPen,
        @NotNull(message = "limiteMaximoPen es obligatorio") BigDecimal limiteMaximoPen) {

    public ValoresPolitica valores() {
        return new ValoresPolitica(margenCompraPct, margenVentaPct, comisionPct, comisionMinimaUsd, comisionMinimaPen,
                limiteMinimoUsd, limiteMaximoUsd, limiteMinimoPen, limiteMaximoPen);
    }
}
