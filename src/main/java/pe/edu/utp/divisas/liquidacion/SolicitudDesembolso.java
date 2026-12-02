package pe.edu.utp.divisas.liquidacion;

import java.math.BigDecimal;
import pe.edu.utp.divisas.divisas.Moneda;
import pe.edu.utp.divisas.pagos.ResultadoSimulado;

public record SolicitudDesembolso(String ordenId, BigDecimal importe, Moneda moneda, String destino,
                                  ResultadoSimulado resultadoSimulado) {
}
