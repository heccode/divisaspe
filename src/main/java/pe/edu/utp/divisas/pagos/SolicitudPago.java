package pe.edu.utp.divisas.pagos;

import java.math.BigDecimal;
import pe.edu.utp.divisas.divisas.Moneda;

// Lo que el cliente informa haber transferido, contra lo que la orden espera.
public record SolicitudPago(String ordenId, Long usuarioId, BigDecimal importeEsperado, Moneda monedaEsperada,
                            BigDecimal importeInformado, Moneda monedaInformada, String referenciaInstruccion,
                            ResultadoSimulado resultadoSimulado) {
}
