package pe.edu.utp.divisas.liquidacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import pe.edu.utp.divisas.divisas.Moneda;

public record DesembolsoResponse(
        String id,
        EstadoDesembolso estado,
        BigDecimal importe,
        Moneda moneda,
        String destino,
        String referencia,
        String motivoRechazo,
        LocalDateTime fecha) {

    public static DesembolsoResponse desde(Desembolso d) {
        return new DesembolsoResponse(d.getId(), d.getEstado(), d.getImporte(), d.getMoneda(), d.getDestino(),
                d.getReferencia(), d.getMotivo(), d.getFecha());
    }
}
