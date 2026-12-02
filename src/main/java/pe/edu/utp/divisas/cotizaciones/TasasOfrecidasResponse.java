package pe.edu.utp.divisas.cotizaciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.edu.utp.divisas.divisas.Moneda;

public record TasasOfrecidasResponse(
        String fuenteOficial,
        LocalDate fechaReferencia,
        BigDecimal oficialCompra,
        BigDecimal oficialVenta,
        BigDecimal ofrecidaCompra,
        BigDecimal ofrecidaVenta,
        BigDecimal margenCompraPct,
        BigDecimal margenVentaPct,
        BigDecimal comisionPct,
        List<LimiteMoneda> limites,
        String origenDato,
        boolean desactualizada,
        String advertencia,
        String mensaje) {

    public record LimiteMoneda(Moneda moneda, BigDecimal minimo, BigDecimal maximo, BigDecimal comisionMinima) {
    }
}
