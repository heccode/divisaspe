package pe.edu.utp.divisas.ordenes;

import java.util.List;
import pe.edu.utp.divisas.liquidacion.DesembolsoResponse;
import pe.edu.utp.divisas.pagos.InstruccionPagoResponse;
import pe.edu.utp.divisas.pagos.PagoResponse;

// Vista completa del proceso de pago y liquidacion de una orden.
public record LiquidacionOrdenResponse(
        OrdenResponse orden,
        InstruccionPagoResponse instrucciones,
        List<PagoResponse> pagos,
        DesembolsoResponse desembolso,
        String comprobanteId,
        String aviso) {

    public static final String AVISO =
            "SIMULACIÓN ACADÉMICA: pagos y desembolsos ficticios. No se transfiere ni se recibe dinero real.";
}
