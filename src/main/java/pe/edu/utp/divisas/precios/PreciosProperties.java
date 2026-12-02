package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

// Valores con los que se crea la politica la primera vez; despues manda la base de datos.
@ConfigurationProperties(prefix = "precios.inicial")
public record PreciosProperties(BigDecimal margenCompraPct, BigDecimal margenVentaPct, BigDecimal comisionPct,
                                BigDecimal comisionMinimaUsd, BigDecimal comisionMinimaPen,
                                BigDecimal limiteMinimoUsd, BigDecimal limiteMaximoUsd,
                                BigDecimal limiteMinimoPen, BigDecimal limiteMaximoPen) {

    ValoresPolitica valores() {
        return new ValoresPolitica(margenCompraPct, margenVentaPct, comisionPct, comisionMinimaUsd, comisionMinimaPen,
                limiteMinimoUsd, limiteMaximoUsd, limiteMinimoPen, limiteMaximoPen);
    }
}
