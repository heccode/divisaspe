package pe.edu.utp.divisas.mercado;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ComparacionResponse(LocalDate desde, LocalDate hasta, boolean actualizado, String nota,
                                  List<Fila> filas) {

    public record Fila(LocalDate fechaTesoro, BigDecimal tasaTesoro, LocalDate fechaBcrp, BigDecimal bcrpCompra,
                       BigDecimal bcrpVenta, BigDecimal bcrpPuntoMedio, BigDecimal diferencia,
                       BigDecimal diferenciaPorcentual, boolean mismaFecha) {
    }
}
