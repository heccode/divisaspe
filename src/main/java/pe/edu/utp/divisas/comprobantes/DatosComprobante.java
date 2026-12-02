package pe.edu.utp.divisas.comprobantes;

import java.math.BigDecimal;
import pe.edu.utp.divisas.divisas.Moneda;

public record DatosComprobante(String ordenId, Long usuarioId, Moneda monedaOrigen, BigDecimal importeOrigen,
                               BigDecimal comision, BigDecimal importeNeto, BigDecimal tasaOfrecida,
                               Moneda monedaDestino, BigDecimal importeDestino, String cuentaOrigen,
                               String cuentaDestino, String referenciaPago, String referenciaDesembolso) {
}
