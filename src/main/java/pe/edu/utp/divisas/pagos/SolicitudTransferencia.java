package pe.edu.utp.divisas.pagos;

import java.math.BigDecimal;
import pe.edu.utp.divisas.divisas.Moneda;

public record SolicitudTransferencia(String ordenId, String referenciaInstruccion, BigDecimal importe, Moneda moneda,
                                     ResultadoSimulado resultadoSimulado) {
}
