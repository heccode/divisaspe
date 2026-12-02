package pe.edu.utp.divisas.ordenes;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.pagos.ResultadoSimulado;

// Lo que el cliente dice haber transferido; resultadoSimulado (por defecto APROBAR) controla la respuesta del banco simulado.
public record PagoSimuladoRequest(
        @NotNull(message = "importe es obligatorio") @Positive(message = "importe debe ser mayor que cero")
        @Digits(integer = 17, fraction = 2, message = "El importe admite hasta 17 enteros y 2 decimales.") BigDecimal importe,
        @NotNull(message = "moneda es obligatoria") Moneda moneda,
        ResultadoSimulado resultadoSimulado) {
}
