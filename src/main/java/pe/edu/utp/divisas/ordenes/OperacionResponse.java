package pe.edu.utp.divisas.ordenes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record OperacionResponse(
        Long id,
        Long usuarioId,
        BigDecimal monto,
        Moneda monedaOrigen,
        Moneda monedaDestino,
        BigDecimal tipoCambioAplicado,
        BigDecimal resultado,
        LocalDate fechaReferencia,
        String fuente,
        LocalDateTime fechaOperacion,
        String ordenId) {
}
