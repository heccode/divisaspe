package pe.edu.utp.divisas.pagos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record PagoResponse(
        String id,
        EstadoPago estado,
        BigDecimal importe,
        Moneda moneda,
        String referencia,
        String motivoRechazo,
        LocalDateTime fecha) {

    public static PagoResponse desde(Pago p) {
        return new PagoResponse(p.getId(), p.getEstado(), p.getImporte(), p.getMoneda(), p.getReferencia(),
                p.getMotivo(), p.getFecha());
    }
}
